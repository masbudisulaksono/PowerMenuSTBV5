package com.example.data

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

sealed interface RootStatus {
    data object Checking : RootStatus
    data class Granted(val suPath: String, val detail: String) : RootStatus
    data class Denied(val suPath: String, val reason: String) : RootStatus
    data class Unavailable(val reason: String) : RootStatus
}

data class RootCommandResult(
    val success: Boolean,
    val exitCode: Int,
    val output: String,
    val error: String,
)

data class DeviceInfo(
    val model: String,
    val manufacturer: String,
    val device: String,
    val hardware: String,
    val androidVersion: String,
    val sdkInt: Int,
    val abi: String,
    val kernel: String,
) {
    val displayLabel: String
        get() = listOf(manufacturer, model)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
            .ifBlank { "STB Android TV" }
}

class RootExecutor {

    private val knownSuPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/magisk/.core/bin/su",
        "/data/adb/magisk/su",
        "/system/app/Superuser.apk",
    )

    fun readDeviceInfo(): DeviceInfo {
        return DeviceInfo(
            model = Build.MODEL.orEmpty(),
            manufacturer = Build.MANUFACTURER.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            kernel = System.getProperty("os.version").orEmpty(),
        )
    }

    private fun findSuBinary(): String? {
        return knownSuPaths
            .filter { it.endsWith("/su") }
            .firstOrNull { path ->
                runCatching { File(path).exists() && File(path).canExecute() }.getOrDefault(false)
            }
            ?: knownSuPaths
                .filter { it.endsWith("/su") }
                .firstOrNull { path -> runCatching { File(path).exists() }.getOrDefault(false) }
    }

    suspend fun checkRootStatus(): RootStatus = withContext(Dispatchers.IO) {
        val suPath = findSuBinary()
        val result = runShellWithSu(suPath ?: "su", "id", timeoutSeconds = 4)
        when {
            result.success && result.output.contains("uid=0") -> {
                RootStatus.Granted(
                    suPath = suPath ?: "su",
                    detail = result.output.trim().lineSequence().firstOrNull().orEmpty(),
                )
            }

            suPath != null -> {
                val msg = result.error.ifBlank { result.output }
                    .ifBlank { "Akses ditolak oleh manajer root (kode ${result.exitCode})." }
                RootStatus.Denied(suPath = suPath, reason = msg.trim())
            }

            else -> {
                val msg = if (result.error.isNotBlank()) {
                    "Binary su tidak ditemukan di sistem."
                } else {
                    "Perangkat tidak memiliki akses root (su)."
                }
                RootStatus.Unavailable(reason = msg)
            }
        }
    }

    suspend fun executePowerCommand(command: String): RootCommandResult = withContext(Dispatchers.IO) {
        val suBinary = findSuBinary() ?: "su"
        runShellWithSu(suBinary, command, timeoutSeconds = 8)
    }

    private fun runShellWithSu(
        suBinary: String,
        command: String,
        timeoutSeconds: Long,
    ): RootCommandResult {
        return try {
            val process = ProcessBuilder(suBinary, "-c", command)
                .redirectErrorStream(false)
                .start()

            val stdoutBuilder = StringBuilder()
            val stderrBuilder = StringBuilder()

            val outThread = Thread {
                runCatching {
                    process.inputStream.bufferedReader().use { reader ->
                        stdoutBuilder.append(reader.readText())
                    }
                }
            }
            val errThread = Thread {
                runCatching {
                    process.errorStream.bufferedReader().use { reader ->
                        stderrBuilder.append(reader.readText())
                    }
                }
            }
            outThread.start()
            errThread.start()

            val finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                outThread.join(300)
                errThread.join(300)
                return RootCommandResult(
                    success = false,
                    exitCode = -1,
                    output = stdoutBuilder.toString().trim(),
                    error = "Timeout menunggu respons root (su).",
                )
            }

            outThread.join(500)
            errThread.join(500)
            val exitCode = process.exitValue()
            RootCommandResult(
                success = exitCode == 0,
                exitCode = exitCode,
                output = stdoutBuilder.toString().trim(),
                error = stderrBuilder.toString().trim(),
            )
        } catch (e: Exception) {
            RootCommandResult(
                success = false,
                exitCode = -1,
                output = "",
                error = e.message ?: "Binary su tidak dapat dijalankan.",
            )
        }
    }
}
