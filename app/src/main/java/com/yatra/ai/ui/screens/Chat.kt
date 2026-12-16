package com.yatra.ai.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.yatra.ai.core.designsystem.YatriMascot
import com.yatra.ai.local.*


@Composable
internal fun HistoryPage(history: DemoHistory, resume: () -> Unit) {
    Page {
        Heading("Conversation history")
        Text("Completed replies are saved on this device.")
        ModelPanel { history.open(history.newLocal()); resume() }
        if (com.yatra.ai.BuildConfig.DEBUG) {
            LiveChatButton(history, resume)
            TextButton({
                history.open(DemoChat(id = "server-" + java.util.UUID.randomUUID()))
                resume()
            }) { Text("Test Ktor mock server") }
        }
        Button(onClick = {
            history.open(DemoChat())
            resume()
        }) { Text("New mock chat") }
        if (history.chats.isEmpty()) Text("Your first question will appear here.")
        history.chats.forEach { chat ->
            OutlinedButton(onClick = {
                history.open(chat)
                resume()
            }, modifier = Modifier.fillMaxWidth()) { Text((chat.label + " · ") + chat.title, maxLines = 2) }
        }
    }
}

@Composable
internal fun AssistantScreen(history: DemoHistory, showHistory: () -> Unit, open: (Sample) -> Unit, plan: (String) -> Unit) {
    val chat = history.current
    val list = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
    val clipboard = LocalClipboardManager.current
    var draft by rememberSaveable(chat) { mutableStateOf("") }
    val typing = chat.busy
    val send: (String) -> Unit = {
        history.send(it)
        draft = ""
        keyboard?.hide()

    }
    LaunchedEffect(chat, chat.turns.size) {
        if (chat.turns.isNotEmpty()) {
            list.scrollToItem(chat.turns.lastIndex)

        }
    }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            YatriMascot(Modifier.size(46.dp), animate = typing)
            Text("Yatri · " + chat.label, Modifier.weight(1f).padding(start = 8.dp),
                style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = showHistory) { Text("History") }
        }
        if (!chat.live) TextButton({
            plan(draft.ifBlank { chat.turns.lastOrNull()?.question.orEmpty() })
        }, enabled = !typing) { Text("Plan a trip offline") }
        if (history.storageWarning) Text("Chat storage unavailable", color = MaterialTheme.colorScheme.error)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list,
            verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
            if (chat.turns.isEmpty()) item {
                YatriMascot(Modifier.size(108.dp))
                Heading("Where shall we go?")
                if (chat.local) {
                    Text("Offline · Pretrained Lite. Verify travel details before leaving.")
                } else if (chat.live) {
                    Text("Adaption uses credits. Each message includes up to four recent exchanges from this chat.")
                } else {
                    Text("Try a scripted trip from Bhubaneswar to Puri for ₹5,000.")
                    ModelPanel { history.open(history.newLocal()) }
                }
            }
            items(chat.turns.size) { index ->
                val turn = chat.turns[index]
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(Modifier.align(Alignment.End).fillMaxWidth(.87f),
                        shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary) {
                        Text(turn.question, Modifier.padding(14.dp))
                    }
                    if (turn.reply.isNotEmpty()) {
                        if (chat.local && GUIDE_ANSWER_MARKER !in turn.reply) {
                            Text("Offline AI · Verify costs, timings and access locally.",
                                style = MaterialTheme.typography.labelSmall)
                        }
                        Text(turn.reply)
                    }
                    if (typing && index == chat.turns.lastIndex) {
                        Text(if (chat.local) "Thinking offline…" else if (turn.reply.isEmpty()) "Connecting…" else "Receiving reply…")
                    } else if (index == chat.turns.lastIndex && chat.error != null) {
                        Text(chat.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        Row {
                            TextButton(onClick = { history.send(turn.question, retry = true) }) { Text(if (chat.live) "Retry · credits" else "Retry") }
                            TextButton(onClick = { history.send(turn.question, retry = true, offline = true) }) {
                                Text("Use offline sample")
                            }
                        }
                    } else if (turn.reply.isNotEmpty()) {
                        if (chat.local) {
                            replyGuides(turn.reply).forEach { GuideCard(it) }
                        }
                        turn.plan?.let { SampleRow(it) { open(it) } }
                        TextButton(onClick = { clipboard.setText(AnnotatedString(turn.reply)) }) { Text("Copy reply") }
                    }
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val options = if (chat.local || chat.live) emptyList() else if (chat.turns.isEmpty()) listOf("Puri for ₹5,000", "Darjeeling", "Jaipur")
                else listOf("Show costs", "Mountains instead", "Puri", "Jaipur")
            options.forEach { prompt ->
                SuggestionChip(onClick = { send(prompt) }, label = { Text(prompt) }, enabled = !typing)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(draft, { draft = it.take(500) }, Modifier.weight(1f),
                placeholder = { Text("Ask Yatri") }, maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (draft.isNotBlank() && !typing) send(draft) }))
            if (typing) {
                TextButton(onClick = { chat.job?.cancel() }) { Text("Stop") }
            } else {
                TextButton(onClick = { send(draft) }, enabled = draft.isNotBlank()) { Text(if (chat.live) "Send · credits" else "Send") }
            }
        }
    }
}

@Composable
internal fun GuideCard(guide: DestinationGuide) {
    var expanded by rememberSaveable(guide.name) { mutableStateOf(false) }
    val handler = androidx.compose.ui.platform.LocalUriHandler.current
    var unavailable by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton({ expanded = !expanded }) {
                Text(guide.name + if (expanded) " · Hide guide" else " · View offline guide")
            }
            if (expanded) {
                Text(guide.region, style = MaterialTheme.typography.titleMedium)
                Text(guide.stops.joinToString(" · "))
                Text(guide.advice)
                Text("Reviewed $guideReviewed · " + android.net.Uri.parse(guide.source).host,
                    style = MaterialTheme.typography.bodySmall)
                TextButton({
                    try {
                        handler.openUri(guide.source)
                    } catch (_: IllegalArgumentException) {
                        unavailable = true
                    }
                }) { Text("Open source online") }
                if (unavailable) Text(guide.source)
            }
        }
    }
}

@Composable
private fun LiveChatButton(history: DemoHistory, resume: () -> Unit) {
    OutlinedButton(onClick = {
        history.open(DemoChat(live = true))
        resume()
    }) { Text("New live chat · uses credits") }
}
