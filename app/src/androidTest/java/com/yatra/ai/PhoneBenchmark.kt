package com.yatra.ai

import android.os.*
import android.provider.Settings
import android.util.Log
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.*

class PhoneBenchmark {
    @Test fun localTravelPrompts() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        Assume.assumeTrue(args.getString("benchmark") == "yes")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val airplane = Settings.Global.getInt(ctx.contentResolver, "airplane_mode_on", 0) == 1
        val wifi = Settings.Global.getInt(ctx.contentResolver, "wifi_on", 0) != 0
        Log.i("YatraBench", "airplane=$airplane wifi=$wifi abi=${Build.SUPPORTED_ABIS.first()}")
        if (args.getString("connectedBaseline") != "yes") check(airplane && !wifi)
        val store = ModelStore(ctx)
        val model = Lite.Q4_K_M
        check(NativeBridge.available && store.verify(store.file(model), model))
        val power = ctx.getSystemService(PowerManager::class.java)
        val battery = ctx.getSystemService(BatteryManager::class.java)
        fun charge() = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        fun heat() = if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else -1
        val guide = Room.inMemoryDatabaseBuilder(ctx, GuideDatabase::class.java).build()
        val prompts = listOf("Suggest a two-day vegetarian itinerary for Puri under INR 5000.",
            "जयपुर में एक दिन में क्या देखें?", "Meghalaya mein waterfalls dekhne ke liye kahan jaun?")
        try {
            for ((index, q) in prompts.withIndex()) {
                val data = promptFor(Request(q, null, false, emptyList()), guide.notes().retrieve(q))
                val out = ByteArrayOutputStream()
                var first = 0L
                var last = 0L
                var peak = 0L
                val startHeat = heat()
                val before = charge()
                val charging = battery.isCharging
                val bridge = NativeBridge {
                    if (it.isNotEmpty()) {
                        last = SystemClock.elapsedRealtime()
                        if (first == 0L) first = last
                        out.write(it)
                        peak = maxOf(peak, Debug.getPss())
                    }
                    heat() < 3
                }
                check(startHeat < 3)
                val start = SystemClock.elapsedRealtime()
                val n = bridge.generate(store.file(model).path, data.toByteArray(), 96)
                val rate = if (last > first) (n-1)*1000.0/(last-first) else 0.0
                Log.i("YatraBench", "case=$index tokens=$n ttftMs=${first-start} decodeTps=$rate sampledPssKiB=$peak charging=$charging chargeUah=$before/${charge()} thermal=$startHeat/${heat()} text=${out.toString("UTF-8")}")
                check(n > 0 && first > 0 && heat() < 3)
            }
        } finally { guide.close() }
    }
}
