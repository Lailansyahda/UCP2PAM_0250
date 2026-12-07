package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.HewanRepository
import kotlinx.coroutines.launch

data class HewanUiState(
    val loading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val selected: Hewan? = null,
    val message: String? = null
)

class HewanViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = HewanRepository(application)

    var state = mutableStateOf(HewanUiState())
        private set

    fun loadHewan() {
        viewModelScope.launch {

            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val result = repository.getAll()

            state.value = if (result.isSuccess) {
                state.value.copy(
                    loading = false,
                    items = result.getOrDefault(emptyList())
                )
            } else {
                state.value.copy(
                    loading = false,
                    message = result.exceptionOrNull()?.message
                        ?: "Gagal memuat data hewan"
                )
            }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {

            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val result = repository.getById(id)

            state.value = if (result.isSuccess) {
                state.value.copy(
                    loading = false,
                    selected = result.getOrNull()
                )
            } else {
                state.value.copy(
                    loading = false,
                    message = result.exceptionOrNull()?.message
                        ?: "Gagal memuat detail hewan"
                )
            }
        }
    }

    fun save(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: String,
        status: String
    ) {

        val hargaValue = harga
            .filter { it.isDigit() }
            .toDoubleOrNull()

        if (
            nama.isBlank() ||
            jenis.isBlank() ||
            hargaValue == null ||
            hargaValue < 0 ||
            status.isBlank()
        ) {
            state.value = state.value.copy(
                message = "Periksa kembali nama, jenis, harga, dan status"
            )
            return
        }

        viewModelScope.launch {

            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggal_lahir = tanggalLahir.trim().ifBlank { null },
                harga = hargaValue,
                status = status.trim()
            )

            val result = if (id == null) {
                repository.create(request)
            } else {
                repository.update(id, request)
            }

            if (result.isSuccess) {

                val refreshResult = repository.getAll()

                state.value = state.value.copy(
                    loading = false,
                    items = refreshResult.getOrDefault(state.value.items),
                    message = if (id == null) {
                        "Data berhasil ditambahkan"
                    } else {
                        "Data berhasil diperbarui"
                    }
                )

            } else {
                state.value = state.value.copy(
                    loading = false,
                    message = result.exceptionOrNull()?.message
                        ?: "Gagal menyimpan data hewan"
                )
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {

            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val result = repository.delete(id)

            if (result.isSuccess) {

                val refreshResult = repository.getAll()

                state.value = state.value.copy(
                    loading = false,
                    items = refreshResult.getOrDefault(state.value.items),
                    message = "Data berhasil dihapus"
                )

            } else {
                state.value = state.value.copy(
                    loading = false,
                    message = result.exceptionOrNull()?.message
                        ?: "Gagal menghapus data"
                )
            }
        }
    }

    fun clearMessage() {
        state.value = state.value.copy(
            message = null
        )
    }
}
