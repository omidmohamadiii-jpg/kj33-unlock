package com.kj33unlock.app.data.unlock

import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.data.LogRepository
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.UnlockResult
import com.kj33unlock.app.model.UnlockStepResult

data class UnlockParams(
    val username: String = "",
    val password: String = "",
    val firmwareUriOrPath: String = "",
    val toolPath: String = "",
    val backedUp: Boolean = false
)

abstract class UnlockMethod(
    protected val detector: DeviceDetector,
    protected val logRepo: LogRepository
) {
    abstract val id: String
    abstract val titleKey: String
    abstract val descKey: String
    abstract val plannedSteps: List<String>

    abstract suspend fun run(device: DeviceInfo, params: UnlockParams): UnlockResult

    suspend fun verifyUnlocked(device: DeviceInfo): Boolean {
        val gateway = device.gatewayIp ?: return false
        val lockRegex = Regex(
            "\"?(simlock|locked|lock)\"?\\s*[:=]\\s*\"?([01]|true|false)",
            RegexOption.IGNORE_CASE
        )
        for (path in listOf("/api/deviceinfo", "/goform/getStatus")) {
            val res = detector.httpGet("http://$gateway$path")
            if (res.statusCode == 200) {
                val match = lockRegex.find(res.body)
                if (match != null) {
                    val v = match.groupValues[2].lowercase()
                    return v == "0" || v == "false"
                }
            }
        }
        return false
    }

    protected fun notVerified(
        summary: String,
        steps: List<UnlockStepResult>
    ): UnlockResult = UnlockResult(
        success = false,
        verifiedOnDevice = false,
        summary = summary,
        steps = steps
    )
}
