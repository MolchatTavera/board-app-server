package com.molchattavera.board.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        val jdbcUrl = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/board_app"
        val user = System.getenv("DB_USER") ?: "board_user"
        val password = System.getenv("DB_PASSWORD") ?: "board_password"

        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            this.jdbcUrl = jdbcUrl
            username = user
            this.password = password
            maximumPoolSize = 5
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        Database.connect(HikariDataSource(config))

        transaction {
            SchemaUtils.create(Users, Categories, Ads)

            if (Categories.selectAll().empty()) {
                listOf("Электроника", "Одежда", "Дом и быт", "Транспорт", "Недвижимость", "Услуги", "Другое")
                    .forEach { categoryName ->
                        Categories.insert { it[name] = categoryName }
                    }
            }
        }
    }
}
