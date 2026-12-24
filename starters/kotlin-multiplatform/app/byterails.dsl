// What a package may use, checked on the class files by `byterailsCheck` (part of `check`).
// People change this file; a factory worker may not.
byterails {
    kotlin()
    allow("com.example.app.domain")
    allow("androidx.compose")
    allow("org.jetbrains.compose")

    // Starts the app on each platform and connects the parts.
    pkg("com.example.app.app") {
        flat()
        allowAnything()
    }

    // Screens draw what they are given and report what a person did. They reach no server, file or clock
    // themselves, so a test can show a screen any state.
    pkg("com.example.app.app.ui") {
        deny("io.ktor")
        deny("java.io")
        deny("java.net")
        deny("java.nio")
        deny("kotlin.io")
    }
}
