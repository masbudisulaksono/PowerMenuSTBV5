package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentPreset
import com.example.data.BaseThemePreset
import com.example.data.PowerMenuSettings

@Immutable
data class PowerMenuThemeExtras(
    val gradientEnd: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val cardOpacity: Float,
    val bgDimAlpha: Float,
    val accentPreset: AccentPreset,
    val baseThemePreset: BaseThemePreset,
)

val LocalPowerMenuExtras = staticCompositionLocalOf {
    PowerMenuThemeExtras(
        gradientEnd = BaseThemePreset.OBSIDIAN.gradientEnd,
        glassSurface = BaseThemePreset.OBSIDIAN.surface,
        glassSurfaceElevated = BaseThemePreset.OBSIDIAN.surfaceVariant,
        cardOpacity = 0.62f,
        bgDimAlpha = 0.34f,
        accentPreset = AccentPreset.CYAN,
        baseThemePreset = BaseThemePreset.OBSIDIAN,
    )
}

private val PowerMenuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PowerMenuTheme(
    settings: PowerMenuSettings = PowerMenuSettings(),
    content: @Composable () -> Unit,
) {
    val base = settings.baseTheme
    val accent = settings.accentPreset

    val colorScheme = darkColorScheme(
        primary = accent.color,
        onPrimary = accent.onColor,
        primaryContainer = accent.container,
        onPrimaryContainer = InkPrimary,
        secondary = accent.color.copy(alpha = 0.85f),
        onSecondary = accent.onColor,
        secondaryContainer = base.surfaceVariant,
        onSecondaryContainer = InkPrimary,
        tertiary = InfoBlue,
        onTertiary = Color(0xFF001E2E),
        background = base.background,
        onBackground = InkPrimary,
        surface = base.surface,
        onSurface = InkPrimary,
        surfaceVariant = base.surfaceVariant,
        onSurfaceVariant = InkSecondary,
        outline = GlassStrokeLight,
        outlineVariant = GlassStrokeSubtle,
        error = DangerRed,
        onError = Color(0xFF2B0004),
        errorContainer = DangerRedContainer,
        onErrorContainer = InkPrimary,
    )

    val extras = PowerMenuThemeExtras(
        gradientEnd = base.gradientEnd,
        glassSurface = base.surface.copy(alpha = settings.cardOpacity),
        glassSurfaceElevated = base.surfaceVariant.copy(
            alpha = (settings.cardOpacity + 0.14f).coerceAtMost(0.96f)
        ),
        cardOpacity = settings.cardOpacity,
        bgDimAlpha = settings.bgDimAlpha,
        accentPreset = accent,
        baseThemePreset = base,
    )

    CompositionLocalProvider(LocalPowerMenuExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PowerMenuTypography,
            shapes = PowerMenuShapes,
            content = content,
        )
    }
}
