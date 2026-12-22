package hidden

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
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
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Hidden tests of benchmark task sr-1b-read-whole (ticket SR-1b of storm-review). Black box: each test runs
 * the launcher `diff parse <file>` as its own process and reads stdout, stderr and the exit code (ADR 0009).
 * Self-contained on purpose: it uses none of the product's own test helpers.
 *
 * Later tickets changed or settled what SR-1b left open, so nothing is asserted about: an `Only in` line
 * after the last file, a hunk before the first file, a `---` line without its `+++` line, and which line is
 * named when a hunk-shaped line stands directly under `-- `.
 */
class ReadWholeHiddenTest {
    private val workDir: Path = Files.createTempDirectory("hidden-sr-1b")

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

    /** Two files, `e.kt` and `f.kt`, each with one hunk of two lines. */
    private fun Run.assertBothFiles() {
        val files = assertParsed()
        assertEquals(listOf("e.kt", "f.kt"), files.map { it.path }, toString())
        assertEquals(listOf(1, 1), files.map { it.hunks.size }, toString())
        assertEquals(listOf(2, 2), files.map { it.lineCount }, toString())
    }

    private val JsonObject.path get() = getValue("path").jsonPrimitive.content
    private val JsonObject.kind get() = getValue("kind").jsonPrimitive.content
    private val JsonObject.hunks get() = getValue("hunks").jsonArray.map { it.jsonObject }
    private val JsonObject.lineCount get() = getValue("lines").jsonPrimitive.int
    private fun JsonObject.number(key: String) = getValue(key).jsonPrimitive.int

    private fun text(vararg lines: String) = lines.joinToString("\n", postfix = "\n")
    private fun plain(path: String, old: String, new: String) = arrayOf("--- a/$path", "+++ b/$path", "@@ -1 +1 @@", "-$old", "+$new")
    private fun git(path: String, old: String, new: String) = arrayOf("diff --git a/$path b/$path", *plain(path, old, new))

    /** The number, counted from 1, of the only line of [diff] that reads [line]. */
    private fun lineOf(diff: String, line: String): Int = diff.split("\n").withIndex().single { it.value == line }.index + 1

    private val onlyOneDiff = Regex("(?i)only one diff")

    // Real output of git 2.43: two commits, the first changes e.kt and the second f.kt.
    private val firstMail = arrayOf(
        "From fb9b793d4ccff7571228b13af96278ad969fe2d7 Mon Sep 17 00:00:00 2001",
        "From: A <a@example.com>",
        "Date: Mon, 21 Dec 2026 09:00:00 +0000",
        "Subject: [PATCH 1/2] Change e",
        "",
        "---",
        " e.kt | 2 +-",
        " 1 file changed, 1 insertion(+), 1 deletion(-)",
        "",
        "diff --git a/e.kt b/e.kt",
        "index 7898192..6178079 100644",
        "--- a/e.kt",
        "+++ b/e.kt",
        "@@ -1 +1 @@",
        "-a",
        "+b",
        "-- ",
        "2.43.0",
        "",
    )
    private val secondMail = arrayOf(
        "From 9f76645b6fe550428ef31290862509cfbdd42945 Mon Sep 17 00:00:00 2001",
        "From: A <a@example.com>",
        "Date: Mon, 21 Dec 2026 09:00:00 +0000",
        "Subject: [PATCH 2/2] Change f",
        "",
        "---",
        " f.kt | 2 +-",
        " 1 file changed, 1 insertion(+), 1 deletion(-)",
        "",
        "diff --git a/f.kt b/f.kt",
        "index f2ad6c7..4bcfe98 100644",
        "--- a/f.kt",
        "+++ b/f.kt",
        "@@ -1 +1 @@",
        "-c",
        "+d",
        "-- ",
        "2.43.0",
        "",
    )
    private val gitLogOfTwoCommits = text(
        "commit 9f76645b6fe550428ef31290862509cfbdd42945",
        "Author: A <a@example.com>",
        "Date:   Mon Dec 21 09:00:00 2026 +0000",
        "",
        "    Change f",
        "",
        "diff --git a/f.kt b/f.kt",
        "index f2ad6c7..4bcfe98 100644",
        "--- a/f.kt",
        "+++ b/f.kt",
        "@@ -1 +1 @@",
        "-c",
        "+d",
        "",
        "commit fb9b793d4ccff7571228b13af96278ad969fe2d7",
        "Author: A <a@example.com>",
        "Date:   Mon Dec 21 09:00:00 2026 +0000",
        "",
        "    Change e",
        "",
        "diff --git a/e.kt b/e.kt",
        "index 7898192..6178079 100644",
        "--- a/e.kt",
        "+++ b/e.kt",
        "@@ -1 +1 @@",
        "-a",
        "+b",
    )

    // The ticket's first example, which is its launcher example too.
    @Test
    fun `a hunk after a mail's From line fails at line 12 saying only one diff can be read`() {
        val diff = text(
            *plain("e.kt", "a", "b"),
            "-- ", "2.43.0", "",
            "From 1 Mon", "Subject: x", "",
            "@@ -10 +10 @@", "-secret", "+dropped",
            *plain("f.kt", "c", "d"),
        )

        parse(diff).assertFailed(line = 12, message = onlyOneDiff)
    }

