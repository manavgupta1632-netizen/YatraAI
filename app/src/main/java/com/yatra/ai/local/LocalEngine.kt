package com.yatra.ai.local

import android.content.Context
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

@Keep
class NativeBridge(private val sink: (ByteArray) -> Boolean) {
    fun piece(bytes: ByteArray) = sink(bytes)
    external fun generate(path: String, prompt: ByteArray, limit: Int): Int
    companion object {
        val available by lazy {
            try { System.loadLibrary("yatralm"); true } catch (_: UnsatisfiedLinkError) { false }
        }
    }
}

internal fun promptFor(request: Request, notes: List<GuideNote>): String {
    fun safe(value: String) = value.replace("<|", "< |")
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
    private val store = ModelStore(context)
    private val guide by lazy { Room.databaseBuilder(context, GuideDatabase::class.java, "guide.db").build() }
    override val installed get() = store.selected?.let(store::ready) == true

    override suspend fun answer(request: Request, append: (String) -> Unit) {
        require(!request.live)
        val notes = guide.notes().retrieve(request.question).ifEmpty {
            guide.notes().retrieve(request.turns.lastOrNull()?.question.orEmpty())
        }
        val job = currentCoroutineContext().job
        val output = java.io.ByteArrayOutputStream()
        var sent = 0
        val count = withContext(Dispatchers.Default) {
            ModelStore.lock.withLock {
                val m = checkNotNull(store.selected)
                check(NativeBridge.available && store.verify(store.file(m), m))
                val bridge = NativeBridge { chunk ->
                    if (chunk.isNotEmpty() && job.isActive) {
                        output.write(chunk)
                        val text = output.toString("UTF-8").trimEnd('\uFFFD')
                        if (text.length > sent) {
                            val delta = text.substring(sent)
                            sent = text.length
                            runBlocking(Dispatchers.Main.immediate) { if (job.isActive) append(delta) }
                        }
                    }
                    job.isActive
                }
                val result = bridge.generate(store.file(m).path, promptFor(request, notes).toByteArray(), 384)
                if (result == -2) bridge.generate(store.file(m).path,
                    promptFor(request.copy(turns = emptyList()), notes).toByteArray(), 384) else result
            }
        }
        check(count > 0 && sent > 0)
        if (notes.isNotEmpty()) append("\n\nOffline guide consulted · " + notes.joinToString { it.place.substringBefore(' ') })
    }
}
