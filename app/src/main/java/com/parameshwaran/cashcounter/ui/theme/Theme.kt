package com.parameshwaran.cashcounter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CC {
    val Navy = Color(0xFF1E1B4B)
    val Purple = Color(0xFF6D28D9)
    val PurpleLight = Color(0xFF7C3AED)
    val Violet = Color(0xFF8B5CF6)
    val Blue = Color(0xFF2563EB)
    val FieldBg = Color(0xFFF5F3FF)
    val FieldBorder = Color(0xFFD9D3F5)
    val CardBg = Color(0xFFFFFFFF)
    val CardTint = Color(0xFFE8ECFA)
    val Muted = Color(0xFF4B5563)
    val Divider = Color(0xFFE5E7EB)
    val GreenDark = Color(0xFF15803D)
    val Green = Color(0xFF16A34A)
    val GreenIcon = Color(0xFF22C55E)
    val GreenPill = Color(0xFFDCFCE7)
    val Yellow = Color(0xFFFDE047)
    val BgTop = Color(0xFFCFE4FA)
    val BgBottom = Color(0xFFE6EFFC)
}

@Composable
fun CashCounterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = CC.Purple,
            onPrimary = Color.White,
            secondary = CC.Blue,
            background = CC.BgBottom,
            surface = Color.White,
            onSurface = CC.Navy,
        ),
        content = content,
    )
}
