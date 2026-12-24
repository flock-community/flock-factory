package com.example.app.server

import com.example.app.server.http.startHttpServer
import kotlin.system.exitProcess

private const val DEFAULT_PORT = 8080
private const val WRONG_CALL = 2

fun main() {
    val port = port(System.getenv("PORT"))
    if (port == null) {
        System.err.println("PORT must be a number from 0 to 65535; 0 takes any free port")
        exitProcess(WRONG_CALL)
    }
    val server = startHttpServer(port)
    Runtime.getRuntime().addShutdownHook(Thread { server.stop() })
    // On one line of its own: whoever started this process reads the port from it.
    println("Listening on port ${server.port}")
    Thread.currentThread().join()
}

internal fun port(setting: String?): Int? = if (setting == null) DEFAULT_PORT else setting.toIntOrNull()?.takeIf { it in 0..MAX_PORT }

private const val MAX_PORT = 65535
