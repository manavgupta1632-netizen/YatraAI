package com.yatra.ai.shared

import java.text.NumberFormat
import java.util.Locale

fun rupees(value: Int) = "₹" + NumberFormat.getIntegerInstance(Locale("en", "IN")).format(value)

data class Day(val title: String, val morning: String, val evening: String)

data class Sample(
    val city: String,
    val state: String,
    val interest: String,
    val description: String,
    val days: List<Day>,
    val costs: Map<String, Int>,
    val credit: String,
    val source: String,
    val license: String
) {
    val total get() = costs.values.sum()
}

val samples = listOf(
    Sample(
        "Puri", "Odisha", "Coast",
        "Start with a barefoot walk on the Bay of Bengal. Leave time for a village of artists and the carved stone wheels of Konark.",
        listOf(
            Day("Sea air", "Take a train from Bhubaneswar and check in near the beach.", "Walk to the lighthouse and try fresh khaja."),
            Day("Sun Temple", "Share a ride to Konark and look for the sundial wheels.", "Stop at Chandrabhaga Beach on the return journey."),
            Day("Painted stories", "Visit a pattachitra studio in Raghurajpur.", "Share an Odia thali before the train home.")
        ),
        mapOf("Rail and shared rides" to 1100, "Two nights · shared room" to 1600, "Meals" to 950, "Visits and buffer" to 550),
        "Mahii1428 · CC BY-SA 4.0", "Sunrise_at_Puri_beach.jpg", "licenses/by-sa/4.0"
    ),
    Sample(
        "Darjeeling", "West Bengal", "Hills",
        "Follow the hill railway through mist and tea country. Keep the mornings open for mountain views.",
        listOf(
            Day("Up to the ridge", "Take a shared jeep from New Jalpaiguri.", "Walk around Chowrasta and warm up with momos."),
            Day("Tea country", "Watch the sunrise at Tiger Hill if skies are clear.", "Visit a tea estate and taste a local first flush."),
            Day("Railway curves", "Explore Batasia Loop and nearby Ghum.", "Return to New Jalpaiguri with time for your train.")
        ),
        mapOf("Jeep and local rides" to 2100, "Two nights · homestay" to 2400, "Meals" to 1300, "Visits and buffer" to 900),
        "Aman8565 · CC BY 4.0", "The_tea_garden_of_Darjeeling.jpg", "licenses/by/4.0"
    ),
    Sample(
        "Jaipur", "Rajasthan", "Heritage",
        "Explore the Pink City on foot, from the honeycomb windows of Hawa Mahal to block-printed textiles in the bazaars.",
        listOf(
            Day("Pink City", "Start at Hawa Mahal, then visit Jantar Mantar.", "Browse Johari Bazaar and try a baked kachori."),
            Day("Hill forts", "Ride from central Jaipur to Amber Fort.", "Walk by Jal Mahal before dinner in the old city.")
        ),
        mapOf("Local rides" to 800, "One night · guesthouse" to 1250, "Meals" to 850, "Visits and buffer" to 900),
        "Uicoder11 · CC0", "Pink_city_Jaipur_hawa_mahal.jpg", "publicdomain/zero/1.0"
    )
)

data class Turn(val question: String, val reply: String, val plan: Sample?)

fun mockTurn(question: String, previous: Sample?): Turn {
    val query = question.lowercase()
    val match = samples.find { query.contains(it.city.lowercase()) || query.contains(it.interest.lowercase()) }
        ?: when {
            "mountain" in query || "tea" in query -> samples[1]
            "fort" in query || "palace" in query -> samples[2]
            "beach" in query || "bhubaneswar" in query -> samples[0]
            else -> previous
        }
    val budget = Regex("""\b\d{4,6}\b""").find(query.replace(",", ""))?.value?.toInt()
    val reply = when {
        match == null -> "I can show three sample routes. Try Puri for beaches, Darjeeling for hills or Jaipur for forts."
        budget != null && match.total > budget ->
            "The sample for ${match.city} is ${rupees(match.total - budget)} above your budget. Open the breakdown to compare costs."
        "budget" in query || "cost" in query -> match.costs.entries.joinToString("\n") { "${it.key} · ${rupees(it.value)}" }
        else -> "${match.days.size} days in ${match.city} could cost about ${rupees(match.total)} per person. ${match.days.first().morning} ${match.days.first().evening}"
    }
    return Turn(question, reply, match)
}
