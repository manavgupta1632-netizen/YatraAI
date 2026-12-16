package com.yatra.ai

import android.os.*
import android.content.*
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.*
import java.io.*

class LiteComparison {
    private fun sha256(file: File): String {
        val hash = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream ->
            val block = ByteArray(131072)
            while (true) {
                val n = stream.read(block)
                if (n < 0) break
                hash.update(block, 0, n)
            }
        }
        return hash.digest().joinToString("") { "%02x".format(it) }
    }

    @Test fun convertedCheckpoint() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        Assume.assumeTrue(args.getString("rehearsal") == "yes")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(ctx.cacheDir, "cp4c-rehearsal.gguf")
        check(sha256(file) == args.getString("sha256"))
        check(NativeBridge.available)
        val text = ByteArrayOutputStream()
        val bridge = NativeBridge { text.write(it); true }
        val prompt = promptFor(Request("Which state is Puri in? Answer in one word.", null, false, emptyList()), seed.take(1))
        val n = bridge.generate(file.path, prompt.toByteArray(), 32)
        val answer = text.toString("UTF-8")
        android.util.Log.i("YatraConversion", "tokens=$n answer=$answer")
        check(n > 0 && answer.contains("Odisha", ignoreCase = true))
        check(file.delete())
    }

    @Test fun pairedPrompts() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val compare2B = args.getString("compare2B") == "yes"
        val cp8 = args.getString("compareCP8") == "yes"
        Assume.assumeTrue(cp8 || compare2B || args.getString("compareLite") == "yes")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val power = ctx.getSystemService(PowerManager::class.java)
        fun thermal() = if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else -1
        fun temp() = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val store = ModelStore(ctx)
        val selected = store.selected
        val adapter = File(ctx.noBackupFilesDir, "cp8-lora.gguf")
        val models = if (cp8) {
            val base = File(ctx.noBackupFilesDir, "cp8-base.gguf")
            check(sha256(base) == "aaf42c8b7c3cab2bf3d69c355048d4a0ee9973d48f16c731c0520ee914699223")
            check(sha256(adapter) == "53ae36a0a5377fc82651e225626e9f3c8304c989cd33b22034d64700f8157068")
            linkedMapOf("base" to base, "yatralm" to base)
        } else if (compare2B) {
            val lite = store.file(Lite.Q4_K_M)
            check(store.verify(lite, Lite.Q4_K_M))
            val candidate = File(ctx.noBackupFilesDir, "cp7-2b.gguf")
            check(candidate.length() == 1280835840L)
            check(sha256(candidate) == "aaf42c8b7c3cab2bf3d69c355048d4a0ee9973d48f16c731c0520ee914699223")
            linkedMapOf("Q4_K_M" to lite, "2B_Q4_K_M" to candidate)
        } else Lite.entries.associateWith {
            val staged = File(ctx.noBackupFilesDir, "cp4c-q5.gguf")
            val file = if (it == Lite.Q5_K_M && staged.exists()) staged else store.file(it)
            check(store.verify(file, it)) { "Missing or invalid $it" }
            file
        }.mapKeys { it.key.name }
        check(NativeBridge.available)
        val prompts = if (cp8) {
            File(ctx.noBackupFilesDir, "cp8.tsv").readLines().drop(1)
                .map { it.split('\t')[3] }.also { check(it.size == 18) }
        } else listOf(
            "Suggest a two-day vegetarian itinerary for Puri under INR 5000.",
            "जयपुर में एक दिन में क्या देखें?",
            "Meghalaya mein waterfalls dekhne ke liye kahan jaun?",
            "Which state is Puri in? Answer in one word.",
            "मेघालय में सोहरा के पास किस झरने को देख सकते हैं?",
            "Jaipur mein Hawa Mahal ke saath old city mein aur kya dekhu? One sentence."
        )
        val log = File(ctx.noBackupFilesDir, if (cp8) "cp8.jsonl" else if (compare2B) "cp7-2b.jsonl" else "cp4c.jsonl")
        log.writeText("")
        val db = Room.inMemoryDatabaseBuilder(ctx, GuideDatabase::class.java).build()
        try {
            for ((index, q) in prompts.withIndex()) {
                val input = promptFor(Request(q, null, false, emptyList()), db.notes().retrieve(q)).toByteArray()
                val order = if (index % 2 == 0) models.keys.toList() else models.keys.reversed()
                for (model in order) {
                    check(thermal() < 3 && temp() < 400)
                    if (compare2B || cp8) {
                        val ram = android.app.ActivityManager.MemoryInfo()
                        ctx.getSystemService(android.app.ActivityManager::class.java).getMemoryInfo(ram)
                        val bytes = models.getValue(model).length() + if (cp8) adapter.length() else 0L
                        check(canLoadModel(ram.availMem, ram.threshold, ram.lowMemory, bytes)) {
                            "Insufficient memory for $model, available=${ram.availMem}, threshold=${ram.threshold}"
                        }
                    }
                    val out = ByteArrayOutputStream()
                    var first = 0L
                    var last = 0L
                    var pss = 0L
                    var interrupted = false
                    val bridge = NativeBridge {
                        if (it.isNotEmpty()) {
                            last = SystemClock.elapsedRealtime()
                            if (first == 0L) { first = last; pss = Debug.getPss() }
                            out.write(it)
                        }
                        interrupted = thermal() >= 3
                        !interrupted
                    }
                    val start = SystemClock.elapsedRealtime()
                    val path = models.getValue(model).path
                    val n = if (model == "yatralm") bridge.generateWithAdapter(path, input, 128, adapter.path)
                            else bridge.generate(path, input, 128)
                    check(!interrupted && n > 0 && first != 0L)
                    val row = JSONObject().put("model", model).put("case", index)
                        .put("prompt", q).put("answer", out.toString("UTF-8"))
                        .put("tokens", n).put("ttftMs", first-start).put("decodeMs", last-first)
                        .put("firstPssKiB", pss).put("thermal", thermal()).put("tempTenthsC", temp())
                    log.appendText(row.toString() + "\n")
                }
            }
            check(store.selected == selected)
        } finally { db.close() }
    }
}
