package com.molchattavera.board.routes

import com.molchattavera.board.database.Ads
import com.molchattavera.board.database.Categories
import com.molchattavera.board.models.CreateAdRequest
import com.molchattavera.board.models.MessageResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.adRoutes() {
    get("/ads") {
        val query = call.request.queryParameters["query"]?.trim().orEmpty()
        val categoryId = call.request.queryParameters["categoryId"]?.toIntOrNull()

        val ads = transaction {
            Ads.selectAll()
                .orderBy(Ads.createdAt, SortOrder.DESC)
                .map { it.toAdDto() }
                .filter { ad ->
                    val matchesQuery = query.isBlank() ||
                        ad.title.contains(query, ignoreCase = true) ||
                        ad.description.contains(query, ignoreCase = true) ||
                        ad.location.contains(query, ignoreCase = true)

                    val matchesCategory = categoryId == null || ad.category.id == categoryId
                    matchesQuery && matchesCategory
                }
        }

        call.respond(ads)
    }

    get("/ads/search") {
        val query = call.request.queryParameters["query"]?.trim().orEmpty()
        val categoryId = call.request.queryParameters["categoryId"]?.toIntOrNull()

        val ads = transaction {
            Ads.selectAll()
                .orderBy(Ads.createdAt, SortOrder.DESC)
                .map { it.toAdDto() }
                .filter { ad ->
                    val matchesQuery = query.isBlank() ||
                        ad.title.contains(query, ignoreCase = true) ||
                        ad.description.contains(query, ignoreCase = true) ||
                        ad.location.contains(query, ignoreCase = true)

                    val matchesCategory = categoryId == null || ad.category.id == categoryId
                    matchesQuery && matchesCategory
                }
        }

        call.respond(ads)
    }

    get("/ads/{id}") {
        val id = call.parameters["id"]?.toIntOrNull()
        if (id == null) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse("Некорректный идентификатор объявления"))
            return@get
        }

        val ad = transaction {
            Ads.select { Ads.id eq id }.singleOrNull()?.toAdDto()
        }

        if (ad == null) {
            call.respond(HttpStatusCode.NotFound, MessageResponse("Объявление не найдено"))
        } else {
            call.respond(ad)
        }
    }

    authenticate("auth-jwt") {
        post("/ads") {
            val userId = call.currentUserId()
            val request = call.receive<CreateAdRequest>()

            if (!request.isValid()) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("Заполните все поля объявления"))
                return@post
            }

            val createdAd = transaction {
                val categoryExists = Categories.select { Categories.id eq request.categoryId }.singleOrNull() != null
                if (!categoryExists) return@transaction null

                val now = System.currentTimeMillis()
                val id = Ads.insert {
                    it[Ads.title] = request.title.trim()
                    it[Ads.description] = request.description.trim()
                    it[Ads.price] = request.price
                    it[Ads.location] = request.location.trim()
                    it[Ads.imageUrl] = request.imageUrl?.trim()?.ifBlank { null }
                    it[Ads.categoryId] = request.categoryId
                    it[Ads.userId] = userId
                    it[Ads.createdAt] = now
                    it[Ads.updatedAt] = now
                } get Ads.id

                Ads.select { Ads.id eq id }.single().toAdDto()
            }

            if (createdAd == null) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("Категория не найдена"))
            } else {
                call.respond(HttpStatusCode.Created, createdAd)
            }
        }

        put("/ads/{id}") {
            val userId = call.currentUserId()
            val id = call.parameters["id"]?.toIntOrNull()
            val request = call.receive<CreateAdRequest>()

            if (id == null || !request.isValid()) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("Некорректные данные объявления"))
                return@put
            }

            val updatedAd = transaction {
                val ad = Ads.select { Ads.id eq id }.singleOrNull() ?: return@transaction null
                if (ad[Ads.userId] != userId) return@transaction ForbiddenUpdate

                Ads.update({ Ads.id eq id }) {
                    it[Ads.title] = request.title.trim()
                    it[Ads.description] = request.description.trim()
                    it[Ads.price] = request.price
                    it[Ads.location] = request.location.trim()
                    it[Ads.imageUrl] = request.imageUrl?.trim()?.ifBlank { null }
                    it[Ads.categoryId] = request.categoryId
                    it[Ads.updatedAt] = System.currentTimeMillis()
                }
                Ads.select { Ads.id eq id }.single().toAdDto()
            }

            when (updatedAd) {
                null -> call.respond(HttpStatusCode.NotFound, MessageResponse("Объявление не найдено"))
                ForbiddenUpdate -> call.respond(HttpStatusCode.Forbidden, MessageResponse("Можно редактировать только свои объявления"))
                else -> call.respond(updatedAd)
            }
        }

        delete("/ads/{id}") {
            val userId = call.currentUserId()
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("Некорректный идентификатор объявления"))
                return@delete
            }

            val result = transaction {
                val ad = Ads.select { Ads.id eq id }.singleOrNull() ?: return@transaction DeleteResult.NOT_FOUND
                if (ad[Ads.userId] != userId) return@transaction DeleteResult.FORBIDDEN
                Ads.deleteWhere { Ads.id eq id }
                DeleteResult.DELETED
            }

            when (result) {
                DeleteResult.NOT_FOUND -> call.respond(HttpStatusCode.NotFound, MessageResponse("Объявление не найдено"))
                DeleteResult.FORBIDDEN -> call.respond(HttpStatusCode.Forbidden, MessageResponse("Можно удалять только свои объявления"))
                DeleteResult.DELETED -> call.respond(MessageResponse("Объявление удалено"))
            }
        }
    }
}

private fun CreateAdRequest.isValid(): Boolean =
    title.trim().length >= 3 &&
    description.trim().length >= 5 &&
    location.trim().isNotBlank() &&
    price >= 0.0

private object ForbiddenUpdate
private enum class DeleteResult { NOT_FOUND, FORBIDDEN, DELETED }
