package com.example.data

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class PowerActionTone {
    DANGER,
    ACCENT,
    WARNING,
    INFO,
}

enum class PowerAction(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val command: String,
    val fallbackNote: String,
    val icon: ImageVector,
    val tone: PowerActionTone,
    val minimalVisible: Boolean,
) {
    POWER_OFF(
        id = "power_off",
        titleRes = R.string.action_power_off_title,
        descriptionRes = R.string.action_power_off_desc,
        command = "svc power shutdown || reboot -p",
        fallbackNote = "Menggunakan svc power shutdown lalu fallback reboot -p.",
        icon = Icons.Rounded.PowerSettingsNew,
        tone = PowerActionTone.DANGER,
        minimalVisible = true,
    ),
    REBOOT(
        id = "reboot",
        titleRes = R.string.action_reboot_title,
        descriptionRes = R.string.action_reboot_desc,
        command = "svc power reboot || reboot",
        fallbackNote = "Memulai ulang STB IndiHome V5 ke Android TV normal.",
        icon = Icons.Rounded.RestartAlt,
        tone = PowerActionTone.ACCENT,
        minimalVisible = true,
    ),
    RECOVERY(
        id = "recovery",
        titleRes = R.string.action_recovery_title,
        descriptionRes = R.string.action_recovery_desc,
        command = "reboot recovery",
        fallbackNote = "Masuk ke TWRP atau Stock Recovery STB V5.",
        icon = Icons.Rounded.Healing,
        tone = PowerActionTone.WARNING,
        minimalVisible = true,
    ),
    BOOTLOADER(
        id = "bootloader",
        titleRes = R.string.action_bootloader_title,
        descriptionRes = R.string.action_bootloader_desc,
        command = "reboot bootloader",
        fallbackNote = "Pada beberapa firmware Amlogic, mode ini masuk ke U-Boot / Fastboot.",
        icon = Icons.Rounded.DeveloperBoard,
        tone = PowerActionTone.INFO,
        minimalVisible = true,
    ),
    FASTBOOT(
        id = "fastboot",
        titleRes = R.string.action_fastboot_title,
        descriptionRes = R.string.action_fastboot_desc,
        command = "reboot fastboot",
        fallbackNote = "Masuk ke FastbootD (Android 10+) atau fallback bootloader jika didukung.",
        icon = Icons.Rounded.Bolt,
        tone = PowerActionTone.WARNING,
        minimalVisible = true,
    ),
    UPDATE_MODE(
        id = "update_mode",
        titleRes = R.string.action_update_title,
        descriptionRes = R.string.action_update_desc,
        command = "reboot update",
        fallbackNote = "Khusus STB Amlogic V5 (HG680P / B860H) untuk boot SD/USB CoreELEC atau upgrade.",
        icon = Icons.Rounded.SystemUpdateAlt,
        tone = PowerActionTone.INFO,
        minimalVisible = false,
    ),
    SOFT_REBOOT(
        id = "soft_reboot",
        titleRes = R.string.action_soft_reboot_title,
        descriptionRes = R.string.action_soft_reboot_desc,
        command = "setprop ctl.restart zygote",
        fallbackNote = "Cepat memuat ulang framework Android tanpa reboot kernel penuh.",
        icon = Icons.Rounded.AutoMode,
        tone = PowerActionTone.ACCENT,
        minimalVisible = false,
    ),
    RESTART_UI(
        id = "restart_ui",
        titleRes = R.string.action_restart_ui_title,
        descriptionRes = R.string.action_restart_ui_desc,
        command = "killall com.android.systemui",
        fallbackNote = "Hanya memuat ulang SystemUI jika bilah status atau launcher macet.",
        icon = Icons.Rounded.Refresh,
        tone = PowerActionTone.INFO,
        minimalVisible = false,
    );

    companion object {
        val minimalHiddenIds: Set<String>
            get() = entries.filterNot { it.minimalVisible }.map { it.id }.toSet()
    }
}
