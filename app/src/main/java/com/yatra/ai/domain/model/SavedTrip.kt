package com.yatra.ai.domain.model

data class SavedTrip(val id: String, val title: String, val destination: String, val completed: Boolean = false,
    val itinerary: String? = null)

enum class Growth(val label: String, val hint: String) {
    Seed("Seed", "Save your first personal journey"),
    Sprout("Sprout", "Save three journeys for a sapling"),
    Sapling("Sapling", "Complete five journeys to grow branches"),
    Tree("Growing tree", "Complete ten journeys to see flowers"),
    Bloom("Flourishing tree", "Your tree is in bloom")
}

class TravelProgress(trips: List<SavedTrip>) {
    private val journeys = trips.distinctBy { it.id }
    val saved = journeys.size
    private val finished = journeys.filter { it.completed }
    val completed = finished.size
    val growth = when {
        completed >= 10 -> Growth.Bloom
        completed >= 5 -> Growth.Tree
        saved >= 3 -> Growth.Sapling
        saved >= 1 -> Growth.Sprout
        else -> Growth.Seed
    }

    val regions = finished.mapNotNull { regionsByCity[it.destination.trim().lowercase()] }.distinct().sorted()
    val awards = buildList {
        if (completed > 0) add("First adventure")
        if ("Odisha" in regions) add("Coastal wanderer")
        if ("West Bengal" in regions) add("Mountain lover")
        if ("Rajasthan" in regions) add("Heritage hunter")
        if (regions.size >= 5) add("Five states explorer")
        if (completed >= 10) add("Seasoned traveller")
    }

    private companion object {
        val regionsByCity = mapOf(
            "puri" to "Odisha", "jaipur" to "Rajasthan", "darjeeling" to "West Bengal",
            "manali" to "Himachal Pradesh", "varanasi" to "Uttar Pradesh", "panaji" to "Goa"
        )
    }
}
