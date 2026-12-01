package com.yo.heartcards.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.yo.heartcards.model.CardFontStyle

val YoPinkPrimary = Color(0xFFE91E63)
val YoSoftRed = Color(0xFFFF4D6D)
val YoBlushBg = Color(0xFFFFF5F7)
val YoCardWhite = Color(0xFFFFFFFF)
val YoDarkWine = Color(0xFF3A1220)
val YoLightPinkPill = Color(0xFFFFE0EA)

private val YoColorScheme = lightColorScheme(
    primary = YoPinkPrimary,
    onPrimary = Color.White,
    secondary = YoSoftRed,
    background = YoBlushBg,
    surface = YoCardWhite,
    onBackground = YoDarkWine,
    onSurface = YoDarkWine
)

@Composable
fun YOHeartTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = YoColorScheme, content = content)
}

fun CardFontStyle.toComposeFontFamily(): FontFamily = when (this) {
    CardFontStyle.ROMANTIC_SCRIPT -> FontFamily.Cursive
    CardFontStyle.CLASSIC_SERIF -> FontFamily.Serif
    CardFontStyle.CUTE_ROUNDED -> FontFamily.SansSerif
}
