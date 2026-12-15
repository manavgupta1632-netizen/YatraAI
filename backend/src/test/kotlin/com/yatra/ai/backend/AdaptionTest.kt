package com.yatra.ai.backend

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.*
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class AdaptionTest {
    private val livePayload = """{"mode":"live","message":"और सस्ता?","history":[{"role":"user","content":"Puri"},{"role":"assistant","content":"₹4200"}]}"""

    @Test fun stackStreamsHindiAndReplaysHistory() = testApplication {
        val engine = MockEngine { request ->
            assertEquals("https://api.prod.adaptionlabs.ai/api/v1/responses", request.url.toString())
            assertEquals("Bearer test-key", request.headers[HttpHeaders.Authorization])
            val json = Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
            assertEquals("stack/yatra", json["model"]?.jsonPrimitive?.content)
            assertEquals(false, json["store"]?.jsonPrimitive?.boolean)
            assertEquals(3, json["input"]?.jsonArray?.size)
            assertTrue(json["instructions"].toString().contains("Hinglish"))
            respond("""
                event: response.output_text.delta
                data: {"type":"response.output_text.delta","delta":"रेल "}

                data: {"type":"response.output_text.delta","delta":"से जाएँ"}

                data: {"type":"response.completed"}
            """.trimIndent() + "\n\n", headers = headersOf("Content-Type", "text/event-stream"))
        }
        Adaption("test-key", "stack/yatra", HttpClient(engine)).use { provider ->
            application { chatModule(live = provider) }
            val reply = client.post("/v1/chat/stream") {
                contentType(ContentType.Application.Json)
                setBody(livePayload)
            }.bodyAsText()
            assertTrue(reply.contains("रेल "))
            assertTrue(reply.contains("से जाएँ"))
            assertTrue(reply.contains("\"mock\":false"))
            assertTrue(reply.contains("\"done\""))
        }
    }

    @Test fun liveNeedsExplicitServerConfiguration() = testApplication {
        application { chatModule() }
        val result = client.post("/v1/chat") {
            contentType(ContentType.Application.Json)
            setBody(livePayload)
        }
        assertEquals(HttpStatusCode.ServiceUnavailable, result.status)
    }

    @Test fun upstreamErrorsStayPrivate() = testApplication {
        val engine = MockEngine { respond("sensitive upstream detail", HttpStatusCode.Unauthorized) }
        Adaption("test-key", "example", HttpClient(engine)).use { provider ->
            application { chatModule(live = provider) }
            val result = client.post("/v1/chat/stream") {
                contentType(ContentType.Application.Json)
                setBody(livePayload)
            }.bodyAsText()
            assertTrue(result.contains("access_denied"))
            assertFalse(result.contains("sensitive"))
        }
    }
}
