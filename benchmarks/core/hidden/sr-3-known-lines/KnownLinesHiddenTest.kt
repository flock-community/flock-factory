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
import kotlin.test.fail

/**
 * Hidden tests of benchmark task sr-3-known-lines (ticket SR-3 of storm-review). Black box: each test runs the
 * launcher `diff lines <file> <path> <OLD|NEW>` as its own process and reads stdout and the exit code
 * (ADR 0009). Self-contained on purpose: it uses none of the product's own test helpers.
 *
 * Deliberately not judged: the order of the JSON keys, what goes to stderr, `whole` of a side that does not
 * exist where the ticket only says it does not exist, the hunk of a line, an argument too many, what
 * `diff parse` and `diff stats` answer, and diffs that cannot be read.
 */
class KnownLinesHiddenTest {
    private val workDir: Path = Files.createTempDirectory("hidden-sr-3")

    @AfterTest
    fun cleanUp() {
        workDir.toFile().deleteRecursively()
    }

    data class Run(val exitCode: Int, val stdout: String, val stderr: String) {
        override fun toString() = "exit $exitCode\n--- stdout\n$stdout\n--- stderr\n$stderr"
    }

    private fun linesOf(diff: Path, path: String, side: String): Run {
        val java = Path(System.getProperty("java.home"), "bin", "java").toString()
        val out = workDir.resolve("stdout-${System.nanoTime()}")
        val err = workDir.resolve("stderr-${System.nanoTime()}")
        val process = ProcessBuilder(
            java, "-Djava.awt.headless=true", "-Dorg.slf4j.simpleLogger.defaultLogLevel=warn",
            "-cp", System.getProperty("java.class.path"),
            "community.flock.storm.harness.MainKt", "diff", "lines", diff.toString(), path, side,
        ).redirectOutput(out.toFile()).redirectError(err.toFile()).start()
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            fail("diff lines did not return within 60 seconds")
        }
        return Run(process.exitValue(), out.readText(), err.readText())
    }

    private fun text(vararg lines: String) = lines.joinToString("\n", postfix = "\n")

    private fun write(diff: String): Path = workDir.resolve("input-${System.nanoTime()}.diff").also { it.writeText(diff) }

    private fun spec(name: String): Path = Path("spec/open-review-format/examples").resolve(name)

    private fun Run.answer(what: String): JsonObject {
        assertEquals(0, exitCode, "$what\n$this")
        val printed = stdout.trimEnd('\n').lines()
        assertEquals(1, printed.size, "one line on stdout, $what\n$this")
        return Json.parseToJsonElement(printed.single()).jsonObject
    }

    private fun assertAnswer(diff: Path, path: String, side: String, expected: String) {
        val run = linesOf(diff, path, side)

        assertEquals(Json.parseToJsonElement(expected).jsonObject, run.answer("$path $side"), "$path $side\n$run")
    }

    /** The side does not exist, so every line of it is one the file does not have. */
    private fun assertNoSide(diff: Path, path: String, side: String) {
        val run = linesOf(diff, path, side)
        val answer = run.answer("$path $side")

        assertEquals("in-diff", answer.getValue("file").jsonPrimitive.content, "$path $side\n$run")
        assertEquals(false, answer.getValue("exists").jsonPrimitive.boolean, "$path $side\n$run")
        assertEquals(emptyList(), answer.getValue("known").jsonArray.map { it.jsonPrimitive.int }, "$path $side\n$run")
    }

    private fun whole(vararg known: Int) = """{"file":"in-diff","exists":true,"whole":true,"known":${known.toList()}}"""
    private fun part(vararg known: Int) = """{"file":"in-diff","exists":true,"whole":false,"known":${known.toList()}}"""
    private val nothingKnown = part()
    private val absent = """{"file":"in-diff","exists":false,"whole":false,"known":[]}"""
    private val notInDiff = """{"file":"not-in-diff","exists":true,"whole":false,"known":[]}"""

    @Test
    fun example1ARenamedFileKnowsTheLinesOfItsHunkOnBothSides() {
        val diff = spec("valid/anchors-renamed-file.diff")

        assertAnswer(diff, "new.kt", "OLD", part(2, 3))
        assertAnswer(diff, "new.kt", "NEW", part(3, 4))
    }

    @Test
    fun example2LinesOutsideTheHunksAreNotKnown() {
        val diff = write(text("diff --git a/m.kt b/m.kt", "--- a/m.kt", "+++ b/m.kt", "@@ -3,3 +3,2 @@", " c", "-d", " e"))

        assertAnswer(diff, "m.kt", "OLD", part(3, 4, 5))
        assertAnswer(diff, "m.kt", "NEW", part(3, 4))
    }

    @Test
    fun example3AnAddedFileIsWholeOnTheNewSideAndAbsentOnTheOld() {
        val diff = spec("invalid/line-not-in-file-added.diff")

        assertAnswer(diff, "n.kt", "NEW", whole(1, 2, 3))
        assertAnswer(diff, "n.kt", "OLD", absent)
    }

    @Test
    fun example4ADeletedFileIsWholeOnTheOldSideAndAbsentOnTheNew() {
        val diff = spec("valid/anchors-deleted-file.diff")

        assertAnswer(diff, "d.kt", "OLD", whole(1, 2))
        assertAnswer(diff, "d.kt", "NEW", absent)
    }

    @Test
    fun example5BinaryRenameOnlyAndModeOnlyFilesHaveNoKnownLines() {
        val diff = write(
            text(
                "diff --git a/b.png b/b.png", "index 1234567..89abcde 100644", "Binary files a/b.png and b/b.png differ",
                "diff --git a/old.kt b/new.kt", "similarity index 100%", "rename from old.kt", "rename to new.kt",
                "diff --git a/run.sh b/run.sh", "old mode 100644", "new mode 100755",
            ),
        )

        for (path in listOf("b.png", "new.kt", "run.sh")) {
            assertAnswer(diff, path, "OLD", nothingKnown)
            assertAnswer(diff, path, "NEW", nothingKnown)
        }
    }

    @Test
    fun example5AnAddedBinaryFileHasNoKnownLinesAndNoOldSide() {
        val diff = write(
            text("diff --git a/b.png b/b.png", "new file mode 100644", "index 0000000..89abcde", "Binary files /dev/null and b/b.png differ"),
        )

        assertAnswer(diff, "b.png", "NEW", nothingKnown)
        assertNoSide(diff, "b.png", "OLD")
    }

    @Test
    fun example6AnEmptyNewFileAndAnEmptyDeletedFile() {
        val added = write(text("diff --git a/e.kt b/e.kt", "new file mode 100644", "index 0000000..e69de29"))
        val deleted = write(text("diff --git a/e.kt b/e.kt", "deleted file mode 100644", "index e69de29..0000000"))

        assertNoSide(added, "e.kt", "OLD")
        assertAnswer(added, "e.kt", "NEW", nothingKnown)
        assertNoSide(deleted, "e.kt", "NEW")
        assertAnswer(deleted, "e.kt", "OLD", nothingKnown)
    }

    @Test
    fun example7ARenamedFilesOldPathIsNotInTheDiff() {
        val diff = spec("valid/anchors-renamed-file.diff")

        assertAnswer(diff, "old.kt", "OLD", notInDiff)
        assertAnswer(diff, "old.kt", "NEW", notInDiff)
    }

    @Test
    fun example8ATypeChangeIsWholeOnBothSides() {
        val diff = Path("core/src/jvmTest/resources/tool-output/git-diff-typechange.diff")

        assertAnswer(diff, "tc", "OLD", whole(1))
        assertAnswer(diff, "tc", "NEW", whole(1))
    }

    @Test
    fun example9TheBinaryNewSideOfATypeChangeIsNotKnown() {
        val diff = write(
            text(
                "diff --git a/t b/t", "deleted file mode 100644", "--- a/t", "+++ /dev/null", "@@ -1 +0,0 @@", "-x",
                "diff --git a/t b/t", "new file mode 100644", "Binary files /dev/null and b/t differ",
            ),
        )

        assertAnswer(diff, "t", "NEW", nothingKnown)
        assertAnswer(diff, "t", "OLD", whole(1))
    }

    @Test
    fun example9MirroredTheBinaryOldSideOfATypeChangeIsNotKnown() {
        val diff = write(
            text(
                "diff --git a/t b/t", "deleted file mode 100644", "Binary files a/t and /dev/null differ",
                "diff --git a/t b/t", "new file mode 100644", "--- /dev/null", "+++ b/t", "@@ -0,0 +1 @@", "+y",
            ),
        )

        assertAnswer(diff, "t", "OLD", nothingKnown)
        assertAnswer(diff, "t", "NEW", whole(1))
    }

    // The diffs below are real output of git 2.43.

    @Test
    fun aLinkThatBecameABinaryFileWrittenAsABinaryPatch() {
        val diff = write(
            text(
                "diff --git a/tobin b/tobin",
                "deleted file mode 120000",
                "index 4cbb553..0000000",
                "--- a/tobin",
                "+++ /dev/null",
                "@@ -1 +0,0 @@",
                "-target.txt",
                "\\ No newline at end of file",
                "diff --git a/tobin b/tobin",
                "new file mode 100644",
                "index 0000000000000000000000000000000000000000..029ace0fcbb58feb758971feed0457fd34dbb60b",
                "GIT binary patch",
                "literal 16",
                "XcmeAS@N?(olHy`uVBq!ia0vnc8m<D~",
                "",
                "literal 0",
                "HcmV?d00001",
                "",
            ),
        )

        assertAnswer(diff, "tobin", "NEW", nothingKnown)
        assertAnswer(diff, "tobin", "OLD", whole(1))
    }

    @Test
    fun aBinaryFileThatBecameALinkWrittenAsABinaryPatch() {
        val diff = write(
            text(
                "diff --git a/tolink b/tolink",
                "deleted file mode 100644",
                "index 029ace0fcbb58feb758971feed0457fd34dbb60b..0000000000000000000000000000000000000000",
                "GIT binary patch",
                "literal 0",
                "HcmV?d00001",
                "",
                "literal 16",
                "XcmeAS@N?(olHy`uVBq!ia0vnc8m<D~",
                "",
                "diff --git a/tolink b/tolink",
                "new file mode 120000",
                "index 0000000..4cbb553",
                "--- /dev/null",
                "+++ b/tolink",
                "@@ -0,0 +1 @@",
                "+target.txt",
                "\\ No newline at end of file",
            ),
        )

        assertAnswer(diff, "tolink", "OLD", nothingKnown)
        assertAnswer(diff, "tolink", "NEW", whole(1))
    }

    @Test
    fun aTextFileThatBecameALinkIsKnownWholeOnBothSides() {
        val diff = write(
            text(
                "diff --git a/notes b/notes",
                "deleted file mode 100644",
                "index 4cb29ea..0000000",
                "--- a/notes",
                "+++ /dev/null",
                "@@ -1,3 +0,0 @@",
                "-one",
                "-two",
                "-three",
                "diff --git a/notes b/notes",
                "new file mode 120000",
                "index 0000000..4cbb553",
                "--- /dev/null",
                "+++ b/notes",
                "@@ -0,0 +1 @@",
                "+target.txt",
                "\\ No newline at end of file",
            ),
        )

        assertAnswer(diff, "notes", "OLD", whole(1, 2, 3))
        assertAnswer(diff, "notes", "NEW", whole(1))
    }

    @Test
    fun anEmptyTextFileThatBecameALinkHasAnOldSideWithNoLines() {
        val diff = write(
            text(
                "diff --git a/empty b/empty",
                "deleted file mode 100644",
                "index e69de29..0000000",
                "diff --git a/empty b/empty",
                "new file mode 120000",
                "index 0000000..4cbb553",
                "--- /dev/null",
                "+++ b/empty",
                "@@ -0,0 +1 @@",
                "+target.txt",
                "\\ No newline at end of file",
            ),
        )

        assertAnswer(diff, "empty", "OLD", whole())
        assertAnswer(diff, "empty", "NEW", whole(1))
    }
}
