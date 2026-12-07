package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ternakku.ui.theme.Maroon
import com.example.ternakku.viewmodel.HewanUiState

@Composable
fun HewanScreen(
    state: HewanUiState,
    onLoad: () -> Unit,
    onAdd: () -> Unit,
    onDetail: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onBack: () -> Unit
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var selectedId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedName by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        onLoad()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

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
                    text = "Data Hewan",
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

            // DAFTAR HEWAN
            if (state.loading && state.items.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Maroon
                    )
                }

            } else if (state.items.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada data hewan")
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 8.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = state.items,
                        key = { it.id }
                    ) { hewan ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDetail(hewan.id)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {

                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text("Jenis: ${hewan.jenis}")

                                Text(
                                    "Harga: ${formatRupiah(hewan.harga)}"
                                )

                                Text("Status: ${hewan.status}")

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                // TOMBOL HAPUS
                                Button(
                                    onClick = {
                                        selectedId = hewan.id
                                        selectedName = hewan.nama
                                        showDeleteDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Maroon,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )

                                    Spacer(
                                        modifier = Modifier.width(6.dp)
                                    )

                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }

        // TOMBOL TAMBAH
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            shape = CircleShape,
            containerColor = Maroon,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah Hewan"
            )
        }
    }

    // POPUP KONFIRMASI HAPUS
    if (showDeleteDialog) {

        Dialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedId = null
            }
        ) {

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus data",
                        tint = Maroon,
                        modifier = Modifier.size(42.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Hapus Data Hewan?",
                        style = MaterialTheme.typography.titleLarge,
                        color = Maroon
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Apakah data $selectedName ingin dihapus?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        OutlinedButton(
                            onClick = {
                                showDeleteDialog = false
                                selectedId = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Maroon
                            )
                        ) {
                            Text("Tidak")
                        }

                        Button(
                            onClick = {
                                selectedId?.let { id ->
                                    onDelete(id)
                                }

                                showDeleteDialog = false
                                selectedId = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Maroon,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Ya, Hapus")
                        }
                    }
                }
            }
        }
    }
}
