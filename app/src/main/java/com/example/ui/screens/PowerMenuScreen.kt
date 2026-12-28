package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PowerAction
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PowerMenuScreen(
    uiState: PowerMenuUiState,
    onActionClick: (PowerAction) -> Unit,
    onConfirmAction: () -> Unit,
    onDismissConfirm: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshRoot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = uiState.settings
    val visibleActions = settings.visibleActions
    val extras = LocalPowerMenuExtras.current

    var currentTime by remember { mutableStateOf(formatCurrentTime()) }
    var currentDate by remember { mutableStateOf(formatCurrentDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatCurrentTime()
            currentDate = formatCurrentDate()
            delay(15_000L)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= 600.dp
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 560.dp -> 3
            else -> 2
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1160.dp)
                .padding(horizontal = if (isWide) 28.dp else 16.dp),
        ) {
            Spacer(modifier = Modifier.height(if (isWide) 20.dp else 12.dp))

            // Top Command Header
            HeaderBar(
                showClock = settings.showClockHeader,
                currentTime = currentTime,
                currentDate = currentDate,
                deviceLabel = uiState.deviceInfo.displayLabel,
                rootStatus = uiState.rootStatus,
                isWide = isWide,
                onRefreshRoot = onRefreshRoot,
                onOpenSettings = onOpenSettings,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Root Warning Banner when non-root / denied
            AnimatedVisibility(
                visible = uiState.rootStatus is RootStatus.Unavailable || uiState.rootStatus is RootStatus.Denied,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                val isDenied = uiState.rootStatus is RootStatus.Denied
                val bannerColor = if (isDenied) WarningAmber else DangerRed
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = extras.glassSurfaceElevated,
                    border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.50f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(
                                if (isDenied) R.string.root_denied_banner else R.string.root_unavailable_banner
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = onRefreshRoot,
                            modifier = Modifier.testTag("banner_retry_root_button"),
                        ) {
                            Text(
                                text = "Cek",
                                color = bannerColor,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            if (visibleActions.isEmpty()) {
                EmptyMenuState(
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 12.dp),
                ) {
                    items(visibleActions, key = { it.id }) { action ->
                        PowerActionCard(
                            action = action,
                            showCommand = settings.showCommandPreview,
                            isExecuting = uiState.executingAction == action,
                            enabled = uiState.executingAction == null,
                            onClick = { onActionClick(action) },
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FooterStatusStrip(
                            visibleCount = visibleActions.size,
                            totalCount = PowerAction.entries.size,
                            rootStatus = uiState.rootStatus,
                            onOpenSettings = onOpenSettings,
                        )
                    }
                }
            }
        }
    }

    // Confirmation Dialog for Root Power Action
    val pending = uiState.pendingAction
    if (pending != null) {
        ConfirmPowerActionDialog(
            action = pending,
            rootStatus = uiState.rootStatus,
            onConfirm = onConfirmAction,
            onDismiss = onDismissConfirm,
        )
    }
}

@Composable
private fun HeaderBar(
    showClock: Boolean,
    currentTime: String,
    currentDate: String,
    deviceLabel: String,
    rootStatus: RootStatus,
    isWide: Boolean,
    onRefreshRoot: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val extras = LocalPowerMenuExtras.current
    val accent = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extras.glassSurface,
        border = BorderStroke(1.dp, GlassStrokeSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 20.dp else 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (showClock) {
                            "$deviceLabel • $currentDate"
                        } else {
                            stringResource(R.string.subtitle_stb_root)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isWide) 12.dp else 6.dp),
            ) {
                if (showClock && isWide) {
                    Text(
                        text = currentTime,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                }

                RootStatusPill(
                    status = rootStatus,
                    onClick = onRefreshRoot,
                )

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .testTag("open_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings_button),
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RootStatusPill(
    status: RootStatus,
    onClick: () -> Unit,
) {
    val (label, tint, icon) = when (status) {
        is RootStatus.Checking -> Triple(
            stringResource(R.string.root_status_checking),
            MaterialTheme.colorScheme.onSurfaceVariant,
            null,
        )
        is RootStatus.Granted -> Triple(
            stringResource(R.string.root_status_granted),
            SuccessGreen,
            Icons.Rounded.CheckCircle,
        )
        is RootStatus.Denied -> Triple(
            stringResource(R.string.root_status_denied),
            WarningAmber,
            Icons.Rounded.Security,
        )
        is RootStatus.Unavailable -> Triple(
            stringResource(R.string.root_status_unavailable),
            DangerRed,
            Icons.Rounded.ErrorOutline,
        )
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("root_status_pill"),
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .height(48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon == null) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = tint,
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(R.string.cd_refresh_root),
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FooterStatusStrip(
    visibleCount: Int,
    totalCount: Int,
    rootStatus: RootStatus,
    onOpenSettings: () -> Unit,
) {
    val extras = LocalPowerMenuExtras.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = extras.glassSurface.copy(alpha = (extras.cardOpacity * 0.72f).coerceAtLeast(0.18f)),
        border = BorderStroke(1.dp, GlassStrokeSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                val suNote = when (rootStatus) {
                    is RootStatus.Granted -> "su: ${rootStatus.suPath}"
                    is RootStatus.Denied -> "su terdeteksi (ditolak)"
                    is RootStatus.Unavailable -> "Mode pratinjau • Butuh root"
                    is RootStatus.Checking -> "Memeriksa akses root…"
                }
                Text(
                    text = "$visibleCount/$totalCount menu aktif • $suNote",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("footer_settings_button"),
            ) {
                Text(
                    text = stringResource(R.string.btn_settings),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun EmptyMenuState(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalPowerMenuExtras.current
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = extras.glassSurfaceElevated,
            border = BorderStroke(1.dp, GlassStrokeLight),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.empty_menu_title),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.empty_menu_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("empty_state_open_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.empty_menu_cta))
                }
            }
        }
    }
}

@Composable
private fun ConfirmPowerActionDialog(
    action: PowerAction,
    rootStatus: RootStatus,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val actionColor = action.toneColor()
    val actionTitle = stringResource(action.titleRes)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(actionColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = actionColor,
                    modifier = Modifier.size(28.dp),
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.dialog_confirm_title, actionTitle),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.dialog_confirm_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, actionColor.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "su -c \"${action.command}\"",
                        style = MaterialTheme.typography.labelMedium,
                        color = actionColor,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.dialog_confirm_fallback_hint, action.fallbackNote),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (rootStatus !is RootStatus.Granted) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = WarningAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = stringResource(R.string.dialog_confirm_no_root_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = actionColor,
                    contentColor = Color(0xFF0A0E14),
                ),
                modifier = Modifier.testTag("confirm_execute_button"),
            ) {
                Text(stringResource(R.string.btn_execute))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_cancel_button"),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

private fun formatCurrentTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatCurrentDate(): String =
    SimpleDateFormat("EEE, dd MMM", Locale.forLanguageTag("id-ID")).format(Date())
