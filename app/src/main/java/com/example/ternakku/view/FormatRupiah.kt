package com.example.ternakku.view

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatRupiah(harga: Double): String {
    val symbols = DecimalFormatSymbols(
        Locale("id", "ID")
    )

    val formatter = DecimalFormat(
        "#,##0",
        symbols
    )

    return "Rp ${formatter.format(harga)}"
}
