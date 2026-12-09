
package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AuthUiState(
    val loading: Boolean = false,
    val loggedIn: Boolean = false,
    val message: String? = null
)

class AuthViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = AuthRepository(application)

    var state = mutableStateOf(
        AuthUiState(loggedIn = repository.hasToken())
    )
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
                val jsonText = rawMessage.substring(start, end + 1)
                val json = JSONObject(jsonText)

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

    fun login(email: String, password: String) {
        when {
            email.isBlank() -> {
                state.value = state.value.copy(
                    message = "Email harus diisi"
                )
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches() -> {
                state.value = state.value.copy(
                    message = "Format email tidak valid"
                )
                return
            }

            password.isBlank() -> {
                state.value = state.value.copy(
                    message = "Password harus diisi"
                )
                return
            }
        }

        viewModelScope.launch {
            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val result = repository.login(
                email.trim(),
                password
            )

            if (result.isSuccess) {
                state.value = state.value.copy(
                    loading = false,
                    loggedIn = true,
                    message = "Login berhasil"
                )
            } else {
                state.value = state.value.copy(
                    loading = false,
                    loggedIn = false,
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Login gagal. Periksa kembali email dan password."
                    )
                )
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String
    ) {
        when {
            username.isBlank() -> {
                state.value = state.value.copy(
                    message = "Username harus diisi"
                )
                return
            }

            username.trim().length < 3 -> {
                state.value = state.value.copy(
                    message = "Username minimal 3 karakter"
                )
                return
            }

            username.any { it.isWhitespace() } -> {
                state.value = state.value.copy(
                    message = "Username tidak boleh mengandung spasi"
                )
                return
            }

            email.isBlank() -> {
                state.value = state.value.copy(
                    message = "Email harus diisi"
                )
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches() -> {
                state.value = state.value.copy(
                    message = "Format email tidak valid"
                )
                return
            }

            password.isBlank() -> {
                state.value = state.value.copy(
                    message = "Password harus diisi"
                )
                return
            }

            password.length < 8 -> {
                state.value = state.value.copy(
                    message = "Password minimal 8 karakter"
                )
                return
            }
        }

        viewModelScope.launch {
            state.value = state.value.copy(
                loading = true,
                message = null
            )

            val result = repository.register(
                username.trim(),
                email.trim(),
                password
            )

            if (result.isSuccess) {
                state.value = state.value.copy(
                    loading = false,
                    message = "Registrasi berhasil. Silakan login."
                )
            } else {
                state.value = state.value.copy(
                    loading = false,
                    message = cleanErrorMessage(
                        result.exceptionOrNull()?.message,
                        "Registrasi gagal. Silakan coba lagi."
                    )
                )
            }
        }
    }

    fun logout() {
        repository.logout()

        state.value = AuthUiState(
            loggedIn = false
        )
    }

    fun clearMessage() {
        state.value = state.value.copy(
            message = null
        )
    }
}
