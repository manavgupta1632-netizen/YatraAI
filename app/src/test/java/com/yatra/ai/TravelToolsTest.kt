package com.yatra.ai

import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.travelToolAnswer
import com.yatra.ai.shared.Turn
import org.junit.Assert.*
import org.junit.Test

class TravelToolsTest {
    @Test fun countSpeakerOnlyWhenAdditionalToTheGroup() {
        assertEquals("₹960 ÷ 4 = ₹240 per person.",
            answer("Mysuru ki cab ka total ₹960 hai. Mere saath 3 dost hain. Equal split mein mera kitna?"))
        assertEquals("₹960 ÷ 3 = ₹320 per person.",
            answer("Taxi ka total ₹960 hai. Hum 3 dost hain. Equal split mein mera kitna?"))
        assertEquals("₹1200 ÷ 5 = ₹240 per person.",
            answer("Delhi mein auto ka total INR 1200 hai, mere saath 4 log hain. Equally split karo"))
        assertNull(answer("Cab ka total ₹900 hai. 3 dost hain. Equal split karo"))
        assertNull(answer("Cab ka total ₹900 hai. Hum 3 dost hain. Ek ne ₹100 diye. Equal split karo"))
    }

    private fun request(q: String) = Request(q, null, false, emptyList())
    private fun answer(q: String) = travelToolAnswer(request(q))?.replace(",", "")

    @Test fun speakerCountsAndLanguages() {
        assertEquals("₹1200 ÷ 3 = ₹400 each.", answer("Split ₹1,200 among 3 friends"))
        assertEquals("₹1200 ÷ 4 = ₹300 each.", answer("Split INR 1200 between me and 3 friends"))
        assertEquals("₹1200 ÷ 4 = ₹300 per person.", answer("₹1200 mere aur 3 doston mein split karo"))
        assertEquals("₹1200 ÷ 3 = ₹400 प्रति व्यक्ति।", answer("₹1200 को 3 लोगों में बराबर बाँटो।"))
        assertTrue(answer("₹503 ko 4 logon mein split karo")!!.contains("1 × ₹125 + 3 × ₹126 = ₹503"))
    }

    @Test fun wholeRupeesAlwaysReconcile() {
        for (n in 2..15) for (total in listOf(1, 17, 1325, 9999999)) {
            val result = answer("Split ₹$total among $n people")!!
            val values = Regex("[0-9]+").findAll(result).map { it.value.toInt() }.toList()
            if (total % n == 0) assertEquals(total, values[2] * n)
            else {
                assertEquals(n, values[2] + values[4])
                assertEquals(total, values[2] * values[3] + values[4] * values[5])
                assertEquals(1, values[5] - values[3])
            }
        }
    }

    @Test fun groupQuotes() {
        assertEquals("4 × ₹350 = ₹1400. ₹100 left.", answer("4 people at ₹350 each, budget ₹1500"))
        assertTrue(answer("3 लोग, ₹400 प्रति व्यक्ति, बजट ₹1100")!!.contains("₹100 ज़्यादा"))
        assertTrue(answer("5 log ₹350 per person budget ₹1750")!!.contains("Poora budget"))
        assertTrue(answer("We're a group of 2 in Puri. Our guide quoted ₹350 each. Can we keep the total within ₹800?")!!.contains("₹100 left"))
        assertTrue(answer("99 tickets at ₹99,99,999 each budget ₹1")!!.contains("₹989999900 over"))
    }

    @Test fun currentStatusIsUnknown() {
        assertTrue(answer("Is the Jaipur museum open now?")!!.contains("offline"))
        assertTrue(answer("क्या आज ट्रेन रद्द है या चल रही है और टिकट उपलब्ध हैं?")!!.contains("ऑफ़लाइन"))
        assertTrue(answer("Kya Puri beach abhi khula hai?")!!.contains("offline"))
        assertNull(answer("Plan a quiet morning in Puri today"))
        assertNull(answer("What is an open return ticket?"))
    }

    @Test fun ambiguousOrUnsupportedRequestsPassThrough() {
        for (q in listOf("Split ₹200 among 0 people", "Split ₹1,2 among 4 friends", "Split ₹350.50 among 3 people",
            "Split ₹600 among 5 friends except Ravi", "Split ₹700 among 3 people plus tolls",
            "3 tickets at ₹100 each, budget ₹500 plus transport")) assertNull(answer(q))
        val req = request("Split ₹350 among 2 friends")
        assertNull(travelToolAnswer(req.copy(rankStops = true)))
        assertNull(travelToolAnswer(req.copy(live = true)))
        assertNull(travelToolAnswer(req.copy(turns = listOf(Turn("One child", "OK", null)))))
    }
}
