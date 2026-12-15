package com.yatra.ai.ui

import androidx.compose.runtime.*
import com.yatra.ai.core.database.SavedTripDao
import com.yatra.ai.core.database.SavedTripEntity
import com.yatra.ai.data.remote.Request
import com.yatra.ai.domain.model.SavedTrip
import com.yatra.ai.local.LocalEngine
import com.yatra.ai.local.guideFor
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import java.util.UUID

internal data class Stop(val activity: String, val cost: Int)

internal data class RoutePlan(val city: String, val budget: Int, val days: List<List<Stop>>) {
    val total get() = days.flatten().sumOf { it.cost }
    val balance get() = budget - total

    fun validate(): RoutePlan {
        require(city.isNotBlank() && city.length <= 60 && budget in 1..9999999)
        require(days.size in 1..7 && days.all { it.size in 1..8 })
        require(days.flatten().all { it.activity.isNotBlank() && it.activity.length <= 120 && it.cost in 0..9999999 })
        return this
    }

    fun encode(): String {
        validate()
        return buildJsonObject {
            put("city", city)
            put("budget", budget)
            putJsonArray("days") {
                for (day in days) addJsonArray {
                    for (stop in day) addJsonObject {
                        put("activity", stop.activity)
                        put("cost", stop.cost)
                    }
                }
            }
        }.toString()
    }

    companion object {
        fun decode(raw: String): RoutePlan {
            val obj = Json.parseToJsonElement(raw).jsonObject
            fun JsonElement.label(): String {
                require(jsonPrimitive.isString)
                return jsonPrimitive.content.trim()
            }
            return RoutePlan(obj.getValue("city").label(), obj.getValue("budget").jsonPrimitive.int,
                obj.getValue("days").jsonArray.map { day ->
                    day.jsonArray.map {
                        val stop = it.jsonObject
                        Stop(stop.getValue("activity").label(), stop.getValue("cost").jsonPrimitive.int)
                    }
                }).validate()
        }
    }
}

internal fun starter(city: String, budget: Int, count: Int): RoutePlan {
    require(count in 1..7)
    val guide = guideFor(city)
    val places = guide?.stops.orEmpty()
    return RoutePlan(guide?.name ?: city.trim(), budget, List(count) { i ->
        buildList {
            add(Stop(places.getOrNull(i) ?: "Explore the neighbourhood", 0))
            add(Stop("Meals and local transport", 600))
            if (i < count - 1) add(Stop("Overnight stay", 1000))
        }
    }).validate()
}

internal fun parseSuggestion(raw: String, base: RoutePlan): RoutePlan {
    val json = raw.substringBefore("\n\nOffline guide consulted").trim()
        .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
    val options = guideFor(base.city)?.stops.orEmpty()
    val ranking = json.uppercase().trimEnd('.')
    if (ranking.matches(Regex("[ABC](?:[, >]+[ABC]){1,2}"))) {
        val order = ranking.filter { it in 'A'..'C' }.map { it - 'A' }
        require(order.sorted() == options.indices.toList())
        require(order.size >= base.days.size)
        val grouped = order.withIndex().groupBy { it.index * base.days.size / order.size }
        return base.copy(days = base.days.mapIndexed { i, day ->
            grouped.getValue(i).map { Stop(options[it.value], 0) } + day.drop(1)
        }).validate()
    }
    val days = Json.parseToJsonElement(json).jsonArray
    require(days.size == base.days.size)
    val seen = mutableSetOf<String>()
    return base.copy(days = days.mapIndexed { i, day ->
        val activities = day.jsonArray
        require(activities.size in 1..3)
        val stops = activities.map { value ->
            val name = value.jsonPrimitive.content
            require(name in options && seen.add(name))
            Stop(name, 0)
        }
        stops + base.days[i].drop(1)
    }).validate()
}

internal class TripPlanner(
    private val scope: CoroutineScope,
    private val engine: LocalEngine,
    private val dao: SavedTripDao
) {
    var visible by mutableStateOf(false)
    var plan by mutableStateOf<RoutePlan?>(null)
    var message by mutableStateOf("")
    var busy by mutableStateOf(false)
    var saving by mutableStateOf(false)
    var saved by mutableStateOf(false)
    var initial by mutableStateOf("")
    private var id = ""
    private var job: Job? = null
    val installed get() = engine.installed

    fun open(trip: SavedTrip? = null, question: String = "") {
        id = trip?.id ?: UUID.randomUUID().toString()
        initial = question
        saved = false
        message = ""
        plan = trip?.itinerary?.let {
            runCatching { RoutePlan.decode(it) }.getOrElse {
                message = "Could not read this plan. Your saved copy is intact."
                id = UUID.randomUUID().toString()
                null
            }
        }
        visible = true
    }

    fun close() {
        if (saving) return
        job?.cancel()
        busy = false
        visible = false
    }

    fun edit(value: RoutePlan) {
        plan = value.validate()
        saved = false
        message = ""
    }

    fun generate(base: RoutePlan, wishes: String) {
        if (busy || saving) return
        edit(base)
        val places = guideFor(base.city)?.stops.orEmpty()
        if (!installed || places.size < base.days.size) {
            message = "Editable starter plan. Add or adjust stops and estimates for your trip."
            return
        }
        busy = true
        job = scope.launch {
            try {
                val labels = places.mapIndexed { i, place -> ('A' + i) + " = " + place }
                val q = "Rank these stops for " + base.city + " in visiting order. " +
                    labels.joinToString(". ") + ". Preferences: " + wishes.take(180) +
                    ". Return only the letters separated by commas, each once. Example format: " +
                    places.indices.joinToString(",") { ('A' + it).toString() }
                val out = StringBuilder()
                engine.answer(Request(q, null, false, emptyList(), rankStops = true)) { out.append(it) }
                ensureActive()
                plan = parseSuggestion(out.toString(), base)
                message = "YatraLM selected the stops. Check the editable estimates."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: com.yatra.ai.local.LocalMemoryPressure) {
                message = "Low memory. Showing the editable starter plan. Close other apps to retry with YatraLM."
            } catch (_: Exception) {
                message = "YatraLM could not supply a verified route. Showing the editable starter plan."
            } finally {
                if (isActive) busy = false
            }
        }
    }

    fun save() {
        val value = plan ?: return
        if (saving || busy) return
        saving = true
        scope.launch {
            try {
                val title = value.city + " · " + value.days.size + if (value.days.size == 1) " day" else " days"
                dao.savePlan(SavedTripEntity(id, title, value.city, itinerary = value.encode()))
                saved = true
                message = "Saved in My Trips"
            } catch (_: android.database.SQLException) {
                message = "Storage unavailable. Try saving again."
            } finally {
                saving = false
            }
        }
    }
}
