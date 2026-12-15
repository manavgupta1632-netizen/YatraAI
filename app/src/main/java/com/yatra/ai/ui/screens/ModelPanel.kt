package com.yatra.ai.ui.screens

import android.app.ActivityManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yatra.ai.local.*
import kotlinx.coroutines.*

@Composable
internal fun ModelPanel(start: (() -> Unit)? = null) {
    val context = LocalContext.current.applicationContext
    val store = remember { ModelStore(context) }
    val scope = rememberCoroutineScope()
    var model by remember { mutableStateOf(store.selected ?: Lite.Q4_K_M) }
    var status by remember { mutableStateOf("") }
    var task by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableIntStateOf(-1) }
    var confirm by remember { mutableStateOf(false) }
    val compatible = remember {
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        memory.totalMem >= 1800000000L && NativeBridge.available
    }
    fun install(uri: Uri?) {
        if (task != null) return
        task = scope.launch {
            try {
                status = "Keep this page open"
                store.install(model, uri) { progress = it }
                status = "Verified and selected"
            } catch (cancel: CancellationException) {
                status = "Paused"
                throw cancel
            } catch (e: IllegalArgumentException) {
                status = e.message ?: "Check the model file."
            } catch (_: Exception) {
                status = "Transfer interrupted. Check storage, resume or import the matching file."
            } finally {
                progress = -1
                task = null
            }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) install(uri)
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Pack YatraLM Lite", style = MaterialTheme.typography.titleMedium)
            Text("Pretrained Qwen 3.5 · Unsloth GGUF · Apache 2.0. Chat offline without credits.")
            if (!compatible) {
                Text("Requires a compatible native build and at least 2 GB RAM. Samples still work.")
            } else {
                Row {
                    Lite.entries.forEach { choice ->
                        FilterChip(model == choice, {
                            model = choice
                            status = ""
                        }, { Text(choice.name) }, enabled = task == null)
                    }
                }
                Text("${model.filename} · ${model.size / 1000000} MB")
                if (task != null) {
                    if (progress >= 0) Text(if (progress == 100) "Checking SHA-256…" else "$progress%")
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    TextButton({ task?.cancel() }) { Text("Stop") }
                } else {
                    if (store.ready(model)) {
                        Button({
                            store.select(model)
                            status = "Selected ${model.name}"
                            start?.invoke()
                        }) { Text(if (start == null) "Use this model" else "New offline chat") }
                    }
                    Row {
                        TextButton({ install(null) }) {
                            Text(when {
                                store.partial(model).exists() -> "Resume"
                                store.updateAvailable(model) -> "Update"
                                store.ready(model) -> "Reinstall"
                                else -> "Download"
                            })
                        }
                        TextButton({ picker.launch(arrayOf("*/*")) }) { Text("Import") }
                        if (store.file(model).exists() || store.partial(model).exists()) {
                            TextButton({ confirm = true }) { Text("Delete") }
                        }
                    }
                }
                if (status.isNotEmpty()) Text(status)
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Remove ${model.name}?") },
        text = { Text("Your conversations and trips will stay on this device.") },
        confirmButton = { TextButton({
            confirm = false
            scope.launch {
                status = try { store.remove(model); "Removed" } catch (_: Exception) { "Could not remove model" }
            }
        }) { Text("Delete") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Keep") } })
}
