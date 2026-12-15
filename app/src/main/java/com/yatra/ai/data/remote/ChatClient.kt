package com.yatra.ai.data.remote

import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.utils.io.*
import com.yatra.ai.shared.Turn
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.*

data class Request(val question: String, val city: String?, val live: Boolean, val turns: List<Turn>,
    val rankStops: Boolean = false)

class ChatFailure(code: String) : Exception(when (code) {
    "live_disabled" -> "Live chat is off. Start the live backend or open a mock chat."
    "access_denied" -> "Check the backend API key and model permissions."
    "credits_required" -> "Check the Adaption account balance."
    "rate_limited" -> "Adaption is busy. Wait before retrying."
    "check_model" -> "Check the model or stack configured on the backend."
    "provider_timeout" -> "The provider timed out."
    else -> "The provider could not finish this response."
})

fun interface ChatStream {
    suspend fun stream(input: Request, append: (String) -> Unit): String?
}

@Singleton
class ChatClient @Inject constructor() : ChatStream {
    private val client = HttpClient(OkHttp) {
        expectSuccess = false
        followRedirects = false
        install(HttpTimeout) {
            connectTimeoutMillis = 3000
            socketTimeoutMillis = 100000
            requestTimeoutMillis = 105000
        }
    }

    override suspend fun stream(input: Request, append: (String) -> Unit): String? {
        val request = buildJsonObject {
            put("message", input.question)
            put("mode", if (input.live) "live" else "mock")
            input.city?.let { put("previousCity", it) }
            if (input.live) putJsonArray("history") {
                for (turn in input.turns.takeLast(4)) {
                    addJsonObject {
                        put("role", "user")
                        put("content", turn.question)
                    }
                    addJsonObject {
                        put("role", "assistant")
                        put("content", turn.reply.take(8000))
                    }
                }
            }
        }
        return client.preparePost("http://127.0.0.1:8080/v1/chat/stream") {
            contentType(ContentType.Application.Json)
            setBody(request.toString())
        }.execute { response ->
            val channel = response.bodyAsChannel()
            var city: String? = null
            while (true) {
                val line = channel.readUTF8Line(262144) ?: error("Incomplete stream")
                val event = Json.parseToJsonElement(line).jsonObject
                event["error"]?.let { throw ChatFailure(it.jsonPrimitive.content) }
                check(response.status.isSuccess() && event["mock"]?.jsonPrimitive?.boolean == !input.live)
                if (event["done"]?.jsonPrimitive?.content == "ok") {
                    city = event["city"]?.jsonPrimitive?.content
                    break
                }
                append(event.getValue("delta").jsonPrimitive.content)
            }
            // The end event identifies the matching offline itinerary.
            city
        }
    }
}
