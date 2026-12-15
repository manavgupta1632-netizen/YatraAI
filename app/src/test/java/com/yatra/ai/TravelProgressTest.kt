package com.yatra.ai

import com.yatra.ai.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class TravelProgressTest {
    private val trips = List(10) { SavedTrip(it.toString(), "Trip", "Puri", true) }

    @Test fun milestonesAndUndo() {
        for ((count, stage) in listOf(0 to Growth.Seed, 1 to Growth.Sprout, 3 to Growth.Sapling,
            5 to Growth.Tree, 10 to Growth.Bloom)) {
            assertEquals(stage, TravelProgress(trips.take(count)).growth)
        }
        val upcoming = TravelProgress(trips.map { it.copy(completed = false) })
        assertEquals(Growth.Sapling, upcoming.growth)
        assertTrue(upcoming.regions.isEmpty())
        assertTrue(upcoming.awards.isEmpty())
    }

    @Test fun repeatVisitsCountOncePerIdAndStamp() {
        val result = TravelProgress(trips + trips)
        assertEquals(10, result.completed)
        assertEquals(listOf("Odisha"), result.regions)
        assertTrue("Coastal wanderer" in result.awards)
    }
}
