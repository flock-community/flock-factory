package com.example.app

import java.lang.management.ManagementFactory
import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class GreetAcceptanceTest {
    @Test
    fun `greets the name it is given`() {
        val outcome = greet("Ada")

        assertEquals("Hello, Ada!", outcome.out)
        assertEquals(0, outcome.exit)
    }

    @Test
    fun `a wrong call prints the usage and exits with 2`() {
        for (outcome in listOf(greet(), greet(" "), greet("Ada", "Grace"))) {
            // Not equal: a JVM with JAVA_TOOL_OPTIONS set says so on stderr first.
            assertContains(outcome.err, "Usage: greet <name>")
            assertEquals("", outcome.out)
            assertEquals(2, outcome.exit)
        }
    }

    private class Outcome(val exit: Int, val out: String, val err: String)

    private fun greet(vararg args: String): Outcome {
        val java = Path(System.getProperty("java.home"), "bin", "java").toString()
        // The coverage agent of this process goes along, so that a line only the app itself runs counts as tested.
        val coverage = ManagementFactory.getRuntimeMXBean().inputArguments.filter { it.startsWith("-javaagent:") }
        val app = listOf("-cp", System.getProperty("app.classpath"), System.getProperty("app.mainClass"))
        val process = ProcessBuilder(listOf(java) + coverage + app + args).start()
        val out = process.inputStream.bufferedReader().readText().trim()
        val err = process.errorStream.bufferedReader().readText().trim()
        return Outcome(process.waitFor(), out, err)
    }
}
