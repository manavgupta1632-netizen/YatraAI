package com.yatra.ai.local

import android.content.Context
import android.app.ActivityManager
import androidx.annotation.Keep
import androidx.room.Room
import com.yatra.ai.data.remote.Request
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withLock

interface LocalEngine {
    val installed: Boolean
    suspend fun answer(request: Request, append: (String) -> Unit)
}

class LocalMemoryPressure : Exception("Memory is low. Close other apps and retry, or use an offline sample.")
class RepeatedOutput : Exception("Yatri started repeating a phrase. Try a shorter question or choose another model in History.")

internal fun repeatingTail(text: String): Boolean {
    val words = text.takeLast(384).trimEnd().split(Regex("\\s+"))
    // Five identical short phrases at the end of a streamed reply.
    return (1..6).any { width ->
        val end = words.size
        end >= 5 * width && (1..4 * width).all { i ->
            words[end - i].equals(words[end - i - width], ignoreCase = true)
        }
    }
}

internal fun canLoadModel(available: Long, threshold: Long, low: Boolean, size: Long): Boolean =
    !low && available - threshold >= size + 192L * 1024 * 1024

@Keep
class NativeBridge(private val sink: (ByteArray) -> Boolean) {
    fun piece(bytes: ByteArray) = sink(bytes)
    external fun generate(path: String, prompt: ByteArray, limit: Int): Int
    external fun generateWithAdapter(path: String, prompt: ByteArray, limit: Int, adapter: String): Int
    companion object {
        val available by lazy {
            try { System.loadLibrary("yatralm"); true } catch (_: UnsatisfiedLinkError) { false }
        }
    }
}

internal fun promptFor(request: Request, notes: List<GuideNote>): String {
    fun safe(value: String) = value.replace("<|", "< |")
    if (request.rankStops) {
        return "<|im_start|>system\nOrder the given options. Output only comma-separated option letters.<|im_end|>\n" +
            "<|im_start|>user\n${safe(request.question)}<|im_end|>\n<|im_start|>assistant\n<think>\n\n</think>\n\n"
    }
    return buildString {
        append("<|im_start|>system\nYou are Yatri, an India travel guide. Reply briefly in the user's language. Label estimates. Never invent current prices or schedules. Offline notes:\n")
        if (notes.isNotEmpty()) {
            append("Use only listed places. Keep names exact. No invented venues or facts. Give each suggestion once.\n")
        }
        notes.forEach {
            append("${it.place}: ${it.note}\n")
            when (it.place.substringBefore(' ')) {
                "Jaipur" -> if (request.question.any { c -> c in '\u0900'..'\u097f' })
                    append("जयपुर में सुबह हवा महल और दोपहर में सिटी पैलेस देखें। आमेर किले के लिए अलग समय रखें। इन्हीं नामों का उपयोग करें।\n")
                "Meghalaya" -> append("Sohra is a town. Nohkalikai Falls is the only waterfall in these notes.\n")
            }
        }
        append("<|im_end|>\n")
        request.turns.takeLast(2).forEach {
            append("<|im_start|>user\n${safe(it.question.take(140))}<|im_end|>\n")
            append("<|im_start|>assistant\n${safe(it.reply.take(260))}<|im_end|>\n")
        }
        append("<|im_start|>user\n${safe(request.question)}<|im_end|>\n<|im_start|>assistant\n<think>\n\n</think>\n\n")
    }
}

@Singleton
class LlamaEngine @Inject constructor(@ApplicationContext context: Context) : LocalEngine {
    private val manager = context.getSystemService(ActivityManager::class.java)
    private val store = ModelStore(context)
    private val guide by lazy { Room.databaseBuilder(context, GuideDatabase::class.java, "guide.db").build() }
    override val installed get() = store.selected?.let(store::ready) == true

    override suspend fun answer(request: Request, append: (String) -> Unit) {
        require(!request.live)
        travelToolAnswer(request)?.let {
            append(it)
            return
        }
        val notes = guide.notes().retrieve(request.question).ifEmpty {
            guide.notes().retrieve(request.turns.lastOrNull()?.question.orEmpty())
        }
        guideAnswer(request, notes)?.let {
            append(it + GUIDE_ANSWER_MARKER + notes.single().place.substringBefore(' '))
            return
        }
        val job = currentCoroutineContext().job
        val output = java.io.ByteArrayOutputStream()
        var sent = 0
        val count = withContext(Dispatchers.Default) {
            ModelStore.lock.withLock {
                val m = checkNotNull(store.selected)
                val memory = ActivityManager.MemoryInfo()
                manager.getMemoryInfo(memory)
                if (!canLoadModel(memory.availMem, memory.threshold, memory.lowMemory, m.size)) {
                    throw LocalMemoryPressure()
                }
                check(NativeBridge.available && store.verify(store.file(m), m))
                var repeating = false
                val bridge = NativeBridge { chunk ->
                    if (chunk.isNotEmpty() && job.isActive) {
                        output.write(chunk)
                        val text = output.toString("UTF-8").trimEnd('\uFFFD')
                        if (repeatingTail(text)) {
                            repeating = true
                            return@NativeBridge false
                        }
                        if (text.length > sent) {
                            val delta = text.substring(sent)
                            sent = text.length
                            runBlocking(Dispatchers.Main.immediate) { if (job.isActive) append(delta) }
                        }
                    }
                    job.isActive
                }
                val limit = if (request.rankStops) 16 else 384
                val result = bridge.generate(store.file(m).path, promptFor(request, notes).toByteArray(), limit)
                val generated = if (result == -2) bridge.generate(store.file(m).path,
                    promptFor(request.copy(turns = emptyList()), notes).toByteArray(), limit) else result
                if (repeating) throw RepeatedOutput()
                generated
            }
        }
        check(count > 0 && sent > 0)
        if (notes.isNotEmpty() && !request.rankStops) {
            append(GUIDE_CONTEXT_MARKER + notes.joinToString { it.place.substringBefore(' ') })
        }
    }
}
