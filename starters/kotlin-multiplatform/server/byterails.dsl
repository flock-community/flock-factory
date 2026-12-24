// What a package may use, checked on the class files by `byterailsCheck` (part of `check`).
// People change this file; a factory worker may not.
byterails {
    kotlin()
    allow("com.example.app.domain")
    allow("com.example.app.contract")
    allow("kotlinx.coroutines")
    allow("kotlinx.serialization")

    // Starts the parts and connects them; decides nothing itself.
    pkg("com.example.app.server") {
        flat()
        allowAnything()
    }

    // The only place that knows HTTP: a rule of the product never depends on how a request arrives.
    pkg("com.example.app.server.http") {
        exclusive("io.ktor")
    }
}
