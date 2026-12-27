package com.rieckenlabs.dailyscripture.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import com.rieckenlabs.dailyscripture.data.Tradition

val Cream = Color(0xFFF6F1E7)
val Ink = Color(0xFF1C1A16)
val Muted = Color(0xFF6B6458)
val Card = Color(0xFFFFFCF7)
val BibleBlue = Color(0xFF3D6FBF)
val QuranTeal = Color(0xFF2A8F86)
val TanakhGold = Color(0xFFC9842A)
val Navy = Color(0xFF1B2140)

fun traditionColor(tradition: Tradition): Color = when (tradition) {
    Tradition.BIBLE -> BibleBlue
    Tradition.QURAN -> QuranTeal
    Tradition.TANAKH -> TanakhGold
}

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    secondary = BibleBlue,
    tertiary = TanakhGold,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8D7A8),
    onPrimary = Color(0xFF1B2140),
    background = Color(0xFF12141C),
    onBackground = Color(0xFFF3EEE4),
    surface = Color(0xFF1C2030),
    onSurface = Color(0xFFF3EEE4),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 28.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
    ),
)

@Composable
fun DailyScriptureTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
