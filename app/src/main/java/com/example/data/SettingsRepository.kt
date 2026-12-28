package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.powerMenuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "power_menu_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val BASE_THEME = stringPreferencesKey("base_theme_id")
        val ACCENT_COLOR = stringPreferencesKey("accent_color_id")
        val BG_PRESET = stringPreferencesKey("bg_preset_id")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CARD_OPACITY = floatPreferencesKey("card_opacity")
        val BG_DIM_ALPHA = floatPreferencesKey("bg_dim_alpha")
        val HIDDEN_ACTIONS = stringSetPreferencesKey("hidden_action_ids")
        val CONFIRM_BEFORE = booleanPreferencesKey("confirm_before_action")
        val SHOW_COMMANDS = booleanPreferencesKey("show_command_preview")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock_header")
    }

    val settingsFlow: Flow<PowerMenuSettings> = context.powerMenuDataStore.data.map { prefs ->
        val customPath = prefs[Keys.CUSTOM_BG_PATH]?.takeIf { it.isNotBlank() && File(it).exists() }
        val rawPreset = prefs[Keys.BG_PRESET] ?: BackgroundPreset.CYBER_HORIZON.id
        val resolvedPreset = if (rawPreset == BackgroundPreset.CUSTOM.id && customPath == null) {
            BackgroundPreset.CYBER_HORIZON.id
        } else {
            rawPreset
        }

        PowerMenuSettings(
            baseThemeId = prefs[Keys.BASE_THEME] ?: BaseThemePreset.OBSIDIAN.id,
            accentColorId = prefs[Keys.ACCENT_COLOR] ?: AccentPreset.CYAN.id,
            backgroundPresetId = resolvedPreset,
            customBackgroundPath = customPath,
            cardOpacity = (prefs[Keys.CARD_OPACITY] ?: 0.62f).coerceIn(0.20f, 0.95f),
            bgDimAlpha = (prefs[Keys.BG_DIM_ALPHA] ?: 0.34f).coerceIn(0.05f, 0.85f),
            hiddenActionIds = prefs[Keys.HIDDEN_ACTIONS] ?: emptySet(),
            confirmBeforeAction = prefs[Keys.CONFIRM_BEFORE] ?: true,
            showCommandPreview = prefs[Keys.SHOW_COMMANDS] ?: true,
            showClockHeader = prefs[Keys.SHOW_CLOCK] ?: true,
        )
    }

    suspend fun setBaseTheme(themeId: String) {
        context.powerMenuDataStore.edit { it[Keys.BASE_THEME] = themeId }
    }

    suspend fun setAccentColor(accentId: String) {
        context.powerMenuDataStore.edit { it[Keys.ACCENT_COLOR] = accentId }
    }

    suspend fun setBackgroundPreset(presetId: String) {
        context.powerMenuDataStore.edit { it[Keys.BG_PRESET] = presetId }
    }

    suspend fun setCardOpacity(opacity: Float) {
        context.powerMenuDataStore.edit { it[Keys.CARD_OPACITY] = opacity.coerceIn(0.20f, 0.95f) }
    }

    suspend fun setBgDimAlpha(alpha: Float) {
        context.powerMenuDataStore.edit { it[Keys.BG_DIM_ALPHA] = alpha.coerceIn(0.05f, 0.85f) }
    }

    suspend fun setActionVisible(actionId: String, visible: Boolean) {
        context.powerMenuDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_ACTIONS] ?: emptySet()).toMutableSet()
            if (visible) {
                current.remove(actionId)
            } else {
                current.add(actionId)
            }
            prefs[Keys.HIDDEN_ACTIONS] = current
        }
    }

    suspend fun setHiddenActions(hiddenIds: Set<String>) {
        context.powerMenuDataStore.edit { it[Keys.HIDDEN_ACTIONS] = hiddenIds }
    }

    suspend fun setConfirmBeforeAction(enabled: Boolean) {
        context.powerMenuDataStore.edit { it[Keys.CONFIRM_BEFORE] = enabled }
    }

    suspend fun setShowCommandPreview(enabled: Boolean) {
        context.powerMenuDataStore.edit { it[Keys.SHOW_COMMANDS] = enabled }
    }

    suspend fun setShowClockHeader(enabled: Boolean) {
        context.powerMenuDataStore.edit { it[Keys.SHOW_CLOCK] = enabled }
    }

    suspend fun saveCustomBackground(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "backgrounds").apply { mkdirs() }
            // Use timestamped filename so Coil invalidates cache cleanly on replacement.
            dir.listFiles()?.forEach { it.delete() }
            val destFile = File(dir, "custom_bg_${System.currentTimeMillis()}.jpg")

            val input = context.contentResolver.openInputStream(uri)
                ?: error("Tidak dapat membaca file gambar yang dipilih.")
            input.use { src ->
                destFile.outputStream().use { dst ->
                    src.copyTo(dst)
                }
            }
            context.powerMenuDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_BG_PATH] = destFile.absolutePath
                prefs[Keys.BG_PRESET] = BackgroundPreset.CUSTOM.id
            }
            destFile.absolutePath
        }
    }

    suspend fun removeCustomBackground() {
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "backgrounds")
            dir.listFiles()?.forEach { it.delete() }
        }
        context.powerMenuDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_BG_PATH)
            if (prefs[Keys.BG_PRESET] == BackgroundPreset.CUSTOM.id) {
                prefs[Keys.BG_PRESET] = BackgroundPreset.CYBER_HORIZON.id
            }
        }
    }

    suspend fun resetDefaults() {
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "backgrounds")
            dir.listFiles()?.forEach { it.delete() }
        }
        context.powerMenuDataStore.edit { it.clear() }
    }
}
