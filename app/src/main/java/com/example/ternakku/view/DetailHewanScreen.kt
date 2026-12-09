
package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.theme.Maroon
import com.example.ternakku.viewmodel.HewanUiState

@Composable
fun DetailHewanScreen(
    state: HewanUiState,
    onLoad: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        onLoad()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "Detail Hewan",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(44.dp)
                    .clickable {
                        onBack()
                    },
                shape = RoundedCornerShape(14.dp),
                color = Maroon
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Maroon
                )
            }
        }

        state.selected?.let { hewan ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    HorizontalDivider()

                    Text("Jenis Hewan: ${hewan.jenis}")

                    Text(
                        "Tanggal Lahir: ${hewan.tanggal_lahir ?: "-"}"
                    )

                    Text(
                        "Harga: ${formatRupiah(hewan.harga)}"
                    )

                    Text("Status: ${hewan.status}")

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    TernakButton(
                        text = "Edit Data Hewan",
                        onClick = onEdit
                    )
                }
            }
        }
    }
}
