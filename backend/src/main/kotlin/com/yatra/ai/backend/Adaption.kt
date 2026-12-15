package com.yatra.ai.backend

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.utils.io.readUTF8Line
import kotlinx.serialization.json.*

private const val instructions = """You are Yatri, a general assistant specialising in travel in India.
Respond in the user's language and script, including English, Hindi and conversational Hinglish.
For ordinary questions answer directly. For trips carry forward origin, time, interests, group size and budget.
Ask about essential missing constraints. Give realistic travel times, day-wise options, regional food,
transport, stays and itemised INR estimates. Specify per-person or group totals, assumptions and exclusions.
Distinguish estimates from verified facts. Never invent live prices, availability or sources."""

class ProviderFailure(val code: String) : Exception(code)

class Adaption(
    private val key: String,
    private val model: String,
    private val client: HttpClient = HttpClient(CIO) {
        followRedirects = false
        install(HttpTimeout) {
            connectTimeoutMillis = 8000
            socketTimeoutMillis = 45000
        }
    }
) : ChatProvider, AutoCloseable {
    override fun close() = client.close()

    override suspend fun generate(request: Prompt, emit: suspend (String) -> Unit): String? {
        val body = buildJsonObject {
            put("model", model)
            put("instructions", instructions)
            put("stream", true)
            put("store", false)
            put("agentic_memory", false)
            put("self_improvement", false)
            put("tools", JsonArray(emptyList()))
            put("max_output_tokens", 1200)
            putJsonArray("input") {
                request.history.forEach { add(it) }
                addJsonObject {
                    put("role", "user")
                    put("content", request.message)
                }
            }
        }
        client.preparePost("https://api.prod.adaptionlabs.ai/api/v1/responses") {
            bearerAuth(key)
            contentType(ContentType.Application.Json)
            accept(ContentType.Text.EventStream)
            setBody(body.toString())
        }.execute { response ->
            if (!response.status.isSuccess()) throw ProviderFailure(when (response.status.value) {
                401, 403 -> "access_denied"
                402 -> "credits_required"
                429 -> "rate_limited"
                400, 404, 422 -> "check_model"
                else -> "provider_failed"
            })
            val channel = response.bodyAsChannel()
            var received = false
            val data = StringBuilder()
            while (true) {
                val line = channel.readUTF8Line(262144) ?: throw ProviderFailure("incomplete")
                if (line.startsWith("data:")) {
                    data.appendLine(line.removePrefix("data:").trimStart())
                    require(data.length <= 262144)
                }
                if (line.isNotEmpty() || data.isEmpty()) continue
                val payload = data.toString().trim()
                data.clear()
                if (payload == "[DONE]") break
                val event = Json.parseToJsonElement(payload).jsonObject
                when (event["type"]?.jsonPrimitive?.content) {
                    "response.output_text.delta" -> {
                        val delta = event.getValue("delta").jsonPrimitive.content
                        if (delta.isNotBlank()) received = true
                        emit(delta)
                    }
                    "response.completed" -> break
                    "response.incomplete", "response.failed", "error" -> throw ProviderFailure("incomplete")
                }
            }
            if (!received) throw ProviderFailure("empty_response")
        }
        return null
    }
}
