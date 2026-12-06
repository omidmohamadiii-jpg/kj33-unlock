package com.kj33unlock.app.data.unlock

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.data.LogRepository
import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.UnlockResult
import com.kj33unlock.app.model.UnlockStepResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FirmwareMethod(
    private val context: Context,
    detector: DeviceDetector,
    logRepo: LogRepository
) : UnlockMethod(detector, logRepo) {

    override val id: String = "firmware_flash"
    override val titleKey: String = "methodB"
    override val descKey: String = "methodBDesc"

    override val plannedSteps: List<String> = listOf(
        "Find the Unisoc flash tool binary",
        "Validate the firmware file",
        "Confirm backup of current firmware",
        "Flash generic firmware (real tool)",
        "Re-check lock status on the device"
    )

    companion object {
        private val TOOL_NAMES = listOf(
            "ResearchDownload.exe",
            "UpgradeDownload.exe",
            "spd_flash.exe",
            "researchdownload",
            "upgradedownload"
        )
    }

    private suspend fun findFlashTool(userPath: String): String? = withContext(Dispatchers.IO) {
        val trimmed = userPath.trim()
        if (trimmed.isNotEmpty()) {
            val f = File(trimmed)
            if (f.exists() && f.isFile) return@withContext f.absolutePath
        }
        val pathDirs = System.getenv("PATH")?.split(File.pathSeparator) ?: emptyList()
        for (dir in pathDirs) {
            for (name in TOOL_NAMES) {
                val candidate = File(dir, name)
                if (candidate.exists() && candidate.canExecute()) {
                    return@withContext candidate.absolutePath
                }
            }
        }
        null
    }

    private suspend fun inspectFirmware(uriOrPath: String): Pair<String, Long>? =
        withContext(Dispatchers.IO) {
            val trimmed = uriOrPath.trim()
            if (trimmed.isEmpty()) return@withContext null

            if (trimmed.startsWith("content://")) {
                return@withContext try {
                    val uri = Uri.parse(trimmed)
                    var displayName = trimmed
                    var size = -1L
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: trimmed
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                        }
                    }
                    if (size < 0) {
                        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                            size = afd.length
                        }
                    }
                    if (size >= 0) displayName to size else null
                } catch (_: Exception) {
                    null
                }
            }

            val file = File(trimmed)
            if (file.exists() && file.isFile) {
                file.name to file.length()
            } else {
                null
            }
        }

    override suspend fun run(device: DeviceInfo, params: UnlockParams): UnlockResult {
        val steps = mutableListOf<UnlockStepResult>()
        val tool = findFlashTool(params.toolPath)

        if (tool == null) {
            logRepo.log("UNLOCK-B", "Unisoc flash tool not found")
            steps += UnlockStepResult(
                title = "Find the Unisoc flash tool binary",
                status = CheckStatus.FAILED,
                detail = "ResearchDownload / UpgradeDownload was not found on this device. Real flashing requires the official desktop Unisoc tool or an explicit binary path."
            )
            return notVerified(
                "Unisoc flash tool (ResearchDownload / UpgradeDownload) not found.",
                steps
            )
        }
        steps += UnlockStepResult(
            title = "Find the Unisoc flash tool binary",
            status = CheckStatus.PASSED,
            detail = "Found: $tool"
        )

        val fwInfo = inspectFirmware(params.firmwareUriOrPath)
        if (fwInfo == null) {
            steps += UnlockStepResult(
                title = "Validate the firmware file",
                status = CheckStatus.FAILED,
                detail = "Firmware file not found. Pick a generic KJ33 firmware (.pac / .zip) file first."
            )
            return notVerified("Firmware file not found.", steps)
        }
        val (fwName, fwBytes) = fwInfo
        if (fwBytes < 1024L) {
            steps += UnlockStepResult(
                title = "Validate the firmware file",
                status = CheckStatus.FAILED,
                detail = "Firmware file '$fwName' is suspiciously small ($fwBytes bytes)."
            )
            return notVerified("Firmware file looks invalid.", steps)
        }
        val mb = String.format(java.util.Locale.US, "%.1f MB", fwBytes / 1048576.0)
        steps += UnlockStepResult(
            title = "Validate the firmware file",
            status = CheckStatus.PASSED,
            detail = "$fwName ($mb)"
        )

        if (!params.backedUp) {
            steps += UnlockStepResult(
                title = "Confirm backup of current firmware",
                status = CheckStatus.FAILED,
                detail = "Back up the current firmware before flashing. Flashing without a backup can permanently brick the device."
            )
            return notVerified("Backup not confirmed.", steps)
        }
        steps += UnlockStepResult(
            title = "Confirm backup of current firmware",
            status = CheckStatus.PASSED,
            detail = "User confirmed a backup exists."
        )

        steps += UnlockStepResult(
            title = "Flash generic firmware (real tool)",
            status = CheckStatus.SKIPPED,
            detail = "The exact flash command line for the KJ33 (loader, partition map, options) is pending probe data from a real locked unit. Nothing was flashed."
        )
        return notVerified(
            "Flash command for the KJ33 is not confirmed yet (docs/PROBE.md). The tool and firmware were validated; the flash itself was NOT run.",
            steps
        )
    }
}
