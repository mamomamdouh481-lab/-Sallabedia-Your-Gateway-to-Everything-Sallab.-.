package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SallabTeal,
    onPrimary = PureWhite,
    primaryContainer = SallabTealSoft,
    onPrimaryContainer = SallabTealDark,
    secondary = SallabTealDark,
    onSecondary = PureWhite,
    secondaryContainer = SallabTealTint,
    onSecondaryContainer = SallabTealDeep,
    tertiary = FavoriteGold,
    onTertiary = PureWhite,
    tertiaryContainer = FavoriteGoldSoft,
    onTertiaryContainer = Color(0xFF593D0D),
    background = PorcelainBg,
    onBackground = SlateText,
    surface = PureWhite,
    onSurface = SlateText,
    surfaceVariant = SallabTealSoft,
    onSurfaceVariant = MutedText,
    outline = CardBorder,
    outlineVariant = InputBorder,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = SallabTealTint,
    secondary = SallabTealTint,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkText,
    tertiary = FavoriteGold,
    onTertiary = Color(0xFF2B1C00),
    tertiaryContainer = Color(0xFF47330E),
    onTertiaryContainer = FavoriteGoldSoft,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
)

val SallabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SallabCatalogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SallabTypography,
            shapes = SallabShapes,
            content = content,
        )
    }
}
