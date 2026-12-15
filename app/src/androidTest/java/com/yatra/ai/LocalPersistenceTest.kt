package com.yatra.ai

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.core.database.*
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class LocalPersistenceTest {
    @Test fun reopenJournal() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "cp4b-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(ctx, YatraDatabase::class.java, name).build()
        val conversation = "local-${UUID.randomUUID()}"
        try {
            val db = open()
            try {
                db.savedTripDao().add(SavedTripEntity("trip", "Coast", "Puri"))
                db.savedTripDao().setCompleted("trip", true)
                val plan = com.yatra.ai.ui.starter("Puri", 5000, 2)
                db.savedTripDao().savePlan(SavedTripEntity("trip", "Coast", "Puri", itinerary = plan.encode()))
                db.savedTripDao().savePlan(SavedTripEntity("trip", "Coast", "Puri", itinerary = plan.copy(budget = 6000).encode()))
                db.chatDao().append(ChatRow(conversation = conversation, question = "Puri?", answer = "Odisha", city = null, live = false))
            } finally { db.close() }
            val reopened = open()
            try {
                val trip = reopened.savedTripDao().observeAll().first().single()
                check(trip.completed && trip.title == "Coast")
                check(com.yatra.ai.ui.RoutePlan.decode(checkNotNull(trip.itinerary)).budget == 6000)
                val row = reopened.chatDao().load().single()
                check(!row.live && row.conversation == conversation && row.answer == "Odisha")
            } finally { reopened.close() }
        } finally { ctx.deleteDatabase(name) }
    }
}
