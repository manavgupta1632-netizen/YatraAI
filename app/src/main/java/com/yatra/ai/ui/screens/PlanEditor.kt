package com.yatra.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yatra.ai.core.designsystem.AnimatedTravelPath
import com.yatra.ai.core.designsystem.YatriMascot
import com.yatra.ai.ui.*
import com.yatra.ai.local.*

private fun daysIn(text: String) = Regex("""(?i)\b(\d+)[ -]*(?:days?|din|दिन)""")
    .find(text)?.groupValues?.get(1)
private fun moneyIn(text: String): String? {
    val match = Regex("""(?i)(?:₹|inr|rs\.?|budget(?: to)?|under)\s*(\d+(?:,\d+)*)(k)?(?![\w.,]\d|\w)""")
        .find(text) ?: return null
    return match.groupValues[1].replace(",", "") + if (match.groupValues[2].isEmpty()) "" else "000"
}

internal fun revise(plan: RoutePlan, text: String): RoutePlan? {
    val days = daysIn(text)
    val money = moneyIn(text)
    if (days == null && money == null) return null
    val count = if (days == null) plan.days.size else days.toIntOrNull() ?: return null
    val budget = if (money == null) plan.budget else money.toIntOrNull() ?: return null
    if (count !in 1..7 || budget !in 1..9999999) return null
    val newDays = starter(plan.city, budget, count).days
    return plan.copy(budget = budget, days = newDays.mapIndexed { index, default ->
        val existing = plan.days.getOrNull(index) ?: return@mapIndexed default
        when {
            index == count - 1 && count < plan.days.size && existing.size > 1 ->
                existing.filterNot { it == Stop("Overnight stay", 1000) }.ifEmpty { existing }
            index == plan.days.lastIndex && count > plan.days.size && existing.size < 8 ->
                existing + Stop("Overnight stay", 1000)
            else -> existing
        }
    })
}

@Composable
private fun NumberInput(label: String, value: String, change: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= 7 && it.all { ch -> ch in '0'..'9' }) change(it) },
        Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
