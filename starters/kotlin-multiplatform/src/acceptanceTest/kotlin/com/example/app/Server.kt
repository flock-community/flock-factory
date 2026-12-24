package com.example.app

import java.lang.management.ManagementFactory
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.io.path.Path

/**
 * The server as a caller meets it: its own process on a port of its own, spoken to over HTTP.
 * Close it when the test ends, or the process outlives the test.
 */
class Server private constructor(private val process: Process, private val port: Int) : AutoCloseable {
    private val client = HttpClient.newHttpClient()

    class Answer(val status: Int, val body: String)

    fun get(path: String): Answer {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port$path")).GET().build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return Answer(response.statusCode(), response.body())
    }

    override fun close() {
        process.destroy()
        process.waitFor()
    }

    companion object {
        private const val LISTENING = "Listening on port "

        fun start(): Server {
            val java = Path(System.getProperty("java.home"), "bin", "java").toString()
            // The coverage agent of this process goes along, so that a line only the server itself runs counts as tested.
            val coverage = ManagementFactory.getRuntimeMXBean().inputArguments.filter { it.startsWith("-javaagent:") }
            val app = listOf("-cp", System.getProperty("server.classpath"), System.getProperty("server.mainClass"))
            val builder = ProcessBuilder(listOf(java) + coverage + app).redirectError(ProcessBuilder.Redirect.INHERIT)
            builder.environment()["PORT"] = "0"
            val process = builder.start()
            val line = process.inputStream.bufferedReader().lineSequence().firstOrNull { it.startsWith(LISTENING) }
            if (line == null) {
                process.destroy()
                error("the server stopped before it listened; its log is above")
            }
            return Server(process, line.removePrefix(LISTENING).trim().toInt())
        }
    }
}
