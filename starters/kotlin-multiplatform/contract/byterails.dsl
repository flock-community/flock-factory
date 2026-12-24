// What a package may use, checked on the class files by `byterailsCheck` (part of `check`).
// People change this file; a factory worker may not.
byterails {
    kotlin()

    // What the server and the apps send each other, and nothing else: no rule of the product, no HTTP
    // library. A change here is a change to what an installed app must still understand.
    pkg("com.example.app.contract") {
        isolated()
        allow("kotlinx.serialization")
    }
}
