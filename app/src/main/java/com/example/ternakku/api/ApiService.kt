package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // AUTENTIKASI

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<MessageResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // DATA HEWAN

    @GET("hewan")
    suspend fun getHewan():
            Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<MessageResponse>
}
