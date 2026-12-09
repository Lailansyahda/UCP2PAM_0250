
package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ternakku.viewmodel.AuthUiState
import kotlinx.coroutines.launch

private val RegisterMaroon = Color(0xFF762E40)
private val RegisterBrown = Color(0xFF795548)

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Buat Akun",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = RegisterMaroon
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Daftar untuk mulai menggunakan TernakKU",
                style = MaterialTheme.typography.bodyMedium,
                color = RegisterBrown
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Username") },
                placeholder = { Text("Masukkan username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                enabled = !state.loading
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                placeholder = { Text("Masukkan email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                enabled = !state.loading
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                placeholder = { Text("Minimal 8 karakter") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                enabled = !state.loading
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Konfirmasi Password") },
                placeholder = { Text("Ulangi password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                enabled = !state.loading
            )

            Spacer(modifier = Modifier.height(24.dp))

            TernakButton(
                text = if (state.loading) "Memproses..." else "Daftar",
                onClick = {
                    when {
                        username.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Username harus diisi"
                                )
                            }
                        }

                        email.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Email harus diisi"
                                )
                            }
                        }

                        password.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Password harus diisi"
                                )
                            }
                        }

                        confirmPassword.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Konfirmasi password harus diisi"
                                )
                            }
                        }

                        password != confirmPassword -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Password dan konfirmasi password tidak sama"
                                )
                            }
                        }

                        else -> {
                            onRegister(
                                username.trim(),
                                email.trim(),
                                password
                            )
                        }
                    }
                },
                enabled = !state.loading
            )

            if (state.loading) {
                Spacer(modifier = Modifier.height(16.dp))

                CircularProgressIndicator(
                    color = RegisterMaroon
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onBack,
                enabled = !state.loading
            ) {
                Text(
                    text = "Kembali ke Login",
                    color = RegisterMaroon,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .zIndex(1f)
        ) { snackbarData ->
            Snackbar(
                snackbarData = snackbarData,
                containerColor = RegisterMaroon,
                contentColor = Color.White
            )
        }
    }
}
