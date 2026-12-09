
package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.AuthUiState

private val LoginMaroon = androidx.compose.ui.graphics.Color(0xFF762E40)
private val LoginBrown = androidx.compose.ui.graphics.Color(0xFF795548)

@Composable
fun LoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TernakKU",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = LoginMaroon
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selamat Datang!",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LoginBrown
        )

        Text(
            text = "Silakan masuk ke akun Anda",
            style = MaterialTheme.typography.bodyMedium,
            color = LoginBrown
        )

        Spacer(modifier = Modifier.height(32.dp))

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

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            placeholder = { Text("Masukkan password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp),
            enabled = !state.loading
        )

        Spacer(modifier = Modifier.height(24.dp))

        TernakButton(
            text = if (state.loading) "Memproses..." else "Masuk",
            onClick = {
                onLogin(email, password)
            },
            enabled = !state.loading
        )

        if (state.loading) {
            Spacer(modifier = Modifier.height(16.dp))

            CircularProgressIndicator(
                color = LoginMaroon
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Belum punya akun? ",
                color = LoginBrown
            )

            TextButton(
                onClick = onRegisterClick,
                enabled = !state.loading
            ) {
                Text(
                    text = "Daftar",
                    color = LoginMaroon,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
