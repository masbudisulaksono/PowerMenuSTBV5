package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class BaseThemePreset(
    val id: String,
    @StringRes val labelRes: Int,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val gradientEnd: Color,
) {
    OBSIDIAN(
        id = "obsidian",
        labelRes = R.string.theme_obsidian,
        background = Color(0xFF0A0E14),
        surface = Color(0xFF131A24),
        surfaceVariant = Color(0xFF1D2736),
        gradientEnd = Color(0xFF0F1824),
    ),
    MIDNIGHT(
        id = "midnight",
        labelRes = R.string.theme_midnight,
        background = Color(0xFF080D1D),
        surface = Color(0xFF111936),
        surfaceVariant = Color(0xFF1B274F),
        gradientEnd = Color(0xFF0D142E),
    ),
    GRAPHITE(
        id = "graphite",
        labelRes = R.string.theme_graphite,
        background = Color(0xFF121417),
        surface = Color(0xFF1C2026),
        surfaceVariant = Color(0xFF282E37),
        gradientEnd = Color(0xFF1A1E24),
    ),
    AMOLED(
        id = "amoled",
        labelRes = R.string.theme_amoled,
        background = Color(0xFF000000),
        surface = Color(0xFF0B0D10),
        surfaceVariant = Color(0xFF171B21),
        gradientEnd = Color(0xFF05070A),
    );

    companion object {
        fun fromId(id: String): BaseThemePreset =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN
    }
}

enum class AccentPreset(
    val id: String,
    @StringRes val labelRes: Int,
    val color: Color,
    val onColor: Color,
    val container: Color,
) {
    CYAN(
        id = "cyan",
        labelRes = R.string.accent_cyan,
        color = Color(0xFF00E5FF),
        onColor = Color(0xFF002026),
        container = Color(0xFF003B45),
    ),
    EMERALD(
        id = "emerald",
        labelRes = R.string.accent_emerald,
        color = Color(0xFF00E676),
        onColor = Color(0xFF002110),
        container = Color(0xFF00391C),
    ),
    AMBER(
        id = "amber",
        labelRes = R.string.accent_amber,
        color = Color(0xFFFFB300),
        onColor = Color(0xFF261700),
        container = Color(0xFF422C00),
    ),
    CRIMSON(
        id = "crimson",
        labelRes = R.string.accent_crimson,
        color = Color(0xFFFF5252),
        onColor = Color(0xFF2B0004),
        container = Color(0xFF4E0D14),
    ),
    VIOLET(
        id = "violet",
        labelRes = R.string.accent_violet,
        color = Color(0xFFB388FF),
        onColor = Color(0xFF1C004D),
        container = Color(0xFF331B5E),
    ),
    GLACIER(
        id = "glacier",
        labelRes = R.string.accent_glacier,
        color = Color(0xFF40C4FF),
        onColor = Color(0xFF001E2E),
        container = Color(0xFF003652),
    );

    companion object {
        fun fromId(id: String): AccentPreset =
            entries.firstOrNull { it.id == id } ?: CYAN
    }
}

enum class BackgroundPreset(
    val id: String,
    @StringRes val labelRes: Int,
    @DrawableRes val drawableRes: Int? = null,
) {
    NONE(
        id = "none",
        labelRes = R.string.bg_preset_none,
        drawableRes = null,
    ),
    CYBER_HORIZON(
        id = "cyber_horizon",
        labelRes = R.string.bg_preset_cyber,
        drawableRes = R.drawable.img_bg_cyber_horizon_1798450711687,
    ),
    MIDNIGHT_AURORA(
        id = "midnight_aurora",
        labelRes = R.string.bg_preset_aurora,
        drawableRes = R.drawable.img_bg_midnight_aurora_1798450713774,
    ),
    EMBER_PRISM(
        id = "ember_prism",
        labelRes = R.string.bg_preset_ember,
        drawableRes = R.drawable.img_bg_ember_prism_1798450713294,
    ),
    NEBULA_SLATE(
        id = "nebula_slate",
        labelRes = R.string.bg_preset_nebula,
        drawableRes = R.drawable.img_bg_nebula_slate_1798450730192,
    ),
    CUSTOM(
        id = "custom",
        labelRes = R.string.bg_preset_custom,
        drawableRes = null,
    );

    companion object {
        fun fromId(id: String): BackgroundPreset =
            entries.firstOrNull { it.id == id } ?: CYBER_HORIZON
    }
}

data class PowerMenuSettings(
    val baseThemeId: String = BaseThemePreset.OBSIDIAN.id,
    val accentColorId: String = AccentPreset.CYAN.id,
    val backgroundPresetId: String = BackgroundPreset.CYBER_HORIZON.id,
    val customBackgroundPath: String? = null,
    val cardOpacity: Float = 0.62f,
    val bgDimAlpha: Float = 0.34f,
    val hiddenActionIds: Set<String> = emptySet(),
    val confirmBeforeAction: Boolean = true,
    val showCommandPreview: Boolean = true,
    val showClockHeader: Boolean = true,
) {
    val baseTheme: BaseThemePreset get() = BaseThemePreset.fromId(baseThemeId)
    val accentPreset: AccentPreset get() = AccentPreset.fromId(accentColorId)
    val backgroundPreset: BackgroundPreset get() = BackgroundPreset.fromId(backgroundPresetId)
    val visibleActions: List<PowerAction>
        get() = PowerAction.entries.filterNot { it.id in hiddenActionIds }
}
