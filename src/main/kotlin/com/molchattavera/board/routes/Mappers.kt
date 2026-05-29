package com.molchattavera.board.routes

import com.molchattavera.board.database.Ads
import com.molchattavera.board.database.Categories
import com.molchattavera.board.database.Users
import com.molchattavera.board.models.AdDto
import com.molchattavera.board.models.CategoryDto
import com.molchattavera.board.models.UserDto
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.select

fun ResultRow.toUserDto(): UserDto = UserDto(
    id = this[Users.id],
    username = this[Users.username],
    email = this[Users.email]
)

fun ResultRow.toCategoryDto(): CategoryDto = CategoryDto(
    id = this[Categories.id],
    name = this[Categories.name]
)

fun ResultRow.toAdDto(): AdDto {
    val ad = this
    val category = Categories
        .select { Categories.id eq ad[Ads.categoryId] }
        .single()
        .toCategoryDto()

    val author = Users
        .select { Users.id eq ad[Ads.userId] }
        .single()
        .toUserDto()

    return AdDto(
        id = ad[Ads.id],
        title = ad[Ads.title],
        description = ad[Ads.description],
        price = ad[Ads.price],
        location = ad[Ads.location],
        imageUrl = ad[Ads.imageUrl],
        category = category,
        author = author,
        createdAt = ad[Ads.createdAt],
        updatedAt = ad[Ads.updatedAt]
    )
}
