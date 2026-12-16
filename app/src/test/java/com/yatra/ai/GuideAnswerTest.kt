package com.yatra.ai

import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import com.yatra.ai.shared.Turn
import org.junit.Assert.*
import org.junit.Test

class GuideAnswerTest {
    private fun request(q: String) = Request(q, null, false, emptyList())
    private fun answer(q: String) = guideAnswer(request(q), destinationsIn(q).map { it.note })

    @Test fun preservesSourceCards() {
        assertEquals(listOf("Puri"), replyGuides("Plan\n\nOffline guide · Puri").map { it.name })
        assertEquals(listOf("Agra", "Jaipur"), replyGuides("Trip\n\nOffline guide consulted · Agra, Jaipur").map { it.name })
        assertTrue(replyGuides("Jaipur").isEmpty())
    }

    @Test fun usesGuideAndTravellerLimit() {
        val reply = answer("Suggest a two-day vegetarian itinerary for Puri under INR 5000.")!!
        assertTrue(reply.startsWith("Day 1 · Puri Beach\nDay 2 · Jagannath temple area"))
        assertTrue(reply.contains("fully vegetarian"))
        assertEquals(listOf("₹2500", "₹5000"), Regex("₹[0-9]+").findAll(reply.replace(",", "")).map { it.value }.toList())
        assertTrue(answer("जयपुर में तीन दिन का शाकाहारी प्लान ₹4,501 में बनाओ")!!.replace(",", "").contains("रोज़ की सीमा ₹1500"))
        assertTrue(answer("Agra ke liye do din ka veg trip Rs. 2800 mein batao")!!.contains("Din 2 · Agra Fort"))
    }

    @Test fun townIsNotTheWaterfall() {
        for (q in listOf("Meghalaya mein waterfalls dekhne ke liye kahan jaun?",
            "मेघालय में सोहरा के पास किस झरने को देख सकते हैं?", "Which waterfall is near Sohra?")) {
            val reply = answer(q)!!
            assertTrue(reply.startsWith("Nohkalikai Falls"))
            assertTrue(reply.contains("Sohra") || reply.contains("सोहरा"))
            assertFalse(reply.contains("₹"))
        }
        for (guide in catalogue) guide.waterfall?.let {
            assertTrue(it.name in guide.stops && it.nearbyTown in guide.stops)
        }
    }

    @Test fun noLostConstraintsOrHistory() {
        val q = "Plan a two-day vegetarian trip to Jaipur under ₹5000"
        for (extra in listOf(" without Hawa Mahal", " per person", " and Agra", " excluding ₹300", ".50", "0,000"))
            assertNull(answer(q + extra))
        assertNull(answer("Plan a three-day vegetarian trip to Puri under ₹4000"))
        assertNull(answer("Plan a two-day vegetarian trip to Sohra under ₹4000"))
        assertNull(answer("Which waterfall is near Shillong?"))
        val notes = listOf(guideFor("Jaipur")!!.note)
        assertNull(guideAnswer(request(q).copy(rankStops = true), notes))
        assertNull(guideAnswer(request(q).copy(live = true), notes))
        assertNull(guideAnswer(request(q).copy(turns = listOf(Turn("No palaces", "OK", null))), notes))
        assertNull(guideAnswer(request(q), emptyList()))
        assertNull(guideAnswer(request(q), listOf(guideFor("Puri")!!.note)))
    }
}
