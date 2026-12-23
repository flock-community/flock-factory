package com.example.app

import com.example.app.domain.greeting
import kotlin.system.exitProcess

private const val WRONG_CALL = 2

fun main(args: Array<String>) {
    val name = args.singleOrNull()
    if (name.isNullOrBlank()) {
        System.err.println("Usage: greet <name>")
        exitProcess(WRONG_CALL)
    }
    println(greeting(name))
}
