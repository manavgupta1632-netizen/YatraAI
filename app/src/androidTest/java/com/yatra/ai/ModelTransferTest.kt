package com.yatra.ai

import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import com.yatra.ai.local.*
import java.io.*
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.runBlocking
import org.junit.*

class ModelTransferTest {
    @Test fun interruptedTransferAndVerifiedReplacement() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val m = Lite.Q4_K_M
        val source = ModelStore(app).file(m)
        Assume.assumeTrue(source.length() == m.size && app.cacheDir.usableSpace > m.size * 2 + 150000000)
        val scratch = java.nio.file.Files.createTempDirectory(app.cacheDir.toPath(), "transfer").toFile()
        val ctx = object : ContextWrapper(app) {
            override fun getNoBackupFilesDir() = scratch
            override fun getSharedPreferences(name: String, mode: Int) =
                app.getSharedPreferences(scratch.name, mode)
        }
        var interrupt = true
        val store = ModelStore(ctx) { url ->
            object : HttpsURLConnection(url) {
                fun offset() = getRequestProperty("Range")?.removePrefix("bytes=")?.removeSuffix("-")?.toLong() ?: 0L
                override fun getResponseCode() = if (offset() == 0L) 200 else 206
                override fun getHeaderField(name: String) = "bytes ${offset()}-${m.size-1}/${m.size}"
                override fun getInputStream(): InputStream {
                    if (interrupt) return source.inputStream().use { ByteArrayInputStream(it.readBytesPrefix()) }
                    check(offset() == 1048576L)
                    return source.inputStream().apply { channel.position(offset()) }
                }
                override fun connect() = Unit
                override fun disconnect() = Unit
                override fun usingProxy() = false
                override fun getCipherSuite() = "fixture"
                override fun getLocalCertificates() = null
                override fun getServerCertificates() = null
            }
        }
        try {
            val interrupted = runCatching { store.install(m, null) {} }
            check(interrupted.exceptionOrNull() is IOException && store.selected == null)
            check(store.partial(m).length() == 1048576L)
            interrupt = false
            var progress = 0
            store.install(m, null) { check(it >= progress); progress = it }
            check(progress == 100 && store.ready(m) && store.selected == m)
            ctx.getSharedPreferences("local_models", 0).edit().putString(m.name, "old").apply()
            check(store.updateAvailable(m))
            RandomAccessFile(store.partial(m), "rw").use { it.setLength(m.size) }
            val damaged = runCatching { store.install(m, null) {} }
            check(damaged.exceptionOrNull() is IllegalArgumentException)
            check(!store.partial(m).exists() && store.verify(store.file(m), m))
            // Exercise the Android HTTP stack without spending mobile data.
            java.net.ServerSocket(0, 2, java.net.InetAddress.getByName("127.0.0.1")).use { server ->
                server.soTimeout = 20000
                val endpoint = URL("http://127.0.0.1:${server.localPort}/model")
                val client = ModelStore(ctx) { endpoint.openConnection() as java.net.HttpURLConnection }
                val responses = async(Dispatchers.IO) {
                    repeat(2) { attempt ->
                        server.accept().use { socket ->
                            socket.soTimeout = 10000
                            val reader = socket.getInputStream().bufferedReader()
                            val lines = generateSequence { reader.readLine() }.takeWhile { it.isNotEmpty() }.toList()
                            val range = lines.singleOrNull { it.startsWith("Range:", true) }
                            val out = socket.getOutputStream()
                            if (attempt == 0) {
                                check(range == null)
                                out.write("HTTP/1.1 200 OK\r\nContent-Length: ${m.size}\r\nConnection: close\r\n\r\n".toByteArray())
                                source.inputStream().use { out.write(it.readBytesPrefix()) }
                            } else {
                                check(range.equals("Range: bytes=1048576-", true))
                                out.write(("HTTP/1.1 206 Partial Content\r\nContent-Length: ${m.size-1048576}\r\n" +
                                    "Content-Range: bytes 1048576-${m.size-1}/${m.size}\r\nConnection: close\r\n\r\n").toByteArray())
                                source.inputStream().use { it.channel.position(1048576L); it.copyTo(out, 131072) }
                            }
                            out.flush()
                        }
                    }
                }
                check(runCatching { client.install(m, null) {} }.exceptionOrNull() is IOException)
                check(client.partial(m).length() == 1048576L && client.updateAvailable(m))
                client.install(m, null) {}
                responses.await()
                check(client.ready(m) && client.selected == m && client.verify(client.file(m), m))
            }
            store.remove(m)
            check(!store.ready(m) && store.selected == null)
        } finally {
            scratch.deleteRecursively()
            app.deleteSharedPreferences(scratch.name)
        }
    }

    private fun InputStream.readBytesPrefix() = ByteArray(1048576).also { DataInputStream(this).readFully(it) }
}
