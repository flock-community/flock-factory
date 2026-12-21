package hidden

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Hidden tests of benchmark task sr-2-paths (ticket SR-2 of storm-review). Black box: each test runs the
 * launcher `diff parse <file>` as its own process and reads stdout, stderr and the exit code (ADR 0009).
 * Self-contained on purpose: it uses none of the product's own test helpers.
 *
 * A later ticket changed the path of a plain `diff` `Binary files` line, so for such a file only its
 * place, kind and binary flag are asserted, never its path.
 */
class PathsHiddenTest {
    private val workDir: Path = Files.createTempDirectory("hidden-sr-2")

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
    private val JsonObject.oldPath get() = get("oldPath")?.jsonPrimitive?.content
    private val JsonObject.kind get() = getValue("kind").jsonPrimitive.content
    private val JsonObject.binary get() = getValue("binary").jsonPrimitive.boolean
    private val JsonObject.hunks get() = getValue("hunks").jsonArray.map { it.jsonObject }
    private val JsonObject.lineCount get() = getValue("lines").jsonPrimitive.int

    private fun text(vararg lines: String) = lines.joinToString("\n", postfix = "\n")
    private fun git(path: String, old: String, new: String) =
        arrayOf("diff --git a/$path b/$path", "--- a/$path", "+++ b/$path", "@@ -1 +1 @@", "-$old", "+$new")

    private fun spec(name: String): Path = Path("spec/open-review-format/examples").resolve(name)
    private fun toolOutput(name: String): Path = Path("core/src/jvmTest/resources/tool-output").resolve(name)

    @Test
    fun `a quoted path is unescaped and its octal bytes are decoded as UTF-8`() {
        val run = parseFile(spec("valid/anchors-quoted-path.diff"))

        assertEquals("spät/a b.kt", run.assertParsed().single().path, run.toString())
    }

    @Test
    fun `a byte that is not UTF-8 in a quoted path becomes U+FFFD and the parse goes on`() {
        val run = parse(text("--- \"a/x\\377.kt\"", "+++ \"b/x\\377.kt\"", "@@ -1 +1 @@", "-a", "+b"))

        assertEquals("x\uFFFD.kt", run.assertParsed().single().path, run.toString())
    }

    @Test
    fun `an unknown escape in a quoted path fails at its line`() {
        parse(text("--- a/x.kt", "+++ \"b/x\\q.kt\"", "@@ -1 +1 @@", "-a", "+b")).assertFailed(line = 2)
    }

    @Test
    fun `a renamed file has the new path, the old path and kind renamed`() {
        val run = parseFile(spec("valid/anchors-renamed-file.diff"))
        val file = run.assertParsed().single()

        assertEquals(listOf("new.kt", "old.kt", "renamed"), listOf(file.path, file.oldPath, file.kind), run.toString())
    }

    @Test
    fun `a rename without hunks takes its paths from the rename lines`() {
        val run = parse(text("diff --git a/old.kt b/new.kt", "similarity index 100%", "rename from old.kt", "rename to new.kt"))
        val file = run.assertParsed().single()

        assertEquals(listOf("new.kt", "old.kt", "renamed"), listOf(file.path, file.oldPath, file.kind), run.toString())
        assertEquals(emptyList(), file.hunks, run.toString())
    }

    @Test
    fun `a mode change only takes its path from diff --git, also with a space in it, and has no hunks`() {
        for (path in listOf("m.sh", "x y.kt")) {
            val run = parse(text("diff --git a/$path b/$path", "old mode 100644", "new mode 100755"))
            val file = run.assertParsed().single()

            assertEquals(listOf(path, "modified"), listOf(file.path, file.kind), run.toString())
            assertFalse(file.binary, run.toString())
            assertEquals(emptyList(), file.hunks, run.toString())
        }
    }

    @Test
    fun `a diff --git line that cannot be split into equal halves fails at line 1`() {
        parse(text("diff --git a/x.kt b/y.kt", "old mode 100644", "new mode 100755")).assertFailed(line = 1)
    }

