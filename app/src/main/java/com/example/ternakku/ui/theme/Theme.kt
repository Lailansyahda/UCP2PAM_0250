package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.ternakku.R

@Composable
fun TernakTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        primary = colorResource(R.color.maroon),
        onPrimary = colorResource(R.color.ivory),

        secondary = colorResource(R.color.terracotta),
        onSecondary = colorResource(R.color.ivory),

        background = colorResource(R.color.cream),
        onBackground = colorResource(R.color.brown),

        surface = colorResource(R.color.ivory),
        onSurface = colorResource(R.color.brown),

        error = colorResource(R.color.red_status)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
