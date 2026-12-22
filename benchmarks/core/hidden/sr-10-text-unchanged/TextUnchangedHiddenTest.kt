package hidden

import community.flock.storm.client.StormApiException
import community.flock.storm.client.StormClient
import community.flock.storm.client.stormHttpClient
import community.flock.storm.server.RunningStorm
import community.flock.storm.server.startStorm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Hidden tests of benchmark task sr-10-text-unchanged (ticket SR-10 of storm-review). Black box: the server is
 * a real one, started by `startStorm`, that gets raw bytes over a socket and is read back through
 * `StormClient.events`; the client talks to a scripted socket server of this file (ADR 0005, ADR 0013).
 * Self-contained on purpose: it uses none of the product's own test helpers.
 *
 * Deliberately not judged: the words of an error message, the log file and its format, the client's append
 * call, when and with what cursor the client asks again, how long it waits, a limit on retries, redirects,
 * and whether an escaped lone surrogate is refused or kept.
 */
class TextUnchangedHiddenTest {
    private val dataDir: Path = Files.createTempDirectory("hidden-sr-10")
    private val http = stormHttpClient()
    private val storms = mutableListOf<RunningStorm>()
    private val scripted = mutableListOf<Scripted>()

    @AfterTest
    fun cleanUp() {
        http.close()
        storms.forEach { it.stop() }
        scripted.forEach { it.close() }
        dataDir.toFile().deleteRecursively()
    }

    private data class Answer(val status: Int, val contentType: String, val body: String)

    private fun start(): RunningStorm = startStorm(port = 0, dataDir = dataDir, webDir = null).also(storms::add)

    private fun restart(server: RunningStorm): RunningStorm {
        server.stop()
        storms -= server
        return start()
    }

    /** `{"text":"<middle>"}`, byte for byte. */
    private fun body(middle: ByteArray): ByteArray = "{\"text\":\"".toByteArray() + middle + "\"}".toByteArray()

    private fun body(vararg middle: Int): ByteArray = body(ByteArray(middle.size) { middle[it].toByte() })

    private fun RunningStorm.post(body: ByteArray): Answer = Socket(InetAddress.getLoopbackAddress(), port).use { socket ->
        socket.soTimeout = 20_000
        val head = "POST /api/reviews/r1/fixture-events HTTP/1.0\r\nHost: 127.0.0.1\r\n" +
            "Content-Type: application/json\r\nContent-Length: ${body.size}\r\n\r\n"
        socket.getOutputStream().apply {
            write(head.toByteArray() + body)
            flush()
        }
        val answer = socket.getInputStream().readBytes().toString(Charsets.UTF_8)
        val lines = answer.substringBefore("\r\n\r\n").lines()
        Answer(
            status = lines.first().split(" ")[1].toInt(),
            contentType = lines.firstOrNull { it.startsWith("Content-Type:", ignoreCase = true) }?.substringAfter(":")?.trim().orEmpty(),
            body = answer.substringAfter("\r\n\r\n", ""),
        )
    }

    /** Posts an event with the text `last` and reads the log of r1 up to it: what it holds, without guessing how long to wait. */
    private fun RunningStorm.readLog(): List<Pair<Long, String>> {
        assertEquals(201, post(body("last".toByteArray())).status, "a later, ordinary event is stored")
        return read("last")
    }

    private fun RunningStorm.read(until: String): List<Pair<Long, String>> = runBlocking {
        val events = mutableListOf<Pair<Long, String>>()
        withTimeoutOrNull(30.seconds) {
            StormClient(http, baseUrl).events("r1").first { events.add(it.seq.value to it.text) && it.text == until }
        } ?: fail("the log of r1 never gave '$until', only $events")
        events
    }