    @Test
    fun `a binary file of git has its path, is binary and has no hunks`() {
        val run = parse(text("diff --git a/img.png b/img.png", "index 1234567..89abcde 100644", "Binary files a/img.png and b/img.png differ"))
        val file = run.assertParsed().single()

        assertEquals("img.png", file.path, run.toString())
        assertTrue(file.binary, run.toString())
        assertEquals(emptyList(), file.hunks, run.toString())
    }

    @Test
    fun `a new empty file is added and a deleted empty file is deleted, both without hunks`() {
        val run = parse(
            text(
                "diff --git a/n.kt b/n.kt", "new file mode 100644", "index 0000000..e69de29",
                "diff --git a/d.kt b/d.kt", "deleted file mode 100644", "index e69de29..0000000",
            ),
        )
        val files = run.assertParsed()

        assertEquals(listOf("n.kt" to "added", "d.kt" to "deleted"), files.map { it.path to it.kind }, run.toString())
        assertEquals(listOf(0, 0), files.map { it.hunks.size }, run.toString())
    }

    @Test
    fun `a copied file takes its path from copy to, or from the plus-plus-plus line when it has a hunk`() {
        val without = parseFile(spec("valid/anchors-copied-file.diff"))
        val bare = without.assertParsed().single()
        assertEquals(listOf("b.kt", "a.kt", "copied"), listOf(bare.path, bare.oldPath, bare.kind), without.toString())
        assertEquals(emptyList(), bare.hunks, without.toString())

        val with = parse(
            text("diff --git a/a.kt b/b.kt", "similarity index 90%", "copy from a.kt", "copy to b.kt", "--- a/a.kt", "+++ b/b.kt", "@@ -1 +1 @@", "-x", "+y"),
        )
        val file = with.assertParsed().single()
        assertEquals(listOf("b.kt", "a.kt", "copied"), listOf(file.path, file.oldPath, file.kind), with.toString())
        assertEquals(1, file.hunks.size, with.toString())
    }

    @Test
    fun `the same path twice fails where it appears the second time and names the path`() {
        // Lines 1 to 6 are e.kt; line 7 is the second `diff --git` line of e.kt.
        parse(text(*git("e.kt", "a", "b"), *git("e.kt", "c", "d"))).assertFailed(line = 7, message = Regex("""e\.kt"""))
    }

    @Test
    fun `a line that is not one of git's own header lines fails at that line`() {
        parse(text("diff --git a/e.kt b/e.kt", "GARBAGE LINE", "--- a/e.kt", "+++ b/e.kt", "@@ -1 +1 @@", "-a", "+b"))
            .assertFailed(line = 2)
    }

    @Test
    fun `a no-newline marker that does not follow the last line of a side fails at the marker`() {
        // Line 4 is the hunk header, line 6 the marker.
        parse(text("diff --git a/e.kt b/e.kt", "--- a/e.kt", "+++ b/e.kt", "@@ -1,2 +1,2 @@", " a", "\\ No newline at end of file", "-b", "+c"))
            .assertFailed(line = 6)
    }

    @Test
    fun `a byte order mark before the first file header is ignored`() {
        val run = parse("\uFEFF" + text(*git("e.kt", "a", "b")))

        assertEquals(listOf("e.kt"), run.assertParsed().map { it.path }, run.toString())
    }

    @Test
    fun `white space between Only in lines after the last file is skipped`() {
        val run = parse(text(*git("e.kt", "a", "b"), "Only in a: x", "   ", "Only in a: y"))

        assertEquals(listOf("e.kt"), run.assertParsed().map { it.path }, run.toString())
    }

    @Test
    fun `an added file whose hunk is not -0,0 +1,n fails at the hunk header`() {
        // Line 5 is the hunk header.
        parse(text("diff --git a/n.kt b/n.kt", "new file mode 100644", "--- /dev/null", "+++ b/n.kt", "@@ -0,0 +3,2 @@", "+x", "+y"))
            .assertFailed(line = 5)
    }

