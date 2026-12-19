package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val paidBg: Color,
    val paidFg: Color,
    val unpaidBg: Color,
    val unpaidFg: Color,
    val avatarPalette: List<Pair<Color, Color>>,
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        paidBg = PaidBgLight,
        paidFg = PaidFgLight,
        unpaidBg = UnpaidBgLight,
        unpaidFg = UnpaidFgLight,
        avatarPalette = AvatarPaletteLight,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = UnpaidFgLight,
    onSecondary = Color.White,
    secondaryContainer = UnpaidBgLight,
    onSecondaryContainer = UnpaidFgLight,
    tertiary = PaidFgLight,
    onTertiary = Color.White,
    tertiaryContainer = PaidBgLight,
    onTertiaryContainer = PaidFgLight,
    background = PaperBackgroundLight,
    onBackground = InkPrimaryLight,
    surface = PaperSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = PaperSurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = PaperOutlineLight,
    outlineVariant = PaperOutlineVariantLight,
    error = ErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = EmeraldDarkOnContainer,
    secondary = UnpaidFgDark,
    onSecondary = Color(0xFF281A03),
    secondaryContainer = UnpaidBgDark,
    onSecondaryContainer = UnpaidFgDark,
    tertiary = PaidFgDark,
    onTertiary = Color(0xFF003828),
    tertiaryContainer = PaidBgDark,
    onTertiaryContainer = PaidFgDark,
    background = SlateBackgroundDark,
    onBackground = InkPrimaryDark,
    surface = SlateSurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = SlateOutlineDark,
    outlineVariant = SlateOutlineVariantDark,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private val SplitlyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SplitlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        SemanticColors(
            paidBg = PaidBgDark,
            paidFg = PaidFgDark,
            unpaidBg = UnpaidBgDark,
            unpaidFg = UnpaidFgDark,
            avatarPalette = AvatarPaletteDark,
        )
    } else {
        SemanticColors(
            paidBg = PaidBgLight,
            paidFg = PaidFgLight,
            unpaidBg = UnpaidBgLight,
            unpaidFg = UnpaidFgLight,
            avatarPalette = AvatarPaletteLight,
        )
    }

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = SplitlyShapes,
            content = content,
        )
    }
}
