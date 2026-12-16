package com.yatra.ai

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.local.*
import com.yatra.ai.ui.starter
import com.yatra.ai.core.database.YatraDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class GuideTest {
    @Test fun offlineGroupFareIncludesSpeaker() = runBlocking {
        val engine = LlamaEngine(InstrumentationRegistry.getInstrumentation().targetContext)
        for ((group, expected) in listOf("Mere saath 3 dost" to "₹240", "Hum 3 dost" to "₹320")) {
            val reply = StringBuilder()
            engine.answer(com.yatra.ai.data.remote.Request(
                "Mysuru ki cab ka total ₹960 hai. $group hain. Equal split mein mera kitna?",
                null, false, emptyList()
            )) { reply.append(it) }
            check(reply.endsWith("= $expected per person."))
        }
    }

    @Test fun localChatConsultsNewGuide() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = LlamaEngine(ctx)
        org.junit.Assume.assumeTrue(engine.installed)
        val reply = StringBuilder()
        engine.answer(com.yatra.ai.data.remote.Request(
            "Which state is Agra in? Reply with the state name only.", null, false, emptyList()
        )) { reply.append(it) }
        check(reply.contains("Uttar Pradesh", ignoreCase = true))
        check(reply.endsWith("Offline guide consulted · Agra"))
    }
    @Test fun existingJournalOpens() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.databaseBuilder(ctx, YatraDatabase::class.java, "yatra.db").build()
        try {
            db.chatDao().load()
            db.savedTripDao().observeAll().first()
            check(db.openHelper.readableDatabase.version == 4)
        } finally { db.close() }
    }
    @Test fun refreshAndRetrieve() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(ctx, GuideDatabase::class.java).build()
        try {
            val dao = db.notes()
            dao.add(seed.take(5))
            check(dao.retrieve("काशी में क्या देखें?").single() == guideFor("Banaras")!!.note)
            check(dao.count() == catalogue.size)
            for (guide in catalogue) {
                check(guide.source.startsWith("https://"))
                for (key in guide.keys) {
                    check(dao.retrieve(key).single() == guide.note)
                    check(starter(key, 4000, 1).days.first().first().activity == guide.stops.first())
                }
            }
            check(dao.retrieve("Puri OR * आगरा").size == 2)
            check(dao.retrieve("unknown").isEmpty())
        } finally { db.close() }
    }
}
