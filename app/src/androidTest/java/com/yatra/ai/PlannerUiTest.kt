package com.yatra.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.core.database.YatraDatabase
import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.LocalEngine
import com.yatra.ai.ui.TripPlanner
import com.yatra.ai.ui.screens.PlanEditor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*

class PlannerUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun localPlanner() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = com.yatra.ai.local.LlamaEngine(ctx)
        Assume.assumeTrue(engine.installed)
        val db = Room.inMemoryDatabaseBuilder(ctx, YatraDatabase::class.java).build()
        try {
            runBlocking {
                var detail = ""
                val tracing = object : LocalEngine by engine {
                    override suspend fun answer(request: Request, append: (String) -> Unit) {
                        try {
                            engine.answer(request) { detail += it; append(it) }
                        } catch (e: Exception) {
                            detail += e.toString()
                            throw e
                        }
                    }
                }
                val planner = TripPlanner(this, tracing, db.savedTripDao())
                planner.open()
                planner.generate(com.yatra.ai.ui.starter("Puri", 5000, 2), "Beach first")
                while (planner.busy) kotlinx.coroutines.delay(100)
                check(planner.plan!!.total == 2200)
                check(planner.message.startsWith("YatraLM selected")) { planner.message + detail }
            }
        } finally { db.close() }
    }
    @Test fun editAndSave() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(ctx, YatraDatabase::class.java).build()
        val fake = object : LocalEngine {
            override val installed = true
            override suspend fun answer(request: Request, append: (String) -> Unit) {
                check(!request.live)
                append("""[["Puri Beach"],["Jagannath temple area"]]""")
            }
        }
        try {
            compose.setContent {
                val scope = rememberCoroutineScope()
                val planner = androidx.compose.runtime.remember {
                    TripPlanner(scope, fake, db.savedTripDao()).apply { open(question = "2 days Puri under ₹5000") }
                }
                MaterialTheme { if (planner.visible) PlanEditor(planner) }
            }
            compose.onNodeWithText("Create itinerary").performScrollTo().performClick()
            compose.onNodeWithText("Puri · View offline guide").performScrollTo().performClick()
            compose.onNodeWithText("odishatourism.gov.in", substring = true).assertExists()
            compose.onNodeWithText("Puri · Hide guide").performClick()
            compose.onNodeWithText("Puri Beach").performScrollTo().performClick()
            compose.onNode(hasText("Puri Beach") and hasSetTextAction()).performTextReplacement("Beach walk")
            compose.onNodeWithText("Apply").performClick()
            compose.onNodeWithText("Beach walk").assertExists()
            compose.onNodeWithText("Save itinerary").performClick()
            compose.waitUntil(5000) { compose.onAllNodesWithText("Done").fetchSemanticsNodes().isNotEmpty() }
            val trip = runBlocking { db.savedTripDao().observeAll().first().single() }
            check(trip.itinerary!!.contains("Beach walk"))
        } finally { db.close() }
    }
}
