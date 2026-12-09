
package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.HewanRepository
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

    private fun cleanErrorMessage(
        rawMessage: String?,
        fallback: String
    ): String {
        if (rawMessage.isNullOrBlank()) return fallback

        return try {
            val start = rawMessage.indexOf("{")
            val end = rawMessage.lastIndexOf("}")

            if (start >= 0 && end > start) {
                val json = JSONObject(
                    rawMessage.substring(start, end + 1)
                )

                json.optString("message")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: fallback
            } else {
                rawMessage
            }
        } catch (e: Exception) {
            fallback
        }
    }

    private fun isValidDate(date: String): Boolean {
        return try {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }

            val parsedDate = formatter.parse(date)
                ?: return false

            // Pastikan format tanggal benar-benar yyyy-MM-dd
            if (formatter.format(parsedDate) != date) {
                return false
            }

            val today = Date()
            val todayString = formatter.format(today)

            date <= todayString
        } catch (e: Exception) {
            false
        }
    }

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
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Gagal memuat data hewan"
                    )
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
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Gagal memuat detail hewan"
                    )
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
        val namaBersih = nama.trim()
        val jenisBersih = jenis.trim()
        val tanggalBersih = tanggalLahir.trim()
        val statusBersih = status.trim()

        val hargaValue = harga
            .filter { it.isDigit() }
            .toDoubleOrNull()

        when {
            namaBersih.isBlank() -> {
                state.value = state.value.copy(
                    message = "Nama hewan harus diisi"
                )
                return
            }

            jenisBersih.isBlank() -> {
                state.value = state.value.copy(
                    message = "Jenis hewan harus diisi"
                )
                return
            }

            tanggalBersih.isNotBlank() &&
                    !isValidDate(tanggalBersih) -> {
                state.value = state.value.copy(
                    message = "Tanggal lahir tidak valid atau melebihi hari ini"
                )
                return
            }

            hargaValue == null -> {
                state.value = state.value.copy(
                    message = "Harga harus diisi dengan angka"
                )
                return
            }

            hargaValue <= 0 -> {
                state.value = state.value.copy(
                    message = "Harga harus lebih dari Rp0"
                )
                return
            }

            statusBersih !in listOf("Tersedia", "Terjual") -> {
                state.value = state.value.copy(
                    message = "Pilih status Tersedia atau Terjual"
                )
                return
            }
        }

        viewModelScope.launch {
            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val request = HewanRequest(
                nama = namaBersih,
                jenis = jenisBersih,
                tanggal_lahir = tanggalBersih.ifBlank { null },
                harga = hargaValue,
                status = statusBersih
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
                    items = refreshResult.getOrDefault(
                        state.value.items
                    ),
                    message = if (id == null) {
                        "Data hewan berhasil ditambahkan"
                    } else {
                        "Data hewan berhasil diperbarui"
                    }
                )
            } else {
                state.value = state.value.copy(
                    loading = false,
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Gagal menyimpan data hewan"
                    )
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
                    items = refreshResult.getOrDefault(
                        state.value.items
                    ),
                    selected = null,
                    message = "Data hewan berhasil dihapus"
                )
            } else {
                state.value = state.value.copy(
                    loading = false,
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Gagal menghapus data hewan"
                    )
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
