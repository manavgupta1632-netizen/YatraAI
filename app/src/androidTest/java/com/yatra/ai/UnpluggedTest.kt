package com.yatra.ai

import android.content.Intent
import android.content.IntentFilter
import android.os.*
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import kotlinx.coroutines.*
import org.junit.*
import java.io.File

class UnpluggedTest {
    @Test fun sustained() = runBlocking {
        Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("unplugged") == "yes")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val idle = InstrumentationRegistry.getArguments().getString("idle") == "yes"
        val file = File(ctx.noBackupFilesDir, if (idle) "cp4c-idle.csv" else "cp4b-energy.csv")
        val model = Lite.Q4_K_M
        val store = ModelStore(ctx)
        val power = ctx.getSystemService(PowerManager::class.java)
        val battery = ctx.getSystemService(BatteryManager::class.java)
        fun info() = checkNotNull(ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
        fun plugged() = info().getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) != 0
        fun heat() = if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else -1
        fun temp() = info().getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        fun level() = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        fun charge() = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        fun now() = SystemClock.elapsedRealtime()
        file.writeText("phase,elapsedMs,percent,chargeUah,tempTenthsC,thermal,tokens,firstMs,decodeMs,pssKiB\n")
        check(NativeBridge.available && store.verify(store.file(model), model))
        val wake = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Yatra:OfflineBenchmark")
        wake.acquire(1060000L)
        try {
            file.appendText("waiting\n")
            val deadline = now() + 120000
            while (plugged() && now() < deadline) delay(1000)
            if (plugged()) { file.appendText("timeout\n"); return@runBlocking }
            val start = now()
            fun safe() = !plugged() && level() > 20 && heat() < 3 && temp() in 0..399
            fun record(phase: String, tokens: Int = 0, first: Long = 0, decode: Long = 0, pss: Long = 0) {
                file.appendText("$phase,${now()-start},${level()},${charge()},${temp()},${heat()},$tokens,$first,$decode,$pss\n")
            }
            val prompt = promptFor(Request("Give a detailed two-day vegetarian trip plan for Puri with a budget breakdown.", null, false, emptyList()), seed.take(1)).toByteArray()
            record("start")
            while (now()-start < 900000 && safe()) {
                if (idle) {
                    delay(1000)
                    if ((now() - start) / 1000 % 15 == 0L) record("idle")
                    continue
                }
                var first = 0L
                var last = 0L
                var pss = 0L
                var checked = 0L
                var stop = false
                val bridge = NativeBridge {
                    val t = now()
                    if (it.isNotEmpty()) {
                        if (first == 0L) { first = t; pss = Debug.getPss() }
                        last = t
                    }
                    if (t-checked >= 1000) { checked = t; stop = !safe() || t-start >= 900000 }
                    !stop
                }
                val t = now()
                val n = bridge.generate(store.file(model).path, prompt, 128)
                record(if (stop) "partial" else "run", n, if (first == 0L) 0 else first-t, last-first, pss)
                if (stop || n <= 0) break
            }
            record(if (now()-start >= 900000) "finished" else "stopped")
        } finally {
            if (wake.isHeld) wake.release()
        }
    }
}
