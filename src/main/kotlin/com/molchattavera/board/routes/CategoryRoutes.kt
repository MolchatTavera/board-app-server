package com.molchattavera.board.routes

import com.molchattavera.board.database.Categories
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.categoryRoutes() {
    get("/categories") {
        val categories = transaction {
            Categories.selectAll().map { it.toCategoryDto() }
        }
        call.respond(categories)
    }
}