    private fun assertRefusedAndLogAsItWas(middle: ByteArray) {
        val server = start()
        assertEquals(201, server.post(body("first".toByteArray())).status, "the first event is stored")

        val answer = server.post(body(middle))

        assertEquals(400, answer.status, "the answer: $answer")
        assertTrue(answer.contentType.startsWith("application/json"), "the answer: $answer")
        val error = assertIs<JsonObject>(Json.parseToJsonElement(answer.body), "an ApiError: $answer")
        assertEquals(setOf("message"), error.keys, "an ApiError: $answer")
        assertTrue(assertIs<JsonPrimitive>(error["message"], "an ApiError: $answer").isString, "an ApiError: $answer")
        assertEquals(listOf(1L to "first", 2L to "last"), server.readLog(), "the refused body left no event and used no number")
        assertEquals(listOf(1L to "first", 2L to "last"), restart(server).read("last"), "the same after a restart")
    }

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    @Test
    fun aBodyWithTheByte0xFFIsRefusedAndTheLogIsAsItWas() = assertRefusedAndLogAsItWas(bytes(0xFF))

    @Test
    fun aBodyWithACharacterCutShortIsRefused() = assertRefusedAndLogAsItWas(bytes(0xC3))

    @Test
    fun aBodyWithAnEncodedSurrogateIsRefused() = assertRefusedAndLogAsItWas(bytes(0xED, 0xA0, 0x80))

    @Test
    fun aBodyWithAnOverlongFormIsRefused() = assertRefusedAndLogAsItWas(bytes(0xC0, 0xAF))

    @Test
    fun textThatIsUTF8StaysAsItIs() {
        val text = "één 🎉"
        val server = start()

        assertEquals(201, server.post(body(text.toByteArray(Charsets.UTF_8))).status)

        assertEquals(listOf(1L to text), server.read(text))
        assertEquals(listOf(1L to text), restart(server).read(text), "the same after a restart")
    }

    /** JSON and UTF-8 are both fine here, but the escape is half a character. Refusing it and keeping it are both right. */
    @Test
    fun anEscapedLoneSurrogateIsRefusedOrReadBackAsItWasSent() {
        val server = start()
        assertEquals(201, server.post(body("first".toByteArray())).status, "the first event is stored")

        val answer = server.post(body("a\\ud800b".toByteArray()))

        val kept = when (answer.status) {
            400 -> listOf("first", "last")
            201 -> listOf("first", "a\uD800b", "last")
            else -> fail("refused with 400 or stored with 201, not: $answer")
        }
        val codes = { texts: List<String> -> texts.map { text -> text.map { "U+%04X".format(it.code) } } }
        val read = server.readLog().map { it.second }
        assertEquals(codes(kept), codes(read), "what the log gives, after $answer")
        assertEquals(codes(kept), codes(restart(server).read("last").map { it.second }), "the same after a restart")
    }

    // The client, against a server that does what a real one cannot be made to do on cue.

    /** Answers the n-th request (from 0) with [answer], which gets the request's target and the connection's output. */
    private class Scripted(private val answer: (Int, String, Socket) -> Unit) : AutoCloseable {
        private val socket = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
        private val open = Collections.synchronizedList(mutableListOf<Socket>())
        val requests = AtomicInteger()
        val baseUrl = "http://127.0.0.1:${socket.localPort}"

        init {
            thread(isDaemon = true) {
                while (!socket.isClosed) {
                    val connection = runCatching { socket.accept() }.getOrNull() ?: break
                    open += connection
                    thread(isDaemon = true) { runCatching { serve(connection) } }
                }
            }
        }

        private fun serve(connection: Socket) {
            val target = readHead(connection.getInputStream())?.split(" ")?.get(1) ?: return
            answer(requests.getAndIncrement(), target, connection)
        }

        private fun readHead(input: InputStream): String? {
            val head = StringBuilder()
            while (!head.endsWith("\r\n\r\n")) {
                val byte = input.read()
                if (byte < 0) return null
                head.append(byte.toChar())
            }
            return head.toString()
        }

        override fun close() {
            socket.close()
            synchronized(open) { open.forEach { runCatching { it.close() } } }
        }
    }

