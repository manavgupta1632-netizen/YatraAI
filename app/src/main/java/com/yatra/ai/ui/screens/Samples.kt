package com.yatra.ai.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.runtime.*
import com.yatra.ai.R
import com.yatra.ai.shared.Turn
import com.yatra.ai.shared.mockTurn
import com.yatra.ai.data.remote.ChatStream
import kotlinx.coroutines.*
import com.yatra.ai.core.database.ChatRow
import com.yatra.ai.core.database.ChatDao
import com.yatra.ai.data.remote.ChatFailure
import com.yatra.ai.data.remote.Request
import java.util.UUID

internal typealias Sample = com.yatra.ai.shared.Sample
internal val samples = com.yatra.ai.shared.samples
internal fun rupees(value: Int) = com.yatra.ai.shared.rupees(value)

@get:DrawableRes
internal val Sample.photo get() = when (city) {
    "Puri" -> R.drawable.puri
    "Jaipur" -> R.drawable.jaipur
    else -> R.drawable.darjeeling
}

internal class DemoChat(val live: Boolean = false, val id: String = UUID.randomUUID().toString()) {
    val local get() = id.startsWith("local-")
    val label get() = when { local -> "YatraLM"; live -> "Live"; else -> "Mock" }
    val completed = mutableListOf<Turn>()
    val turns = mutableStateListOf<Turn>()
    val title get() = turns.firstOrNull()?.question ?: "New conversation"
    var busy by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var job: Job? = null

    fun send(input: String) {
        if (input.isNotBlank()) turns.add(mockTurn(input.trim(), turns.lastOrNull { it.plan != null }?.plan))
    }
}

internal class DemoHistory(
    private val scope: CoroutineScope? = null,
    private val client: ChatStream? = null,
    private val dao: ChatDao? = null,
    private val engine: com.yatra.ai.local.LocalEngine? = null
) {
    val chats = mutableStateListOf<DemoChat>()
    fun newLocal() = DemoChat(id = "local-" + UUID.randomUUID())
    var current by mutableStateOf(if (engine?.installed == true) newLocal() else DemoChat())
        private set

    var storageWarning by mutableStateOf(false)
        private set

    init {
        if (dao != null) scope?.launch {
            try {
                val saved = dao.load()
                val sessions = linkedMapOf<String, DemoChat>()
                for (row in saved) {
                    if (chats.any { it.id == row.conversation }) continue
                    val chat = sessions.remove(row.conversation) ?: DemoChat(row.live, row.conversation)
                    val turn = Turn(row.question, row.answer, samples.find { it.city == row.city })
                    chat.turns.add(turn)
                    chat.completed.add(turn)
                    sessions[row.conversation] = chat
                }
                chats.addAll(sessions.values.reversed())
            } catch (_: android.database.SQLException) {
                storageWarning = true
            }
        }
    }

    private suspend fun persist(chat: DemoChat, turn: Turn) {
        chat.completed.add(turn)
        try {
            dao?.append(ChatRow(conversation = chat.id, question = turn.question,
                answer = turn.reply, city = turn.plan?.city, live = chat.live))
        } catch (_: android.database.SQLException) {
            storageWarning = true
        }
    }

    fun useInstalledModel() {
        if (engine?.installed == true && current.turns.isEmpty() && !current.live) open(newLocal())
    }

    fun open(chat: DemoChat) {
        current = chat
    }

    fun send(input: String, retry: Boolean = false, offline: Boolean = false) {
        val chat = current
        val question = input.trim()
        if (question.isEmpty() || chat.busy) return
        if ((chat.local && offline) || (chat.live && (offline || !com.yatra.ai.BuildConfig.DEBUG))) {
            open(DemoChat())
            send(question, offline = true)
            return
        }
        if (retry) {
            if (chat.error == null) return
            chat.turns.removeAt(chat.turns.lastIndex)
        }
        if (!retry && chat.error != null && chat.turns.isNotEmpty()) {
            val last = chat.turns.last()
            chat.turns[chat.turns.lastIndex] = last.copy(reply = last.reply + " (Interrupted)")
        }
        chat.error = null
        chats.remove(chat)
        chats.add(0, chat)
        if (scope == null || (!chat.local && (offline || client == null || !com.yatra.ai.BuildConfig.DEBUG || (!chat.live && engine != null && !chat.id.startsWith("server-"))))) {
            chat.send(question)
            val turn = chat.turns.last()
            scope?.launch { persist(chat, turn) }
            return
        }
        val previous = chat.turns.lastOrNull { it.plan != null }?.plan
        val index = chat.turns.size
        chat.turns.add(Turn(question, "", null))
        chat.busy = true
        chat.job = scope.launch {
            try {
                val request = Request(question, previous?.city, chat.live, chat.completed.takeLast(4))
                val append: (String) -> Unit = { chunk ->
                    val turn = chat.turns[index]
                    chat.turns[index] = turn.copy(reply = turn.reply + chunk)
                }
                val city = if (chat.local) {
                    checkNotNull(engine).answer(request, append)
                    null
                } else checkNotNull(client).stream(request, append)
                chat.turns[index] = chat.turns[index].copy(plan = samples.find { it.city == city })
                persist(chat, chat.turns[index])
            } catch (failure: com.yatra.ai.local.RepeatedOutput) {
                chat.error = failure.message
            } catch (failure: com.yatra.ai.local.LocalMemoryPressure) {
                chat.error = failure.message
            } catch (failure: ChatFailure) {
                chat.error = failure.message
            } catch (cancelled: CancellationException) {
                chat.error = "Reply stopped."
                throw cancelled
            } catch (_: Exception) {
                chat.error = if (chat.local) "Local generation failed. Check your installed model in History or shorten the question." else "Could not finish the reply. Check the local server and ADB connection."
            } finally {
                chat.busy = false
            }
        }
    }
}
