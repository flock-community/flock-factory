package com.example.app.server.http

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class RoutesTest {
    @Test
    fun `greets the name it is given`() =
        testApplication {
            application { routes() }

            val response = client.get("/greeting?name=Ada")

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("""{"text":"Hello, Ada!"}""", response.bodyAsText())
        }

    @Test
    fun `a call without a name is refused`() =
        testApplication {
            application { routes() }

            for (path in listOf("/greeting", "/greeting?name=", "/greeting?name=%20")) {
                assertEquals(HttpStatusCode.BadRequest, client.get(path).status, path)
            }
        }
}
