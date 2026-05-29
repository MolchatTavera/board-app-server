package com.molchattavera.board.routes

import com.molchattavera.board.models.MessageResponse
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(MessageResponse("Board App Server работает"))
        }
        authRoutes()
        categoryRoutes()
        adRoutes()
        profileRoutes()
    }
}
