package com.example.app.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {
    @Test
    fun `greets by name`() {
        assertEquals("Hello, Ada!", greeting("Ada"))
    }
}
