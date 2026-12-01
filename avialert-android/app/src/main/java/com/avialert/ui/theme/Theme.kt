package com.avialert.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AzulPrimario = Color(0xFF1F3B57)
private val CoralAcento = Color(0xFFC0392B)

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    tertiary = Color(0xFFBA7517),
    error = CoralAcento
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF85B7EB),
    tertiary = Color(0xFFEF9F27),
    error = Color(0xFFF09595)
)

@Composable
fun AviAlertTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro
    MaterialTheme(colorScheme = colorScheme, content = content)
}
