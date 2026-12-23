package uz.sozlab.vocab.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = BentoBluePrimary,
    onPrimary = BentoOnPrimary,
    primaryContainer = BentoBlueContainer,
    onPrimaryContainer = BentoOnBlueContainer,
    secondary = BentoGoldAccent,
    onSecondary = BentoOnAccent,
    secondaryContainer = BentoGoldContainer,
    onSecondaryContainer = BentoOnGoldContainer,
    tertiary = BentoEmerald,
    onTertiary = BentoOnAccent,
    tertiaryContainer = BentoEmeraldContainer,
    onTertiaryContainer = BentoOnEmeraldContainer,
    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineStrong
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkBlueContainer,
    onPrimaryContainer = DarkOnBlueContainer,
    secondary = DarkGoldAccent,
    onSecondary = DarkOnAccent,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkEmerald,
    onTertiary = DarkOnAccent,
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = DarkOnEmeraldContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineStrong
)

data class BentoTokens(
    val isDark: Boolean,
    val surfaceAlt: Color,
    val border: Color,
    val borderLip: Color,
    val primaryDark: Color,
    val accentDark: Color,
    val emerald: Color,
    val emeraldDark: Color,
    val navBg: Color
)

@Composable
fun bentoTokens(): BentoTokens {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        BentoTokens(
            isDark = true,
            surfaceAlt = DarkSurfaceSubtle,
            border = DarkOutline,
            borderLip = DarkOutlineStrong,
            primaryDark = DarkBluePrimaryDark,
            accentDark = DarkGoldAccentDark,
            emerald = DarkEmerald,
            emeraldDark = BentoEmeraldDark,
            navBg = Color(0xFF0E192E)
        )
    } else {
        BentoTokens(
            isDark = false,
            surfaceAlt = LightSurfaceSubtle,
            border = LightOutline,
            borderLip = LightOutlineStrong,
            primaryDark = BentoBluePrimaryDark,
            accentDark = BentoGoldAccentDark,
            emerald = BentoEmerald,
            emeraldDark = BentoEmeraldDark,
            navBg = Color(0xFFFFFFFF)
        )
    }
}

@Composable
fun SozLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SozLabTypography,
        content = content
    )
}
