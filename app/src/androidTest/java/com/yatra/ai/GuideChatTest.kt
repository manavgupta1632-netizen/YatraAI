package com.yatra.ai

import android.provider.Settings
import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import com.yatra.ai.ui.screens.AssistantScreen
import com.yatra.ai.ui.screens.DemoHistory
import org.junit.*

class GuideChatTest {
    @get:Rule val compose = createComposeRule()

    @Test fun airplaneChat() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = LlamaEngine(ctx)
        val connected = InstrumentationRegistry.getArguments().getString("allowConnected") == "true"
        if (connected) check(engine.installed) else Assume.assumeTrue(engine.installed)
        fun offline() = Settings.Global.getInt(ctx.contentResolver, "airplane_mode_on", 0) == 1 &&
            Settings.Global.getInt(ctx.contentResolver, "wifi_on", 1) == 0
        if (!connected) Assume.assumeTrue(offline())
        Log.i("GuideChatTest", "Local engine only. Airplane mode with Wi-Fi off = " + offline())
        lateinit var history: DemoHistory
        var chunks = 0
        val tracing = object : LocalEngine by engine {
            override suspend fun answer(request: Request, append: (String) -> Unit) {
                check(!request.live)
                engine.answer(request) { chunks++; append(it) }
            }
        }
        compose.setContent {
            val scope = rememberCoroutineScope()
            history = remember { DemoHistory(scope, engine = tracing) }
            MaterialTheme { AssistantScreen(history, {}, {}, {}) }
        }
        fun send(question: String): String {
            compose.onNode(hasSetTextAction()).performTextReplacement(question)
            compose.onNodeWithText("Send").performClick()
            compose.waitUntil(90000) { !history.current.busy && history.current.turns.lastOrNull()?.question == question }
            return compose.runOnIdle {
                check(history.current.error == null) { history.current.error.orEmpty() }
                history.current.completed.last().reply.also { Log.i("GuideChatTest", it) }
            }
        }
        fun card(city: String, host: String) {
            compose.onNodeWithText("$city · View offline guide").performScrollTo().performClick()
            compose.onNodeWithText(host, substring = true).performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("$city · Hide guide").performScrollTo().performClick()
        }
        val puri = send("Suggest a two-day vegetarian itinerary for Puri under INR 5000.")
        check(puri.contains("Puri Beach") && puri.contains("Jagannath temple area"))
        check(puri.replace(",", "").contains("₹2500") && puri.contains("fully vegetarian"))
        card("Puri", "odishatourism.gov.in")
        compose.runOnIdle { chunks = 0 }
        val state = send("Which state is Puri in? Answer in one word.")
        check(chunks > 1 && state.contains("Odisha", true) && state.endsWith(GUIDE_CONTEXT_MARKER + "Puri"))
        compose.onNodeWithText("Offline AI ·", substring = true).assertExists()
        for (q in listOf("Meghalaya mein waterfalls dekhne ke liye kahan jaun?",
            "मेघालय में सोहरा के पास किस झरने को देख सकते हैं?")) {
            compose.runOnIdle { history.open(history.newLocal()) }
            val reply = send(q)
            check(reply.startsWith("Nohkalikai Falls") && reply.endsWith(GUIDE_ANSWER_MARKER + "Meghalaya"))
            check(reply.contains("Sohra") || reply.contains("सोहरा"))
            card("Meghalaya", "incredibleindia.gov.in")
        }
        for ((question, expected) in listOf(
            "Split ₹1,200 between me and 3 friends" to "₹300 each",
            "3 लोग, ₹400 प्रति व्यक्ति, बजट ₹1100" to "₹100 ज़्यादा",
            "Kya Puri beach abhi khula hai?" to "offline"
        )) {
            compose.runOnIdle { history.open(history.newLocal()); chunks = 0 }
            check(send(question).contains(expected))
            compose.runOnIdle { check(chunks == 1) }
        }
        if (!connected) check(offline())
    }
}
