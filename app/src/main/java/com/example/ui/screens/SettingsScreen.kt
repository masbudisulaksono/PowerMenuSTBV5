package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccentPreset
import com.example.data.BackgroundPreset
import com.example.data.BaseThemePreset
import com.example.data.PowerAction
import com.example.data.PowerMenuSettings
import com.example.data.RootStatus
import com.example.ui.PowerMenuUiState
import com.example.ui.components.PowerActionCard
import com.example.ui.components.toneColor
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassStrokeLight
import com.example.ui.theme.GlassStrokeSubtle
import com.example.ui.theme.LocalPowerMenuExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: PowerMenuUiState,
    onBack: () -> Unit,
    onBaseThemeChange: (String) -> Unit,
    onAccentColorChange: (String) -> Unit,
    onBackgroundPresetChange: (String) -> Unit,
    onPickCustomBackground: (Uri) -> Unit,
    onRemoveCustomBackground: () -> Unit,
    onCardOpacityChange: (Float) -> Unit,
    onBgDimAlphaChange: (Float) -> Unit,
    onActionVisibleChange: (String, Boolean) -> Unit,
    onShowAllActions: () -> Unit,
    onApplyMinimalActions: () -> Unit,
    onConfirmBeforeActionChange: (Boolean) -> Unit,
    onShowCommandPreviewChange: (Boolean) -> Unit,
    onShowClockHeaderChange: (Boolean) -> Unit,
    onRefreshRoot: () -> Unit,
    onRequestReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onDismissReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val settings = uiState.settings
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickCustomBackground(uri)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top Bar
            SettingsTopBar(onBack = onBack)

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Live Preview Card
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Tune,
                        title = stringResource(R.string.settings_section_preview),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            PowerActionCard(
                                action = PowerAction.RECOVERY,
                                showCommand = settings.showCommandPreview,
                                isExecuting = false,
                                enabled = false,
                                onClick = {},
                                modifier = Modifier.weight(1f),
                            )
                            PowerActionCard(
                                action = PowerAction.FASTBOOT,
                                showCommand = settings.showCommandPreview,
                                isExecuting = false,
                                enabled = false,
                                onClick = {},
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // 2. Background Image & Presets
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Wallpaper,
                        title = stringResource(R.string.settings_section_background),
                    ) {
                        BackgroundPresetGallery(
                            settings = settings,
                            onSelectPreset = onBackgroundPresetChange,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_gallery_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.settings_pick_gallery),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            if (!settings.customBackgroundPath.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = onRemoveCustomBackground,
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                                    modifier = Modifier.testTag("remove_custom_bg_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = DangerRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.settings_remove_custom_bg),
                                        color = DangerRed,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LabeledSliderRow(
                            label = stringResource(R.string.settings_bg_dim_label),
                            value = settings.bgDimAlpha,
                            valueRange = 0.05f..0.85f,
                            percentLabel = "${(settings.bgDimAlpha * 100).roundToInt()}%",
                            onValueChange = onBgDimAlphaChange,
                            testTag = "bg_dim_slider",
                        )
                    }
                }

                // 3. Theme Colors, Accent Color & Card Transparency
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.settings_section_theme),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_base_theme_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(BaseThemePreset.entries, key = { it.id }) { preset ->
                                val selected = settings.baseThemeId == preset.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onBaseThemeChange(preset.id) },
                                    label = { Text(stringResource(preset.labelRes)) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(preset.background)
                                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    modifier = Modifier.testTag("base_theme_${preset.id}"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(R.string.settings_accent_color_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(AccentPreset.entries, key = { it.id }) { accent ->
                                val selected = settings.accentColorId == accent.id
                                AccentSwatchButton(
                                    accent = accent,
                                    selected = selected,
                                    onClick = { onAccentColorChange(accent.id) },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LabeledSliderRow(
                            label = stringResource(R.string.settings_card_opacity_label),
                            value = settings.cardOpacity,
                            valueRange = 0.20f..0.95f,
                            percentLabel = "${(settings.cardOpacity * 100).roundToInt()}%",
                            onValueChange = onCardOpacityChange,
                            testTag = "card_opacity_slider",
                        )
                    }
                }

                // 4. Menu Visibility (Show / Hide Actions)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Visibility,
                        title = stringResource(R.string.settings_section_visibility),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${settings.visibleActions.size}/${PowerAction.entries.size} menu tampil",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = onShowAllActions,
                                    modifier = Modifier.testTag("visibility_show_all_button"),
                                ) {
                                    Text(stringResource(R.string.settings_show_all))
                                }
                                TextButton(
                                    onClick = onApplyMinimalActions,
                                    modifier = Modifier.testTag("visibility_minimal_button"),
                                ) {
                                    Text(stringResource(R.string.settings_minimal_mode))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        PowerAction.entries.forEachIndexed { index, action ->
                            val isVisible = action.id !in settings.hiddenActionIds
                            val toneColor = action.toneColor()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onActionVisibleChange(action.id, !isVisible) }
                                    .padding(vertical = 8.dp)
                                    .testTag("toggle_action_${action.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(toneColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = null,
                                        tint = toneColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(action.titleRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = action.command,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Switch(
                                    checked = isVisible,
                                    onCheckedChange = { onActionVisibleChange(action.id, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            }

                            if (index < PowerAction.entries.lastIndex) {
                                HorizontalDivider(color = GlassStrokeSubtle)
                            }
                        }
                    }
                }

                // 5. Behavior & Display Options
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Security,
                        title = stringResource(R.string.settings_section_behavior),
                    ) {
                        SettingsToggleRow(
                            title = stringResource(R.string.settings_confirm_toggle_title),
                            description = stringResource(R.string.settings_confirm_toggle_desc),
                            checked = settings.confirmBeforeAction,
                            onCheckedChange = onConfirmBeforeActionChange,
                            testTag = "toggle_confirm_action",
                        )
                        HorizontalDivider(color = GlassStrokeSubtle)
                        SettingsToggleRow(
                            title = stringResource(R.string.settings_command_toggle_title),
                            description = stringResource(R.string.settings_command_toggle_desc),
                            checked = settings.showCommandPreview,
                            onCheckedChange = onShowCommandPreviewChange,
                            testTag = "toggle_show_commands",
                        )
                        HorizontalDivider(color = GlassStrokeSubtle)
                        SettingsToggleRow(
                            title = stringResource(R.string.settings_clock_toggle_title),
                            description = stringResource(R.string.settings_clock_toggle_desc),
                            checked = settings.showClockHeader,
                            onCheckedChange = onShowClockHeaderChange,
                            testTag = "toggle_show_clock",
                        )
                    }
                }

                // 6. Diagnostics & Reset
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.RestartAlt,
                        title = stringResource(R.string.settings_section_diagnostics),
                    ) {
                        val info = uiState.deviceInfo
                        DiagnosticRow("Perangkat", info.displayLabel)
                        DiagnosticRow("Board / Hardware", "${info.device.ifBlank { "-" }} • ${info.hardware.ifBlank { "-" }}")
                        DiagnosticRow("Android", "v${info.androidVersion} (API ${info.sdkInt}) • ${info.abi.ifBlank { "-" }}")
                        DiagnosticRow("Kernel", info.kernel.ifBlank { "-" })

                        val (rootLabel, rootColor) = when (val s = uiState.rootStatus) {
                            is RootStatus.Checking -> stringResource(R.string.root_status_checking) to MaterialTheme.colorScheme.onSurfaceVariant
                            is RootStatus.Granted -> "Aktif (${s.suPath})" to SuccessGreen
                            is RootStatus.Denied -> "Ditolak (${s.suPath})" to WarningAmber
                            is RootStatus.Unavailable -> "Tidak ditemukan (Non-Root)" to DangerRed
                        }
                        DiagnosticRow("Status Root", rootLabel, valueColor = rootColor)

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onRefreshRoot,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_recheck_root_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cek Ulang Root", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onRequestReset,
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reset_defaults_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = DangerRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_reset_title),
                                    color = DangerRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = onDismissReset,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.settings_reset_dialog_title)) },
            text = { Text(stringResource(R.string.settings_reset_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = onConfirmReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text(stringResource(R.string.btn_reset))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissReset) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
    val extras = LocalPowerMenuExtras.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extras.glassSurfaceElevated,
        border = BorderStroke(1.dp, GlassStrokeSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_button),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.subtitle_stb_root),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    val extras = LocalPowerMenuExtras.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extras.glassSurfaceElevated,
        border = BorderStroke(1.dp, GlassStrokeSubtle),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun BackgroundPresetGallery(
    settings: PowerMenuSettings,
    onSelectPreset: (String) -> Unit,
) {
    val presets = remember(settings.customBackgroundPath) {
        buildList {
            add(BackgroundPreset.NONE)
            add(BackgroundPreset.CYBER_HORIZON)
            add(BackgroundPreset.MIDNIGHT_AURORA)
            add(BackgroundPreset.EMBER_PRISM)
            add(BackgroundPreset.NEBULA_SLATE)
            if (!settings.customBackgroundPath.isNullOrBlank()) {
                add(BackgroundPreset.CUSTOM)
            }
        }
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(presets, key = { it.id }) { preset ->
            val selected = settings.backgroundPresetId == preset.id
            var focused by remember { mutableStateOf(false) }
            val accent = MaterialTheme.colorScheme.primary
            val borderColor = when {
                selected -> accent
                focused -> Color.White
                else -> GlassStrokeSubtle
            }
            val model: Any? = when (preset) {
                BackgroundPreset.NONE -> null
                BackgroundPreset.CUSTOM -> settings.customBackgroundPath?.let { File(it) }
                else -> preset.drawableRes
            }
            val previewPainter = if (LocalInspectionMode.current && preset.drawableRes != null) {
                painterResource(preset.drawableRes)
            } else {
                null
            }

            Column(
                modifier = Modifier
                    .width(126.dp)
                    .onFocusChanged { focused = it.isFocused }
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectPreset(preset.id) }
                    .testTag("bg_preset_${preset.id}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected || focused) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    settings.baseTheme.background,
                                    accent.copy(alpha = 0.25f),
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (model != null) {
                        AsyncImage(
                            model = model,
                            contentDescription = stringResource(preset.labelRes),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = accent.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(preset.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AccentSwatchButton(
    accent: AccentPreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) Color.White else GlassStrokeLight,
                    shape = CircleShape,
                )
                .padding(4.dp)
                .clip(CircleShape)
                .background(accent.color)
                .clickable(onClick = onClick)
                .testTag("accent_swatch_${accent.id}"),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = stringResource(accent.labelRes),
                    tint = accent.onColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = stringResource(accent.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent.color else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LabeledSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    percentLabel: String,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            ) {
                Text(
                    text = percentLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}
