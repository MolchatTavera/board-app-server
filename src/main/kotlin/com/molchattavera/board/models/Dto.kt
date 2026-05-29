package com.molchattavera.board.models

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponse(
    val message: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val email: String
)

@Serializable
data class CategoryDto(
    val id: Int,
    val name: String
)

@Serializable
data class AdDto(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val location: String,
    val imageUrl: String?,
    val category: CategoryDto,
    val author: UserDto,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class CreateAdRequest(
    val title: String,
    val description: String,
    val price: Double,
    val location: String,
    val categoryId: Int,
    val imageUrl: String? = null
)