    @Test
    fun `prose that starts with From after a signature fails at the first hunk-shaped line`() {
        val diff = text(*git("e.kt", "a", "b"), "-- ", "some words", "From here on", " @@ x", "-removed", "+added")

        parse(diff).assertFailed(line = lineOf(diff, " @@ x"))
    }

    @Test
    fun `a real format-patch series fails at the dashes under the second mail's message`() {
        // Between two mails git writes one more empty line than after the last one.
        val series = text(*firstMail, "", *secondMail)
        val dashes = series.split("\n").withIndex().filter { it.value == "---" }.map { it.index + 1 }
        assertEquals(2, dashes.size)

        parse(series).assertFailed(line = dashes[1], message = onlyOneDiff)
    }

    @Test
    fun `a real git log -p of two commits fails at the second commit line`() {
        val second = lineOf(gitLogOfTwoCommits, "commit fb9b793d4ccff7571228b13af96278ad969fe2d7")

        parse(gitLogOfTwoCommits).assertFailed(line = second, message = onlyOneDiff)
    }

    @Test
    fun `one format-patch mail parses and its signature is skipped`() {
        val run = parse(text(*firstMail))
        val file = run.assertParsed().single()

        assertEquals("e.kt", file.path, run.toString())
        assertEquals(1, file.hunks.size, run.toString())
        assertEquals(2, file.lineCount, run.toString())
    }

    @Test
    fun `words between two files fail at their line`() {
        val diff = text(*git("e.kt", "a", "b"), "some words", *git("f.kt", "c", "d"))

        parse(diff).assertFailed(line = lineOf(diff, "some words"))
    }

    @Test
    fun `an Only in line between two files is skipped`() {
        parse(text(*git("e.kt", "a", "b"), "Only in a: x.kt", *git("f.kt", "c", "d"))).assertBothFiles()
    }

    @Test
    fun `empty lines between two files of git are skipped`() {
        parse(text(*git("e.kt", "a", "b"), "", "", *git("f.kt", "c", "d"))).assertBothFiles()
    }

    @Test
    fun `a hunk that starts at line 0 with a count of 1 fails`() {
        val diff = text("--- a/e.kt", "+++ b/e.kt", "@@ -0,1 +0,1 @@", "-a", "+b")

        parse(diff).assertFailed(line = 3, message = Regex("""(?i)\b0\b.*\bcount\b|\bcount\b.*\b0\b"""))
    }

    @Test
    fun `an added file starts at line 0 with a count of 0 and parses`() {
        val run = parse(text("diff --git a/n.kt b/n.kt", "new file mode 100644", "--- /dev/null", "+++ b/n.kt", "@@ -0,0 +1,3 @@", "+x", "+y", "+z"))
        val file = run.assertParsed().single()

        assertEquals(listOf("n.kt", "added"), listOf(file.path, file.kind), run.toString())
        val hunk = file.hunks.single()
        assertEquals(listOf(0, 0, 1, 3), listOf("oldStart", "oldCount", "newStart", "newCount").map { hunk.number(it) }, run.toString())
    }

    @Test
    fun `a hunk whose numbers do not fit 32 bits fails at its header`() {
        parse(text("--- a/e.kt", "+++ b/e.kt", "@@ -2147483647,2 +2147483647,2 @@", " a", " b")).assertFailed(line = 3)
    }

    @Test
    fun `hunks out of order fail at the second header`() {
        val diff = text("--- a/e.kt", "+++ b/e.kt", "@@ -5 +5 @@", "-a", "+b", "@@ -1,6 +1,6 @@", " 1", " 2", " 3", " 4", " 5", " 6")

        parse(diff).assertFailed(line = lineOf(diff, "@@ -1,6 +1,6 @@"), message = Regex("(?i)overlap|before"))
    }

    // "Every earlier example of SR-1 still holds, the spec fixtures included."

    @Test
    fun `the spec's three large diffs keep parsing with all their files`() {
        for ((name, count) in mapOf("full.diff" to 1, "rework.diff" to 2, "graded.diff" to 4)) {
            val run = parseFile(Path("spec/open-review-format/examples").resolve(name))

            assertEquals(count, run.assertParsed().size, "$name\n$run")
        }
    }

    @Test
    fun `two plain files directly after each other keep parsing`() {
        parse(text(*plain("e.kt", "a", "b"), *plain("f.kt", "c", "d"))).assertBothFiles()
    }

    @Test
    fun `a cut-off hunk still fails at the line where the text ends`() {
        // Six lines, so the text ends at line 7.
        parse(text("diff --git a/e.kt b/e.kt", "--- a/e.kt", "+++ b/e.kt", "@@ -1,3 +1,3 @@", " one", " two"))
            .assertFailed(line = 7, message = Regex("""\b2\b\D+\b3\b"""))
    }

    // The escaped bug: an empty line before a file that starts with `---`, without a `diff --git` line.
    // ADR 0009 skips empty lines between two files, whichever way the second one starts.

    @Test
    fun `one empty line between two plain files is skipped`() {
        parse(text(*plain("e.kt", "a", "b"), "", *plain("f.kt", "c", "d"))).assertBothFiles()
    }

    @Test
    fun `two empty lines between two plain files are skipped`() {
        parse(text(*plain("e.kt", "a", "b"), "", "", *plain("f.kt", "c", "d"))).assertBothFiles()
    }
}
