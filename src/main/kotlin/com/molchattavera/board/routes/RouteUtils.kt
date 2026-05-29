package com.molchattavera.board.routes

import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal

fun ApplicationCall.currentUserId(): Int = principal<JWTPrincipal>()
    ?.payload
    ?.getClaim("userId")
    ?.asInt()
    ?: error("Пользователь не авторизован")