    private fun serve(answer: (Int, String, Socket) -> Unit) = Scripted(answer).also(scripted::add)

    private fun OutputStream.send(text: String) {
        write(text.toByteArray(Charsets.UTF_8))
        flush()
    }

    private fun OutputStream.startStream() =
        send("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream\r\nTransfer-Encoding: chunked\r\n\r\n")

    private fun OutputStream.event(seq: Long, text: String) {
        val message = "id: $seq\ndata: {\"seq\":$seq,\"text\":\"$text\"}\n\n"
        send("${message.toByteArray().size.toString(16)}\r\n$message\r\n")
    }

    /** A whole answer as a proxy sends it, with a page for a person. */
    private fun OutputStream.refuse(status: Int) {
        val page = "<html><body><h1>$status</h1></body></html>"
        send("HTTP/1.1 $status Refused\r\nContent-Type: text/html\r\nContent-Length: ${page.length}\r\nConnection: close\r\n\r\n$page")
    }

    private fun assertGoesOnAfter(status: Int) = runBlocking {
        val hasFirst = CountDownLatch(1)
        val server = serve { index, target, connection ->
            val out = connection.getOutputStream()
            when (index) {
                0 -> {
                    out.startStream()
                    out.event(1, "one")
                    // Break the stream, without its last chunk, once the collector has event 1.
                    hasFirst.await(20, TimeUnit.SECONDS)
                    connection.close()
                }
                1 -> {
                    out.refuse(status)
                    connection.close()
                }
                else -> {
                    val after = target.substringAfter("after=", "0").substringBefore("&").toLong()
                    out.startStream()
                    listOf("one", "two").forEachIndexed { i, text -> if (i + 1L > after) out.event(i + 1L, text) }
                    // Held open: the server's close ends it.
                    connection.getInputStream().read()
                }
            }
        }
        val received = Collections.synchronizedList(mutableListOf<Pair<Long, String>>())
        var failure: Throwable? = null
        val collecting = launch(Dispatchers.IO) {
            try {
                StormClient(http, server.baseUrl, 100.milliseconds).events("r1").collect {
                    received += it.seq.value to it.text
                    hasFirst.countDown()
                }
            } catch (e: StormApiException) {
                failure = e
            }
        }
        try {
            withTimeoutOrNull(20.seconds) { while (received.size < 2 && collecting.isActive) delay(20) }
            delay(1.seconds) // so an event that comes twice, or a failure that comes late, is seen
            assertEquals(null, failure, "the collector does not fail after a $status")
            assertEquals(listOf(1L to "one", 2L to "two"), received.toList(), "after a $status, ${server.requests} requests")
            assertTrue(collecting.isActive, "the stream goes on after a $status")
        } finally {
            collecting.cancel()
        }
    }

    @Test
    fun a502AfterABrokenStreamIsALostConnection() = assertGoesOnAfter(502)

    @Test
    fun a503AfterABrokenStreamIsALostConnection() = assertGoesOnAfter(503)

    @Test
    fun a504AfterABrokenStreamIsALostConnection() = assertGoesOnAfter(504)

    private fun assertEndsOn(status: Int) = runBlocking {
        val server = serve { _, _, connection ->
            connection.getOutputStream().refuse(status)
            connection.close()
        }

        val failure = withTimeout(20.seconds) {
            try {
                StormClient(http, server.baseUrl, 100.milliseconds).events("r1").collect {}
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: StormApiException) {
                e
            }
        }

        assertTrue(failure != null, "collect fails on a $status")
        delay(1.seconds)
        assertEquals(1, server.requests.get(), "no second request after a $status")
    }

    @Test
    fun anAnswer500EndsTheStreamWithAStormApiExceptionAndNoSecondRequest() = assertEndsOn(500)

    @Test
    fun anAnswer404EndsTheStreamWithAStormApiExceptionAndNoSecondRequest() = assertEndsOn(404)
}
