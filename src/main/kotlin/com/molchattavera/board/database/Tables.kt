package com.molchattavera.board.database

import org.jetbrains.exposed.sql.Table

object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 64)
    val email = varchar("email", 128).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(id)
}

object Categories : Table("categories") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 64).uniqueIndex()

    override val primaryKey = PrimaryKey(id)
}

object Ads : Table("ads") {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 120)
    val description = text("description")
    val price = double("price")
    val location = varchar("location", 120)
    val imageUrl = varchar("image_url", 512).nullable()
    val categoryId = integer("category_id").references(Categories.id)
    val userId = integer("user_id").references(Users.id)
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}
