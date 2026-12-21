package hidden

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Hidden tests of benchmark task sr-1c-real-output (ticket SR-1c of storm-review). Black box: each test runs
 * the launcher `diff parse <file>` as its own process and reads stdout, stderr and the exit code (ADR 0009).
 * Self-contained on purpose: it uses none of the product's own test helpers.
 */
class RealOutputHiddenTest {
    private val workDir: Path = Files.createTempDirectory("hidden-sr-1c")

    @AfterTest
    fun cleanUp() {
        workDir.toFile().deleteRecursively()
    }

    data class Run(val exitCode: Int, val stdout: String, val stderr: String) {
        val files: List<JsonObject> get() = stdout.lines().filter { it.isNotBlank() }.map { Json.parseToJsonElement(it).jsonObject }
        override fun toString() = "exit $exitCode\n--- stdout\n$stdout\n--- stderr\n$stderr"
    }

    private fun parse(diff: String): Run {
        val file = workDir.resolve("input-${System.nanoTime()}.diff")
        file.writeText(diff)
        return parseFile(file)
    }

    private fun parseFile(file: Path): Run {
        val java = Path(System.getProperty("java.home"), "bin", "java").toString()
        val out = workDir.resolve("stdout-${System.nanoTime()}")
        val err = workDir.resolve("stderr-${System.nanoTime()}")
        val process = ProcessBuilder(
            java, "-Djava.awt.headless=true", "-Dorg.slf4j.simpleLogger.defaultLogLevel=warn",
            "-cp", System.getProperty("java.class.path"),
            "community.flock.storm.harness.MainKt", "diff", "parse", file.toString(),
        ).redirectOutput(out.toFile()).redirectError(err.toFile()).start()
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            fail("diff parse did not return within 60 seconds")
        }
        // The JVM reports JAVA_TOOL_OPTIONS on stderr; that is not the launcher's output.
        val stderr = err.readText().lines().filterNot { it.startsWith("Picked up ") }.joinToString("\n")
        return Run(process.exitValue(), out.readText(), stderr)
    }

    private fun Run.assertParsed(): List<JsonObject> {
        assertEquals(0, exitCode, "expected the diff to parse\n$this")
        assertEquals("", stderr.trim(), "nothing on stderr when it parses\n$this")
        return files
    }

    private fun Run.assertFailed(line: Int, message: Regex = Regex(".")) {
        assertEquals(1, exitCode, "expected the parse to fail\n$this")
        assertEquals("", stdout, "nothing of a broken diff is printed\n$this")
        assertTrue(Regex("""(?i)\bline\W{0,3}$line\b""").containsMatchIn(stderr), "the error names line $line\n$this")
        assertTrue(message.containsMatchIn(stderr), "the error says ${message.pattern}\n$this")
    }

    private val JsonObject.path get() = getValue("path").jsonPrimitive.content
    private val JsonObject.kind get() = getValue("kind").jsonPrimitive.content
    private val JsonObject.hunkCount get() = getValue("hunks").jsonArray.size

    private fun text(vararg lines: String) = lines.joinToString("\n", postfix = "\n")
    private fun plain(path: String, old: String, new: String) = arrayOf("--- a/$path", "+++ b/$path", "@@ -1 +1 @@", "-$old", "+$new")
    private fun git(path: String, old: String, new: String) = arrayOf("diff --git a/$path b/$path", *plain(path, old, new))

    private fun toolOutput(name: String): Path = Path("core/src/jvmTest/resources/tool-output").resolve(name)
    private val onlyOneDiff = Regex("(?i)only one diff")

    @Test
    fun `an Only in line after the last file is skipped`() {
        val files = parse(text(*plain("e.kt", "a", "b"), "Only in a: x")).assertParsed()

        assertEquals(listOf("e.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `an Only in line before a signature after the last file is skipped`() {
        val files = parse(text(*git("e.kt", "a", "b"), "Only in a: x", "-- ", "2.43.0")).assertParsed()

        assertEquals(listOf("e.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `Only in lines before the first file and between files keep parsing`() {
        val files = parse(text("Only in a: x", *git("e.kt", "a", "b"), "Only in b: y", *git("f.kt", "c", "d"))).assertParsed()

        assertEquals(listOf("e.kt", "f.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `real diff -ru output has three files and m_kt has two hunks`() {
        val run = parseFile(toolOutput("diff-ru.diff"))
        val files = run.assertParsed()

        assertEquals(listOf("m.kt", "nn.kt", "sub/s.kt"), files.map { it.path }, run.toString())
        assertEquals(listOf(2, 1, 1), files.map { it.hunkCount }, run.toString())
        assertEquals(listOf("modified", "modified", "modified"), files.map { it.kind }, run.toString())
    }

    @Test
    fun `one empty line before a plain file is skipped`() {
        val files = parse(text(*plain("e.kt", "a", "b"), "", *plain("f.kt", "c", "d"))).assertParsed()

        assertEquals(listOf("e.kt", "f.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `two empty lines before a plain file are skipped`() {
        val files = parse(text(*plain("e.kt", "a", "b"), "", "", *plain("f.kt", "c", "d"))).assertParsed()

        assertEquals(listOf("e.kt", "f.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `a hunk before any file fails at line 1 saying it needs a file header`() {
        parse(text("@@ -1 +1 @@", "-secret", "+x", *git("f.kt", "c", "d")))
            .assertFailed(line = 1, message = Regex("(?i)file header"))
    }

    @Test
    fun `a lost plus-plus-plus line fails at line 2`() {
        parse(text("--- a/e.kt", "@@ -1 +1 @@", "-a", "+b", *git("f.kt", "c", "d"))).assertFailed(line = 2)
    }

    @Test
    fun `text before the first file that only looks like hunk lines parses`() {
        val message = arrayOf("Fix the thing", "", "- removed a check", "+ added a test", " indented note", "@@ wip", "")

        val files = parse(text(*message, *git("e.kt", "a", "b"))).assertParsed()

        assertEquals(listOf("e.kt"), files.map { it.path }, files.toString())
    }

    @Test
    fun `a diff command line without a file under it fails at that line`() {
        // Lines 1 to 6 are e.kt; line 7 is the command line with nothing under it.
        parse(text(*git("e.kt", "a", "b"), "diff -ru a/x b/x")).assertFailed(line = 7)
    }

    @Test
    fun `real output that parsed before keeps parsing with the same number of files`() {
        val expected = mapOf(
            "diff-u.diff" to 1, "diff-u-crlf.diff" to 1,
            "git-diff.diff" to 3, "git-diff-crlf.diff" to 3,
            "format-patch-1.diff" to 1, "log-p-1.diff" to 1,
            "show.diff" to 3,
        )

        val wrong = expected.mapNotNull { (name, count) ->
            val run = parseFile(toolOutput(name))
            if (run.exitCode == 0 && run.stderr.isBlank() && run.files.size == count) null else "$name: expected $count files\n$run"
        }
        assertEquals(emptyList(), wrong)
    }

    @Test
    fun `a real format-patch series fails at line 55 saying only one diff can be read`() {
        parseFile(toolOutput("format-patch-2.diff")).assertFailed(line = 55, message = onlyOneDiff)
    }

    @Test
    fun `a real git log -p of two commits fails at line 15 saying only one diff can be read`() {
        parseFile(toolOutput("log-p-2.diff")).assertFailed(line = 15, message = onlyOneDiff)
    }

    @Test
    fun `the launcher prints three JSON lines for real diff -ru output and exits 0`() {
        val run = parseFile(toolOutput("diff-ru.diff"))

        assertEquals(0, run.exitCode, run.toString())
        val lines = run.stdout.trimEnd('\n').lines()
        assertEquals(3, lines.size, "three JSON lines\n$run")
        for (line in lines) Json.parseToJsonElement(line).jsonObject
    }
}
