package com.molchattavera.board.routes

import com.molchattavera.board.database.Ads
import com.molchattavera.board.database.Users
import com.molchattavera.board.models.MessageResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.profileRoutes() {
    authenticate("auth-jwt") {
        get("/profile/me") {
            val userId = call.currentUserId()
            val user = transaction {
                Users.select { Users.id eq userId }.singleOrNull()?.toUserDto()
            }

            if (user == null) {
                call.respond(HttpStatusCode.NotFound, MessageResponse("Пользователь не найден"))
            } else {
                call.respond(user)
            }
        }

        get("/profile/my-ads") {
            val userId = call.currentUserId()
            val ads = transaction {
                Ads.select { Ads.userId eq userId }
                    .orderBy(Ads.createdAt, SortOrder.DESC)
                    .map { it.toAdDto() }
            }
            call.respond(ads)
        }
    }
}
