package com.molchattavera.board.routes

import com.molchattavera.board.database.Users
import com.molchattavera.board.models.*
import com.molchattavera.board.security.JwtConfig
import com.molchattavera.board.security.PasswordService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.authRoutes() {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val email = request.email.trim().lowercase()
            val username = request.username.trim()
            val password = request.password

            if (username.length < 2 || email.isBlank() || password.length < 6) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("Проверьте имя, email и пароль"))
                return@post
            }

            val user = transaction {
                val exists = Users.select { Users.email eq email }.singleOrNull()
                if (exists != null) return@transaction null

                val id = Users.insert {
                    it[Users.username] = username
                    it[Users.email] = email
                    it[Users.passwordHash] = PasswordService.hash(password)
                    it[Users.createdAt] = System.currentTimeMillis()
                } get Users.id

                Users.select { Users.id eq id }.single().toUserDto()
            }

            if (user == null) {
                call.respond(HttpStatusCode.Conflict, MessageResponse("Пользователь с таким email уже существует"))
            } else {
                call.respond(AuthResponse(JwtConfig.generateToken(user.id), user))
            }
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val email = request.email.trim().lowercase()

            val result = transaction {
                val row = Users.select { Users.email eq email }.singleOrNull() ?: return@transaction null
                val isPasswordCorrect = PasswordService.verify(request.password, row[Users.passwordHash])
                if (!isPasswordCorrect) return@transaction null
                row.toUserDto()
            }

            if (result == null) {
                call.respond(HttpStatusCode.Unauthorized, MessageResponse("Неверный email или пароль"))
            } else {
                call.respond(AuthResponse(JwtConfig.generateToken(result.id), result))
            }
        }
    }
}
