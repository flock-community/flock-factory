// What a package may use, checked on the class files by `byterailsCheck` (part of `check`).
// People change this file; a factory worker may not.
byterails {
    kotlin()

    pkg("com.example.app") {
        allowAnything()
    }

    // The domain is pure: no library, nothing of the packages around it, and of the standard library, which
    // `kotlin()` lets in everywhere, nothing that reaches a file, the network or the console.
    pkg("com.example.app.domain") {
        isolated()
        deny("java.io")
        deny("java.net")
        deny("java.nio")
        deny("kotlin.io")
    }
}
