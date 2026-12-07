package com.example.ternakku.modeldata

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(
    val token: String,
    val user: UserData? = null
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null
)