    @Test
    fun `a hunk without lines fails`() {
        val run = parse(text("--- a/e.kt", "+++ b/e.kt", "@@ -1,0 +1,0 @@"))

        assertEquals(1, run.exitCode, run.toString())
        assertEquals("", run.stdout, run.toString())
    }

    @Test
    fun `real diff -ru output with a Binary files line has four files, the binary one first`() {
        val run = parseFile(toolOutput("diff-ru-binary.diff"))
        val files = run.assertParsed()

        assertEquals(4, files.size, run.toString())
        assertEquals(listOf(true, false, false, false), files.map { it.binary }, run.toString())
        assertEquals(emptyList(), files[0].hunks, run.toString())
        assertEquals(listOf("m.kt", "nn.kt", "sub/s.kt"), files.drop(1).map { it.path }, run.toString())
    }

    @Test
    fun `real diff -ruN output has an added and a deleted file without dev null`() {
        val run = parseFile(toolOutput("diff-ruN.diff"))
        val files = run.assertParsed()

        assertEquals(
            listOf("aonly.kt" to "deleted", "m.kt" to "modified", "nn.kt" to "modified", "sub/s.kt" to "modified", "zz_only.kt" to "added"),
            files.map { it.path to it.kind },
            run.toString(),
        )
    }

    @Test
    fun `the launcher prints oldPath for a renamed file and binary for a binary file`() {
        val run = parse(
            text(
                "diff --git a/old.kt b/new.kt", "similarity index 90%", "rename from old.kt", "rename to new.kt",
                "--- a/old.kt", "+++ b/new.kt", "@@ -1 +1 @@", "-a", "+b",
                "diff --git a/img.png b/img.png", "index 1234567..89abcde 100644", "Binary files a/img.png and b/img.png differ",
            ),
        )
        val (renamed, binary) = run.assertParsed().also { assertEquals(2, it.size, run.toString()) }

        assertEquals(setOf("path", "oldPath", "kind", "binary", "hunks", "lines"), renamed.keys, run.toString())
        assertEquals(listOf("new.kt", "old.kt", "renamed"), listOf(renamed.path, renamed.oldPath, renamed.kind), run.toString())
        assertFalse(renamed.binary, run.toString())
        assertEquals(setOf("path", "kind", "binary", "hunks", "lines"), binary.keys, run.toString())
        assertTrue(binary.binary, run.toString())
    }

    // The escaped bug: a `Binary files` line as the very first line of `diff -r` output. Assert the number of
    // files, their order, kinds and binary flags; never the binary file's path (see the class comment).

    private val binaryFirst = listOf(
        "Binary files old/b.bin and new/b.bin differ",
        "diff -ru old/m.kt new/m.kt",
        "--- old/m.kt\t2026-12-21 14:50:12.118594736 +0000",
        "+++ new/m.kt\t2026-12-21 14:50:12.118594736 +0000",
        "@@ -1 +1 @@",
        "-a",
        "+b",
    )

    private fun assertBinaryFirstThenText(run: Run) {
        val files = run.assertParsed()
        assertEquals(2, files.size, "two files: no file is dropped\n$run")
        assertEquals(listOf(true, false), files.map { it.binary }, run.toString())
        assertEquals(emptyList(), files[0].hunks, run.toString())
        assertEquals(1, files[1].hunks.size, run.toString())
        assertEquals(2, files[1].lineCount, run.toString())
    }

    @Test
    fun `a Binary files line as the first line of CRLF diff -r output is a file`() {
        assertBinaryFirstThenText(parse(binaryFirst.joinToString("\r\n", postfix = "\r\n")))
    }

    @Test
    fun `a Binary files line as the first line of diff -r output is a file`() {
        assertBinaryFirstThenText(parse(binaryFirst.joinToString("\n", postfix = "\n")))
    }
}
