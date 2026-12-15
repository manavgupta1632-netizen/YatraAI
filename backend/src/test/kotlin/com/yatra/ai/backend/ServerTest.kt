package com.yatra.ai.backend

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class ServerTest {
    @Test fun chatAndStreamAgree() = testApplication {
        application { chatModule() }
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
        val body = """{"message":"Show costs","previousCity":"Puri"}"""
        suspend fun postChat(path: String) = client.post(path) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        val full = Json.parseToJsonElement(postChat("/v1/chat").bodyAsText()).jsonObject
        val events = postChat("/v1/chat/stream").bodyAsText().trim().lines().map {
            Json.parseToJsonElement(it).jsonObject
        }
        assertTrue(events.size > 2)
        assertEquals("Puri", events.last()["city"]?.jsonPrimitive?.content)
        assertEquals("ok", events.last()["done"]?.jsonPrimitive?.content)
        assertEquals(full["reply"]?.jsonPrimitive?.content,
            events.dropLast(1).joinToString("") { it.getValue("delta").jsonPrimitive.content })
    }

    @Test fun validation() = testApplication {
        application { chatModule() }
        for (bad in listOf("{", "{}", """{"message":" "}""", """{"message":22}""",
            """{"message":"hello","previousCity":"invalid"}""", """{"message":"${"a".repeat(501)}"}""")) {
            val response = client.post("/v1/chat") {
                contentType(ContentType.Application.Json)
                setBody(bad)
            }
            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertTrue(response.bodyAsText().contains("invalid_request"))
        }
        assertEquals(HttpStatusCode.UnsupportedMediaType, client.post("/v1/chat").status)
    }

    @Test fun timeoutEndsStreamWithError() = testApplication {
        application { chatModule(ChatProvider { _, _ -> delay(5000); null }, deadline = 50) }
        val response = client.post("/v1/chat/stream") {
            contentType(ContentType.Application.Json)
            setBody("""{"message":"Hello"}""")
        }
        assertTrue(response.bodyAsText().contains("provider_timeout"))
    }
}
