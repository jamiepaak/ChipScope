package com.qualcomm.chipscope.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Material3 다크 테마. 항상 dark colorScheme 적용.
 */
private val ChipDarkColors = darkColorScheme(
    primary = ChipColors.QcBlue,
    onPrimary = ChipColors.TextPrimary,
    secondary = ChipColors.QcCyan,
    onSecondary = ChipColors.Background,
    tertiary = ChipColors.QcViolet,
    background = ChipColors.Background,
    onBackground = ChipColors.TextPrimary,
    surface = ChipColors.Surface,
    onSurface = ChipColors.TextPrimary,
    surfaceVariant = ChipColors.SurfaceAlt,
    onSurfaceVariant = ChipColors.TextSecondary,
    outline = ChipColors.Border,
    error = ChipColors.QcRed
)

private val ChipTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold, fontSize = 22.sp
    ),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal, fontSize = 11.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal, fontSize = 10.sp)
)

@Composable
fun ChipScopeTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChipDarkColors,
        typography = ChipTypography,
        content = content
    )
}
