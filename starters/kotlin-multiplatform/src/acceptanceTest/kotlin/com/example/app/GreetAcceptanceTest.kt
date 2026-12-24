package com.example.app

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetAcceptanceTest {
    @Test
    fun `the server greets the name it is given`() {
        Server.start().use { server ->
            val answer = server.get("/greeting?name=Ada")

            assertEquals(200, answer.status)
            assertEquals("""{"text":"Hello, Ada!"}""", answer.body)
        }
    }

    @Test
    fun `a call without a name is refused`() {
        Server.start().use { server ->
            assertEquals(400, server.get("/greeting").status)
        }
    }
}
