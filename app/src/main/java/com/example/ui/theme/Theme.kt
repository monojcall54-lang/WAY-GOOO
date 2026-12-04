package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.core.session.ThemeMode

private val WayGoooLightColorScheme = lightColorScheme(
    primary = SaffronVermilion,
    onPrimary = PureIvory,
    primaryContainer = SaffronContainerLight,
    onPrimaryContainer = SaffronOnContainerLight,
    secondary = TealMeridian,
    onSecondary = PureIvory,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = TealOnContainerLight,
    tertiary = MidnightIndigo,
    onTertiary = PureIvory,
    tertiaryContainer = Color(0xFFDCE3F5),
    onTertiaryContainer = MidnightIndigo,
    background = WarmAlabaster,
    onBackground = InkPrimary,
    surface = PureIvory,
    onSurface = InkPrimary,
    surfaceVariant = SoftStone,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureIvory,
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = Color(0xFFF2F0EA),
    surfaceContainerHigh = SoftStone,
    surfaceContainerHighest = Color(0xFFE4E0D6),
    outline = StoneOutline,
    outlineVariant = Color(0xFFE5E2D9),
    error = SignalCrimsonLight,
    onError = PureIvory,
    errorContainer = SignalCrimsonContainerLight,
    onErrorContainer = Color(0xFF7A271A),
)

private val WayGoooDarkColorScheme = darkColorScheme(
    primary = SaffronBright,
    onPrimary = Color(0xFF2B0A00),
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = SaffronOnContainerDark,
    secondary = TealLuminous,
    onSecondary = Color(0xFF002722),
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = TealOnContainerDark,
    tertiary = Color(0xFF93B4FF),
    onTertiary = MidnightIndigo,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = Color(0xFFDCE6FF),
    background = DeepObsidian,
    onBackground = DarkOnSurface,
    surface = ElevatedSlate,
    onSurface = DarkOnSurface,
    surfaceVariant = SlateContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF050811),
    surfaceContainerLow = MidnightIndigo,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = SlateContainer,
    surfaceContainerHighest = Color(0xFF253559),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F2C4A),
    error = SignalCrimsonDark,
    onError = Color(0xFF4C0D0D),
    errorContainer = SignalCrimsonContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun WayGoooTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) WayGoooDarkColorScheme else WayGoooLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDarkTheme
            insetsController.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WayGoooTypography,
        shapes = WayGoooShapes,
        content = content,
    )
}
