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
                db.chatDao().append(ChatRow(conversation = conversation, question = "Puri?", answer = "Odisha", city = null, live = false))
            } finally { db.close() }
            val reopened = open()
            try {
                check(reopened.savedTripDao().observeAll().first().single() == SavedTripEntity("trip", "Coast", "Puri", true))
                val row = reopened.chatDao().load().single()
                check(!row.live && row.conversation == conversation && row.answer == "Odisha")
            } finally { reopened.close() }
        } finally { ctx.deleteDatabase(name) }
    }
}
