package com.example.ternakku.modeldata

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Double,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Double,
    val status: String
)

data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: Hewan? = null
)
