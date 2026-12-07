package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.ApiClient
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.HewanSingleResponse
import retrofit2.Response

class HewanRepository(context: Context) {

    private val api = ApiClient.getService(context)

    suspend fun getAll(): Result<List<Hewan>> {

        return try {
            val response = api.getHewan()

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.data ?: emptyList()
                )
            } else {
                Result.failure(
                    Exception(
                        "Gagal mengambil data (${response.code()}): " +
                                response.errorBody()?.string().orEmpty()
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getById(id: Int): Result<Hewan> {

        return try {
            val response = api.getHewanById(id)
            val item = response.body()?.data

            if (response.isSuccessful && item != null) {
                Result.success(item)
            } else {
                Result.failure(
                    Exception(
                        "Data hewan tidak ditemukan (${response.code()})"
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun create(
        request: HewanRequest
    ): Result<String> {
        return mutate {
            api.createHewan(request)
        }
    }

    suspend fun update(
        id: Int,
        request: HewanRequest
    ): Result<String> {
        return mutate {
            api.updateHewan(id, request)
        }
    }

    suspend fun delete(id: Int): Result<String> {

        return try {
            val response = api.deleteHewan(id)

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.message
                        ?: "Data berhasil dihapus"
                )
            } else {
                Result.failure(
                    Exception(
                        "Hapus gagal (${response.code()}): " +
                                response.errorBody()?.string().orEmpty()
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun mutate(
        call: suspend () -> Response<HewanSingleResponse>
    ): Result<String> {

        return try {
            val response = call()

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.message
                        ?: "Data berhasil disimpan"
                )
            } else {
                Result.failure(
                    Exception(
                        "Permintaan gagal (${response.code()}): " +
                                response.errorBody()?.string().orEmpty()
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
