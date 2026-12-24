package com.example.app.server.http

import com.example.app.contract.GreetingAnswer
import com.example.app.domain.greeting
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.runBlocking

private const val GRACE_MILLIS = 1_000L
private const val STOP_MILLIS = 5_000L

/** A server that is listening; [port] is the one it really got, also when 0 was asked for. */
class RunningServer(val port: Int, val stop: () -> Unit)

fun startHttpServer(port: Int): RunningServer {
    val server = embeddedServer(Netty, port = port) { routes() }.start(wait = false)
    val bound = runBlocking { server.engine.resolvedConnectors().first().port }
    return RunningServer(bound) { server.stop(GRACE_MILLIS, STOP_MILLIS) }
}

fun Application.routes() {
    install(ContentNegotiation) { json() }
    routing {
        get("/greeting") {
            val name = call.request.queryParameters["name"]
            if (name.isNullOrBlank()) {
                call.respondText("Usage: /greeting?name=<name>", status = HttpStatusCode.BadRequest)
            } else {
                call.respond(GreetingAnswer(greeting(name)))
            }
        }
    }
}
