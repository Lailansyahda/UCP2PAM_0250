
package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.ui.theme.Maroon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun dateToMillis(date: String?): Long? {
    if (date.isNullOrBlank()) return null

    return try {
        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        formatter.isLenient = false
        formatter.timeZone = TimeZone.getTimeZone("UTC")

        formatter.parse(date)?.time
    } catch (e: Exception) {
        null
    }
}

private fun millisToDate(millis: Long): String {
    val formatter = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    formatter.timeZone = TimeZone.getTimeZone("UTC")

    return formatter.format(Date(millis))
}

private fun formatHarga(value: String): String {
    val digits = value.filter { it.isDigit() }

    if (digits.isEmpty()) return ""

    return digits
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    existing: Hewan?,
    loading: Boolean,
    onSave: (String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var nama by remember(existing?.id) {
        mutableStateOf(existing?.nama.orEmpty())
    }

    var jenis by remember(existing?.id) {
        mutableStateOf(existing?.jenis.orEmpty())
    }

    var tanggal by remember(existing?.id) {
        mutableStateOf(existing?.tanggal_lahir.orEmpty())
    }

    var harga by remember(existing?.id) {
        mutableStateOf(
            existing?.harga?.toLong()?.let {
                formatHarga(it.toString())
            }.orEmpty()
        )
    }

    var status by remember(existing?.id) {
        mutableStateOf(existing?.status ?: "Tersedia")
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showStatusMenu by remember {
        mutableStateOf(false)
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = dateToMillis(tanggal)
    )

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
                text = if (existing == null) {
                    "Tambah Hewan"
                } else {
                    "Edit Hewan"
                },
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            TernakField(
                value = nama,
                onValueChange = { nama = it },
                label = "Nama Hewan"
            )

            TernakField(
                value = jenis,
                onValueChange = { jenis = it },
                label = "Jenis Hewan"
            )

            // TANGGAL LAHIR
            OutlinedTextField(
                value = tanggal,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Tanggal Lahir")
                },
                placeholder = {
                    Text("Pilih tanggal lahir")
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            showDatePicker = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Pilih tanggal lahir",
                            tint = Maroon
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = !loading
            )

            // HARGA
            OutlinedTextField(
                value = harga,
                onValueChange = {
                    harga = formatHarga(it)
                },
                label = {
                    Text("Harga (Rp)")
                },
                placeholder = {
                    Text("Masukkan harga hewan")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                enabled = !loading
            )

            // STATUS
            ExposedDropdownMenuBox(
                expanded = showStatusMenu,
                onExpandedChange = {
                    if (!loading) {
                        showStatusMenu = !showStatusMenu
                    }
                }
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text("Status")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = showStatusMenu
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !loading
                )

                ExposedDropdownMenu(
                    expanded = showStatusMenu,
                    onDismissRequest = {
                        showStatusMenu = false
                    }
                ) {
                    listOf("Tersedia", "Terjual").forEach { pilihan ->
                        DropdownMenuItem(
                            text = {
                                Text(pilihan)
                            },
                            onClick = {
                                status = pilihan
                                showStatusMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            TernakButton(
                text = if (loading) {
                    "Menyimpan..."
                } else {
                    "Simpan"
                },
                onClick = {
                    onSave(
                        nama,
                        jenis,
                        tanggal,
                        harga,
                        status
                    )
                },
                enabled = !loading
            )

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Maroon
                )
            }
        }
    }

    // POPUP KALENDER
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            tanggal = millisToDate(it)
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(
                        "Pilih",
                        color = Maroon
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        "Batal",
                        color = Maroon
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}
