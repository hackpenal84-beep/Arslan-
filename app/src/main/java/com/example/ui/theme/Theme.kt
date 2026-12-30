package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorBorderSubtle = androidx.compose.ui.graphics.Color(0xFFEEE9DE)

private val ArlLightColorScheme = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = BrightGold,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = DeepGold,
    secondary = ImperialGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = SoftCream,
    onSecondaryContainer = ObsidianInk,
    tertiary = EmeraldVerified,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldVerified,
    background = AlabasterWhite,
    onBackground = ObsidianInk,
    surface = PureWhite,
    onSurface = ObsidianInk,
    surfaceVariant = SoftCream,
    onSurfaceVariant = NeutralMutedLight,
    outline = WarmBorderLight,
    outlineVariant = ColorBorderSubtle,
    error = CrimsonDiscount,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonDiscount
)

private val ArlDarkColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = BrightGold,
    secondary = ImperialGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldVerified,
    onTertiary = PureWhite,
    tertiaryContainer = ObsidianElevated,
    onTertiaryContainer = BrightGold,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = ObsidianCharcoal,
    onSurface = PureWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = NeutralMutedDark,
    outline = WarmBorderDark,
    outlineVariant = WarmBorderDark,
    error = CrimsonDiscount,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonDiscount
)

val ArlShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArlMartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ArlDarkColorScheme else ArlLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ArlTypography,
        shapes = ArlShapes,
        content = content
    )
}
