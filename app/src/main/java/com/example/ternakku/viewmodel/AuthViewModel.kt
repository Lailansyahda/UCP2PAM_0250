package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val loggedIn: Boolean = false,
    val message: String? = null
)

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = AuthRepository(application)

    var state = mutableStateOf(
        AuthUiState(
            loggedIn = repository.hasToken()
        )
    )
        private set

    fun login(email: String, password: String) {

        if (email.isBlank() || password.isBlank()) {
            state.value = state.value.copy(
                message = "Email dan password wajib diisi"
            )
            return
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

            state.value = if (result.isSuccess) {
                AuthUiState(
                    loggedIn = true,
                    message = "Login berhasil"
                )
            } else {
                AuthUiState(
                    message = result.exceptionOrNull()?.message
                        ?: "Login gagal"
                )
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String
    ) {

        if (
            username.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            state.value = state.value.copy(
                message = "Semua kolom wajib diisi"
            )
            return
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

            state.value = if (result.isSuccess) {
                AuthUiState(
                    message = result.getOrNull()
                        ?: "Registrasi berhasil"
                )
            } else {
                AuthUiState(
                    message = result.exceptionOrNull()?.message
                        ?: "Registrasi gagal"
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
