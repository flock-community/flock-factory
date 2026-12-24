// What a package may use, checked on the class files by `byterailsCheck` (part of `check`).
// People change this file; a factory worker may not.
byterails {
    kotlin()

    // The rules of the product are pure: no library, and of the standard library, which `kotlin()` lets in
    // everywhere, nothing that reaches a file, the network or the console. So they mean the same on the
    // server and in every app, and a test of them needs nothing started.
    pkg("com.example.app.domain") {
        isolated()
        deny("java.io")
        deny("java.net")
        deny("java.nio")
        deny("kotlin.io")
    }
}
