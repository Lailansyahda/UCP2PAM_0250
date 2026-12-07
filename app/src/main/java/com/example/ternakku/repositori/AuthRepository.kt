package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.ApiClient
import com.example.ternakku.apiservice.TokenManager
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.RegisterRequest

class AuthRepository(context: Context) {

    private val api = ApiClient.getService(context)

    private val tokenManager =
        TokenManager(context.applicationContext)

    fun hasToken(): Boolean {
        return !tokenManager.getToken().isNullOrBlank()
    }

    fun logout() {
        tokenManager.clearToken()
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<Unit> {

        return try {

            val response = api.login(
                LoginRequest(email, password)
            )

            if (response.isSuccessful) {

                val token = response.body()?.token

                if (token.isNullOrBlank()) {
                    Result.failure(
                        Exception(
                            "Token tidak ditemukan pada respons login"
                        )
                    )
                } else {
                    tokenManager.saveToken(token)
                    Result.success(Unit)
                }

            } else {
                Result.failure(
                    Exception(
                        "Login gagal (${response.code()}): " +
                                response.errorBody()?.string().orEmpty()
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<String> {

        return try {

            val response = api.register(
                RegisterRequest(
                    username,
                    email,
                    password
                )
            )

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.message
                        ?: "Registrasi berhasil"
                )
            } else {
                Result.failure(
                    Exception(
                        "Registrasi gagal (${response.code()}): " +
                                response.errorBody()?.string().orEmpty()
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
