package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.theme.Maroon

@Composable
fun DashboardScreen(
    onOpenData: () -> Unit,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        // Ikon Logout di pojok kanan atas
        IconButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "Logout",
                tint = Maroon,
                modifier = Modifier.size(28.dp)
            )
        }

        // Konten Dashboard
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Dashboard TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                color = Maroon
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Selamat datang! Kelola data ternakmu di sini.")

            Spacer(modifier = Modifier.height(28.dp))

            TernakButton(
                text = "Kelola Data Hewan",
                onClick = onOpenData
            )
        }
    }
}
