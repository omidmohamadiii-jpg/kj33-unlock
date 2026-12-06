package com.kj33unlock.app.data.unlock

import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.data.LogRepository
import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.UnlockResult
import com.kj33unlock.app.model.UnlockStepResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class AdbMethod(
    detector: DeviceDetector,
    logRepo: LogRepository
) : UnlockMethod(detector, logRepo) {

    override val id: String = "adb"
    override val titleKey: String = "methodC"
    override val descKey: String = "methodCDesc"

    override val plannedSteps: List<String> = listOf(
        "Check adb is installed",
        "Check an ADB device is attached",
        "Read device properties (adb shell getprop)",
        "Reboot to EDL (only with confirmation)",
        "Re-check lock status on the device"
    )

    private suspend fun runAdb(vararg args: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val proc = ProcessBuilder(listOf("adb") + args)
                    .redirectErrorStream(true)
                    .start()
                val done = proc.waitFor(10, TimeUnit.SECONDS)
                if (!done) {
                    proc.destroyForcibly()
                    return@withContext false to "adb command timed out"
                }
                val output = proc.inputStream.bufferedReader().readText().trim()
                (proc.exitValue() == 0) to output
            } catch (e: Exception) {
                false to (e.message ?: e.javaClass.simpleName)
            }
        }

    override suspend fun run(device: DeviceInfo, params: UnlockParams): UnlockResult {
        val steps = mutableListOf<UnlockStepResult>()
        val (adbOk, versionOut) = runAdb("version")
        if (!adbOk) {
            logRepo.log("UNLOCK-C", "adb host binary unavailable: $versionOut")
            steps += UnlockStepResult(
                title = "Check adb is installed",
                status = CheckStatus.SKIPPED,
                detail = "ADB host binary is not available on this Android environment ($versionOut). Use a desktop host or connect via Web Admin."
            )
            return notVerified("ADB is not available on this device.", steps)
        }
        steps += UnlockStepResult(
            title = "Check adb is installed",
            status = CheckStatus.PASSED,
            detail = versionOut.lines().firstOrNull() ?: "adb ready"
        )

        val (devOk, devOut) = runAdb("devices", "-l")
        val attached = devOk && devOut.lines().any { line ->
            val trimmed = line.trim()
            trimmed.isNotEmpty() && trimmed.contains("device") && !trimmed.startsWith("List")
        }
        if (!attached) {
            steps += UnlockStepResult(
                title = "Check an ADB device is attached",
                status = CheckStatus.FAILED,
                detail = "No ADB device attached.\n$devOut"
            )
            return notVerified("No ADB device attached.", steps)
        }
        steps += UnlockStepResult(
            title = "Check an ADB device is attached",
            status = CheckStatus.PASSED,
            detail = devOut,
            verifiedOnDevice = true
        )

        val (propOk, propOut) = runAdb("shell", "getprop")
        val filteredProps = if (propOk) {
            propOut.lines()
                .filter { line ->
                    line.contains("ro.product") ||
                        line.contains("ro.build") ||
                        line.contains("ril") ||
                        line.contains("persist")
                }
                .take(15)
                .joinToString("\n")
                .ifEmpty { propOut.take(300) }
        } else {
            propOut
        }
        steps += UnlockStepResult(
            title = "Read device properties (adb shell getprop)",
            status = if (propOk) CheckStatus.PASSED else CheckStatus.FAILED,
            detail = filteredProps,
            verifiedOnDevice = propOk
        )
        if (!propOk) {
            return notVerified("Could not read device properties over ADB.", steps)
        }

        steps += UnlockStepResult(
            title = "Reboot to EDL (only with confirmation)",
            status = CheckStatus.SKIPPED,
            detail = "The ADB-based unlock sequence for the KJ33 is pending probe data from a real locked unit. Nothing was executed."
        )
        return notVerified(
            "ADB device is present and readable, but the ADB unlock sequence for the KJ33 is not confirmed yet (docs/PROBE.md).",
            steps
        )
    }
}
