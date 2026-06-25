package com.familyfinance.app.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** Конвертация хранимого ARGB-Long в [Color] и обратно. */
fun Long.toColor(): Color = Color(this)

fun Color.toArgbLong(): Long = this.toArgb().toLong() and 0xFFFFFFFFL

/** Палитра для выбора цвета категорий, целей и членов семьи. */
val ColorPalette: List<Long> = listOf(
    0xFF43A047, 0xFF2E7D32, 0xFF00897B, 0xFF00ACC1, 0xFF1E88E5,
    0xFF1565C0, 0xFF3949AB, 0xFF5E35B1, 0xFF8E24AA, 0xFFD81B60,
    0xFFC2185B, 0xFFE53935, 0xFFFB8C00, 0xFFF4511E, 0xFF6D4C41,
    0xFF757575, 0xFF546E7A, 0xFFF06292
)
