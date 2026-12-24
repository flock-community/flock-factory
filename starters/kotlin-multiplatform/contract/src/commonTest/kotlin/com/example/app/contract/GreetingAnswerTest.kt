package com.example.app.contract

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingAnswerTest {
    @Test
    fun `an answer reads back as it was written`() {
        val answer = GreetingAnswer("Hello, Ada!")

        assertEquals("""{"text":"Hello, Ada!"}""", Json.encodeToString(answer))
        assertEquals(answer, Json.decodeFromString(Json.encodeToString(answer)))
    }
}