internal fun PlanEditor(planner: TripPlanner) {
    Dialog(planner::close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding().widthIn(max = 640.dp).fillMaxWidth().padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    YatriMascot(Modifier.size(46.dp), animate = planner.busy || planner.saved)
                    TextButton(planner::close, enabled = !planner.saving) {
                        Text(if (planner.busy) "Cancel" else "Close")
                    }
                }
                val plan = planner.plan
                val scroll = rememberScrollState()
                Column(Modifier.weight(1f).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!planner.saved && planner.message.isNotBlank()) Text(planner.message, color = MaterialTheme.colorScheme.primary)
                    when {
                        planner.busy -> {
                            Heading("Choosing stops for your trip")
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }
                        plan == null -> PlanForm(planner)
                        else -> DayEditor(plan, planner)
                    }
                }
                if (plan != null && !planner.busy) {
                    Text(if (planner.saved) "Saved in My Trips" else "Estimated total · " + rupees(plan.total),
                        style = MaterialTheme.typography.titleMedium)
                    Button(if (planner.saved) planner::close else planner::save, Modifier.fillMaxWidth(),
                        enabled = !planner.saving) {
                        Text(when {
                            planner.saving -> "Saving…"
                            planner.saved -> "Done"
                            else -> "Save itinerary"
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanForm(planner: TripPlanner) {
    val input = planner.initial
    var city by rememberSaveable {
        mutableStateOf(destinationsIn(input).lastOrNull()?.name.orEmpty())
    }
    var days by rememberSaveable { mutableStateOf(daysIn(input) ?: "2") }
    var budget by rememberSaveable { mutableStateOf(moneyIn(input) ?: "5000") }
    var wishes by rememberSaveable { mutableStateOf(input.take(180)) }
    Heading("Plan a trip offline")
    OutlinedTextField(city, { city = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text("Destination") })
    NumberInput("Days · 1 to 7", days) { days = it }
    NumberInput("Total budget in ₹", budget) { budget = it }
    OutlinedTextField(wishes, { wishes = it.take(180) }, Modifier.fillMaxWidth(),
        label = { Text("Interests and preferences") })
    val count = days.toIntOrNull() ?: 0
    val limit = budget.toIntOrNull() ?: 0
    Button({ planner.generate(starter(city, limit, count), wishes) },
        enabled = city.isNotBlank() && count in 1..7 && limit in 1..9999999) {
        Text("Create itinerary")
    }
    Text("Offline guides · " + catalogue.joinToString { it.name })
    guideFor(city)?.let { GuideCard(it) }
}

@Composable
private fun DayEditor(plan: RoutePlan, planner: TripPlanner) {
    var day by rememberSaveable { mutableIntStateOf(-1) }
    var index by rememberSaveable { mutableIntStateOf(-1) }
    var request by rememberSaveable { mutableStateOf("") }
    var pending by remember { mutableStateOf<RoutePlan?>(null) }
    var error by remember { mutableStateOf(false) }
    Heading(plan.city)
    guideFor(plan.city)?.let { GuideCard(it) }
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(rupees(plan.total) + " of " + rupees(plan.budget), style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(progress = { (plan.total.toFloat() / plan.budget).coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth())
            Text(if (plan.balance < 0) rupees(-plan.balance) + " over budget" else rupees(plan.balance) + " left",
                color = if (plan.balance < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            Text("Planning estimates only. Add arrival fares and entry fees. ₹0 means no cost entered.")
        }
    }
    OutlinedTextField(request, { request = it.take(100) }, Modifier.fillMaxWidth(),
        label = { Text("Revise days or budget") }, placeholder = { Text("Make it 3 days under ₹6,000") })
    if (error) Text("Try “2 days” or “budget ₹5000”.", color = MaterialTheme.colorScheme.error)
    OutlinedButton({
        val next = revise(plan, request)
        error = next == null
        if (next != null) {
            if (next.days.size < plan.days.size) pending = next else planner.edit(next)
            request = ""
        }
    }, enabled = !planner.saving && request.isNotBlank()) { Text("Apply revision") }
    pending?.let { shorter ->
        AlertDialog({ pending = null }, title = { Text("Shorten to " + shorter.days.size + " days?") },
            text = { Text("This removes later days and their edits from the draft.") },
            confirmButton = { TextButton({ planner.edit(shorter); pending = null }) { Text("Shorten") } },
            dismissButton = { TextButton({ pending = null }) { Text("Keep days") } })
    }
    plan.days.forEachIndexed { i, stops ->
        if (i > 0) AnimatedTravelPath(Modifier.fillMaxWidth(.45f))
        Text("Day " + (i + 1) + "  ·  " + rupees(stops.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge)
        stops.forEachIndexed { j, stop ->
            OutlinedButton({ day = i; index = j }, Modifier.fillMaxWidth(), enabled = !planner.saving) {
                Text(stop.activity, Modifier.weight(1f))
                Text(rupees(stop.cost))
            }
        }
        if (stops.size < 8) TextButton({ day = i; index = stops.size }, enabled = !planner.saving) { Text("+ Add activity") }
    }
    if (day in plan.days.indices) {
        val stops = plan.days[day]
        val current = stops.getOrNull(index)
        var name by rememberSaveable { mutableStateOf(current?.activity.orEmpty()) }
        var price by rememberSaveable { mutableStateOf(current?.cost?.toString().orEmpty()) }
        fun update(stop: Stop?) {
            val items = stops.toMutableList()
            if (stop == null) items.removeAt(index) else if (current == null) items.add(stop) else items[index] = stop
            planner.edit(plan.copy(days = plan.days.toMutableList().apply { set(day, items) }))
            day = -1
        }
        AlertDialog({ day = -1 }, title = { Text("Day " + (day + 1)) },
            text = {
                Column {
                    OutlinedTextField(name, { name = it.take(120) }, label = { Text("Activity") })
                    NumberInput("Cost in ₹", price) { price = it }
                    if (current != null && stops.size > 1) TextButton({ update(null) }) { Text("Remove activity") }
                }
            },
            confirmButton = { Button({ update(Stop(name.trim(), price.toInt())) },
                enabled = name.isNotBlank() && price.toIntOrNull() != null) { Text("Apply") } },
            dismissButton = { TextButton({ day = -1 }) { Text("Cancel") } })
    }
}
