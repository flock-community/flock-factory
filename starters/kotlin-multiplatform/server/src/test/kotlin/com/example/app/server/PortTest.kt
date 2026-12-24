package com.example.app.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PortTest {
    @Test
    fun `no setting is port 8080`() {
        assertEquals(8080, port(null))
    }

    @Test
    fun `a setting that is no port is refused`() {
        for (setting in listOf("", "http", "-1", "65536", "80 ")) assertNull(port(setting), setting)
    }

    @Test
    fun `0 asks for any free port`() {
        assertEquals(0, port("0"))
    }
}
