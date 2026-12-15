package com.yatra.ai.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class Lite(val size: Long, val sha: String) {
    Q4_K_M(532517120, "bd258782e35f7f458f8aced1adc053e6e92e89bc735ba3be89d38a06121dc517"),
    Q5_K_M(590057728, "c3ef5827b322c4be08a3a26ce424460d8b37daf593356c2cc1f4e40a7ab0581b");
    val filename get() = "Qwen3.5-0.8B-$name.gguf"
    val url get() = "https://huggingface.co/unsloth/Qwen3.5-0.8B-GGUF/resolve/6ab461498e2023f6e3c1baea90a8f0fe38ab64d0/$filename"
}

internal fun transferOffset(status: Int, range: String?, offset: Long, size: Long): Long {
    if (status == 200) return 0
    if (status != 206 || range != "bytes $offset-${size-1}/$size")
        throw IOException("Unexpected download range")
    return offset
}

internal fun checkSpace(available: Long, remaining: Long) {
    require(available >= remaining + 100_000_000) { "Free more storage and try again." }
}

class ModelStore(private val context: Context,
    private val connect: (URL) -> java.net.HttpURLConnection = { it.openConnection() as HttpsURLConnection }) {
    private val dir = context.noBackupFilesDir
    private val prefs = context.getSharedPreferences("local_models", Context.MODE_PRIVATE)
    companion object { val lock = Mutex() }
    val selected get() = Lite.entries.find { it.name == prefs.getString("selected", null) }
    fun file(m: Lite) = File(dir, m.filename)
    fun partial(m: Lite) = File(dir, m.sha + ".part")
    fun updateAvailable(m: Lite) = file(m).exists() &&
        (file(m).length() != m.size || prefs.getString(m.name, m.sha) != m.sha)
    fun ready(m: Lite) = file(m).length() == m.size && !updateAvailable(m)
    fun select(m: Lite?) { prefs.edit().putString("selected", m?.name).apply() }
    suspend fun remove(m: Lite) = lock.withLock {
        for (f in listOf(file(m), partial(m))) check(!f.exists() || f.delete())
        prefs.edit().remove(m.name).apply()
        if (selected == m) select(null)
    }
    suspend fun verify(f: File, m: Lite): Boolean {
        if (f.length() != m.size) return false
        val hash = MessageDigest.getInstance("SHA-256")
        f.inputStream().buffered().use { input ->
            val bytes = ByteArray(131072)
            while (true) {
                currentCoroutineContext().ensureActive()
                val n = input.read(bytes)
                if (n < 0) break
                hash.update(bytes, 0, n)
            }
        }
        return hash.digest().joinToString("") { "%02x".format(it) } == m.sha
    }
    suspend fun install(m: Lite, uri: Uri?, progress: (Int) -> Unit) = withContext(Dispatchers.IO) {
        lock.withLock {
            val tmp = if (uri == null) partial(m) else File(dir, "import.tmp")
            var offset = if (uri == null) tmp.length() else 0L
            if (offset > m.size) { check(tmp.delete()); offset = 0 }
            checkSpace(dir.usableSpace, m.size - offset)
            var connection: java.net.HttpURLConnection? = null
            try {
                if (offset < m.size) {
                    val stream = if (uri != null) {
                        require(uri.scheme == "content")
                        context.contentResolver.openInputStream(uri) ?: throw IOException()
                    } else {
                        val c = connect(URL(m.url))
                        connection = c
                        c.connectTimeout = 20000
                        c.readTimeout = 30000
                        c.setRequestProperty("Accept-Encoding", "identity")
                        if (offset > 0) c.setRequestProperty("Range", "bytes=$offset-")
                        val previous = offset
                        offset = transferOffset(c.responseCode, c.getHeaderField("Content-Range"), previous, m.size)
                        if (previous > 0 && offset == 0L) checkSpace(dir.usableSpace + previous, m.size)
                        c.inputStream
                    }
                    stream.use { input ->
                        java.io.FileOutputStream(tmp, offset > 0).use { out ->
                            val buffer = ByteArray(131072)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val n = input.read(buffer)
                                if (n < 0) break
                                offset += n
                                require(offset <= m.size) { "Wrong model size." }
                                out.write(buffer, 0, n)
                                progress((offset * 100 / m.size).toInt())
                            }
                            out.fd.sync()
                        }
                    }
                }
                if (offset < m.size) {
                    require(uri == null) { "Incomplete import. Select the full GGUF file." }
                    throw IOException()
                }
                currentCoroutineContext().ensureActive()
                if (!verify(tmp, m)) {
                    tmp.delete()
                    throw IllegalArgumentException("Checksum mismatch. Choose the exact listed GGUF.")
                }
                currentCoroutineContext().ensureActive()
                android.system.Os.rename(tmp.path, file(m).path)
                prefs.edit().putString(m.name, m.sha).apply()
                select(m)
            } finally {
                connection?.disconnect()
                if (uri != null) tmp.delete()
            }
        }
    }
}

