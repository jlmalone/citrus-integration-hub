package com.citrus.plugins

import com.citrus.routes.integrationRoutes
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("🍊 Citrus Integration Hub - Running on port 8081")
        }

        get("/health") {
            call.respondText("OK")
        }

        integrationRoutes()
    }
}
