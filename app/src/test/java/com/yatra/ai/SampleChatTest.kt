package com.yatra.ai

import com.yatra.ai.ui.screens.DemoChat
import com.yatra.ai.ui.screens.DemoHistory
import com.yatra.ai.ui.screens.samples
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.yatra.ai.data.remote.ChatStream
import kotlinx.coroutines.*

class SampleChatTest {
    @Test
    fun followUpsUseTheLatestRouteAndKeepTheOriginalConversation() {
        val history = DemoHistory()
        history.send("Puri for ₹5,000")
        val first = history.current
        history.send("Mountains instead")
        history.send("Show costs")
        assertEquals(listOf("Puri", "Darjeeling", "Darjeeling"), first.turns.map { it.plan?.city })
        assertTrue(first.turns.last().reply.contains("2,400"))
        history.open(DemoChat())
        history.send("Jaipur")
        assertEquals(2, history.chats.size)
        history.open(first)
        assertEquals(3, history.current.turns.size)
    }

    @Test
    fun estimatesAndShortfallMatchTheDisplayedRoutes() {
        assertEquals(listOf(4200, 6700, 3800), samples.map { it.total })
        val chat = DemoChat()
        chat.send("Darjeeling for ₹5,000")
        assertTrue(chat.turns.single().reply.contains("1,700"))
    }

    @Test fun cancelledStreamCanRetryWithoutDuplicateTurns() = runBlocking {
        var attempts = 0
        val history = DemoHistory(this, ChatStream { _, append ->
            append("Puri")
            if (++attempts == 1) awaitCancellation()
            "Puri"
        })
        history.send("Puri")
        yield()
        val chat = history.current
        assertEquals("Puri", chat.turns.single().reply)
        chat.job!!.cancelAndJoin()
        assertTrue(!chat.busy && chat.error != null)
        history.send("Puri", retry = true)
        chat.job!!.join()
        assertEquals("Puri", chat.turns.single().plan?.city)
        assertTrue(!chat.busy && chat.error == null)
    }
}
