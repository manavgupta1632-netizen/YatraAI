package com.yatra.ai.backend

import com.yatra.ai.shared.mockTurn
import com.yatra.ai.shared.samples
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.*
import kotlinx.io.readByteArray
import kotlinx.serialization.json.*

fun main() {
    val live = if (System.getenv("YATRA_LIVE") == "1") {
        val key = requireNotNull(System.getenv("ADAPTION_API_KEY")?.trim()?.takeIf { it.isNotEmpty() }) {
            "Set ADAPTION_API_KEY before enabling live mode"
        }
        Adaption(key, System.getenv("ADAPTION_MODEL") ?: "gemma-4-26b-a4b-it")
    } else null
    live.use {
        embeddedServer(CIO, host = "127.0.0.1", port = 8080) { chatModule(live = live) }.start(wait = true)
    }
}

data class Prompt(val message: String, val city: String?, val history: JsonArray)

fun interface ChatProvider {
    suspend fun generate(request: Prompt, emit: suspend (String) -> Unit): String?
}

object MockProvider : ChatProvider {
    override suspend fun generate(request: Prompt, emit: suspend (String) -> Unit): String? {
        val answer = mockTurn(request.message, samples.find { it.city == request.city })
        for (chunk in answer.reply.chunked(9)) {
            emit(chunk)
            delay(85)
        }
        return answer.plan?.city
    }
}

private fun response(key: String, value: String, city: String? = null, mock: Boolean = true) = buildJsonObject {
    put(key, value)
    put("mock", mock)
    if (city != null) put("city", city)
}.toString()

private fun JsonObject.string(key: String) =
    (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content

fun Application.chatModule(provider: ChatProvider = MockProvider, deadline: Long = 90_000, live: ChatProvider? = null) {
    routing {
        get("/health") { call.respondText(response("status", "ok", mock = live == null), ContentType.Application.Json) }
        post("/v1/chat") { call.chat(provider, live, deadline, false) }
        post("/v1/chat/stream") { call.chat(provider, live, deadline, true) }
    }
}

private suspend fun ApplicationCall.chat(mockProvider: ChatProvider, live: ChatProvider?, deadline: Long, stream: Boolean) {
    suspend fun error(status: HttpStatusCode, code: String) =
        respondText(response("error", code), ContentType.Application.Json, status)

    if (!request.contentType().match(ContentType.Application.Json)) {
        return error(HttpStatusCode.UnsupportedMediaType, "expected_json")
    }
    val input = try {
        withTimeout(5000) {
            val bytes = receiveChannel().readRemaining(131073).readByteArray()
            if (bytes.size > 131072) null else Json.parseToJsonElement(bytes.decodeToString()) as? JsonObject
        }
    } catch (_: TimeoutCancellationException) {
        return error(HttpStatusCode.RequestTimeout, "request_timeout")
    } catch (_: IllegalArgumentException) {
        null
    }
    val message = input?.string("message")?.trim()
    val city = input?.string("previousCity")
    if (input == null || message.isNullOrEmpty() || message.length > 500 ||
        (input.containsKey("previousCity") && samples.none { it.city == city })) {
        return error(HttpStatusCode.BadRequest, "invalid_request")
    }

    val history = when (val raw = input["history"]) {
        null -> JsonArray(emptyList())
        is JsonArray -> raw
        else -> return error(HttpStatusCode.BadRequest, "invalid_history")
    }
    if (history.size > 8 || history.size % 2 != 0) return error(HttpStatusCode.BadRequest, "invalid_history")
    history.forEachIndexed { index, item ->
        val role = if (index % 2 == 0) "user" else "assistant"
        if (item !is JsonObject || item.size != 2 || item.string("role") != role ||
            item.string("content")?.length !in 1..8000) return error(HttpStatusCode.BadRequest, "invalid_history")
    }
    val mock = input["mode"] == null || input.string("mode") == "mock"
    if (!mock && input.string("mode") != "live") return error(HttpStatusCode.BadRequest, "invalid_mode")
    val provider = if (mock) mockProvider else live ?: return error(HttpStatusCode.ServiceUnavailable, "live_disabled")
    val prompt = Prompt(message, city, history)
    if (stream) {
        respondTextWriter(ContentType.parse("application/x-ndjson")) {
            fun send(event: String) {
                write(event + "\n")
                flush()
            }
            try {
                val plan = withTimeout(deadline) {
                    provider.generate(prompt) { send(response("delta", it, mock = mock)) }
                }
                send(response("done", "ok", plan, mock))
            } catch (_: TimeoutCancellationException) {
                send(response("error", "provider_timeout"))
            } catch (e: CancellationException) {
                throw e
            } catch (failure: ProviderFailure) {
                send(response("error", failure.code, mock = mock))
            } catch (_: Exception) {
                send(response("error", "provider_failed"))
            }
        }
    } else {
        val text = StringBuilder()
        val plan = try {
            withTimeout(deadline) { provider.generate(prompt) { text.append(it) } }
        } catch (_: TimeoutCancellationException) {
            return error(HttpStatusCode.GatewayTimeout, "provider_timeout")
        } catch (e: CancellationException) {
            throw e
        } catch (failure: ProviderFailure) {
            return error(HttpStatusCode.BadGateway, failure.code)
        } catch (_: Exception) {
            return error(HttpStatusCode.BadGateway, "provider_failed")
        }
        respondText(response("reply", text.toString(), plan, mock), ContentType.Application.Json)
    }
}
