package com.yatra.ai

import android.content.Context
import android.os.*
import android.provider.Settings
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.room.Room
import com.yatra.ai.local.*
import com.yatra.ai.data.remote.Request
import kotlinx.coroutines.runBlocking
import org.junit.*

class OfflineProof {
    @Test fun generateOnDevice() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ModelStore(ctx)
        val model = Lite.Q4_K_M
        Assume.assumeTrue("Install the verified Q4 model first", store.ready(model))
        Assume.assumeTrue(Settings.Global.getInt(ctx.contentResolver, "airplane_mode_on", 0) == 1)
        check(store.verify(store.file(model), model))
        check(NativeBridge.available)
        val db = Room.inMemoryDatabaseBuilder(ctx, GuideDatabase::class.java).build()
        val q = "Which state is Puri in? Answer in one word."
        val notes = try { db.notes().retrieve(q) } finally { db.close() }
        check(notes.single().place.startsWith("Puri"))
        val battery = ctx.getSystemService(android.os.BatteryManager::class.java)
        val power = ctx.getSystemService(android.os.PowerManager::class.java)
        fun charge() = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        fun thermal() = if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else -1
        val before = charge()
        val heat = thermal()
        val out = java.io.ByteArrayOutputStream()
        var first = 0L
        var pss = 0L
        val bridge = NativeBridge {
            if (it.isNotEmpty()) {
                if (first == 0L) first = SystemClock.elapsedRealtime()
                out.write(it)
                if (pss == 0L) pss = Debug.getPss()
            }
            true
        }
        val start = SystemClock.elapsedRealtime()
        val count = bridge.generate(store.file(model).path, promptFor(Request(q,null,false,emptyList()),notes).toByteArray(),32)
        val elapsed = SystemClock.elapsedRealtime() - start
        val answer = out.toString("UTF-8")
        Log.i("YatraProof", "tokens=$count ms=$elapsed firstMs=${first-start} pssKiB=$pss chargeUah=$before/${charge()} thermal=$heat/${thermal()} answer=$answer")
        check(count > 0 && answer.contains("Odisha", true))
        if (InstrumentationRegistry.getArguments().getString("activate") == "yes") store.select(model)
    }
}
