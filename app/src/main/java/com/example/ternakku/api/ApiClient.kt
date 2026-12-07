package com.example.ternakku.apiservice

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TokenManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "ternakku_session",
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        preferences.edit()
            .putString("jwt_token", token)
            .apply()
    }

    fun getToken(): String? {
        return preferences.getString("jwt_token", null)
    }

    fun clearToken() {
        preferences.edit()
            .remove("jwt_token")
            .apply()
    }
}

object ApiClient {

    private const val BASE_URL =
        "http://10.0.2.2:3000/api/v1/"

    @Volatile
    private var apiService: ApiService? = null

    fun getService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: buildService(context).also {
                apiService = it
            }
        }
    }

    private fun buildService(context: Context): ApiService {

        val tokenManager =
            TokenManager(context.applicationContext)

        val authInterceptor = Interceptor { chain ->

            val request = chain.request()
                .newBuilder()

            tokenManager.getToken()?.let { token ->
                request.header(
                    "Authorization",
                    "Bearer $token"
                )
            }

            chain.proceed(request.build())
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}
