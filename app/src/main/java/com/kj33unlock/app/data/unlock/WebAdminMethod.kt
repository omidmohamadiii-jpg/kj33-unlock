package com.kj33unlock.app.data.unlock

import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.data.LogRepository
import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.UnlockResult
import com.kj33unlock.app.model.UnlockStepResult

class WebAdminMethod(
    detector: DeviceDetector,
    logRepo: LogRepository
) : UnlockMethod(detector, logRepo) {

    override val id: String = "web_admin"
    override val titleKey: String = "methodA"
    override val descKey: String = "methodADesc"

    override val plannedSteps: List<String> = listOf(
        "Reach web admin (192.168.0.1 / 192.168.1.1)",
        "Log in with admin credentials",
        "Read SIM-lock status",
        "Enable super-admin features",
        "Re-check lock status on the device"
    )

    override suspend fun run(device: DeviceInfo, params: UnlockParams): UnlockResult {
        val steps = mutableListOf<UnlockStepResult>()
        val gateway = device.gatewayIp
        val user = params.username.trim()
        val pass = params.password.trim()

        if (gateway == null) {
            logRepo.log("UNLOCK-A", "No gateway reachable — cannot start")
            steps += UnlockStepResult(
                title = "Reach web admin",
                status = CheckStatus.FAILED,
                detail = "No modem gateway reachable (192.168.0.1 / 192.168.1.1)."
            )
            return notVerified("Web admin is not reachable.", steps)
        }

        steps += UnlockStepResult(
            title = "Reach web admin",
            status = CheckStatus.PASSED,
            detail = "Gateway $gateway is reachable.",
            verifiedOnDevice = true
        )

        if (user.isEmpty() || pass.isEmpty()) {
            steps += UnlockStepResult(
                title = "Log in with admin credentials",
                status = CheckStatus.FAILED,
                detail = "Admin username/password are required."
            )
            return notVerified("Admin credentials are required.", steps)
        }

        var loggedIn = false
        var loginDetail = ""
        for (path in listOf("/goform/login", "/login", "/api/login")) {
            val res = detector.httpPostForm(
                "http://$gateway$path",
                mapOf("username" to user, "password" to pass, "user" to user, "pwd" to pass)
            )
            loginDetail = "$path -> HTTP ${res.statusCode ?: "error"}"
            logRepo.log("UNLOCK-A", loginDetail)
            val bodyLower = res.body.lowercase()
            val hasSessionCookie = !res.setCookieHeader.isNullOrBlank()
            if (res.statusCode == 200 &&
                (hasSessionCookie ||
                    bodyLower.contains("success") ||
                    bodyLower.contains("\"ok\"") ||
                    bodyLower.contains("session"))
            ) {
                loggedIn = true
                break
            }
            if (res.statusCode == 200 &&
                !bodyLower.contains("fail") &&
                !bodyLower.contains("error")
            ) {
                loginDetail += " (ambiguous response — not counted as login)"
            }
        }

        steps += UnlockStepResult(
            title = "Log in with admin credentials",
            status = if (loggedIn) CheckStatus.PASSED else CheckStatus.FAILED,
            detail = if (loggedIn) {
                "Logged in to the web admin."
            } else {
                "$loginDetail — login could not be confirmed. The exact login endpoint for this firmware revision is still pending probe data (docs/PROBE.md)."
            },
            verifiedOnDevice = loggedIn
        )
        if (!loggedIn) {
            return notVerified("Login to the web admin could not be confirmed.", steps)
        }

        var lockRead = false
        var locked = true
        val lockRegex = Regex(
            "\"?(simlock|locked|lock)\"?\\s*[:=]\\s*\"?([01]|true|false)",
            RegexOption.IGNORE_CASE
        )
        for (path in listOf("/api/deviceinfo", "/goform/getStatus")) {
            val res = detector.httpGet("http://$gateway$path")
            if (res.statusCode == 200) {
                val m = lockRegex.find(res.body)
                if (m != null) {
                    lockRead = true
                    val v = m.groupValues[2].lowercase()
                    locked = v == "1" || v == "true"
                    break
                }
            }
        }

        steps += UnlockStepResult(
            title = "Read SIM-lock status",
            status = if (lockRead) CheckStatus.PASSED else CheckStatus.FAILED,
            detail = when {
                !lockRead -> "No lock-status field could be read from the web admin. Needs verification on a real KJ33."
                locked -> "Device reports SIM-locked."
                else -> "Device reports unlocked."
            },
            verifiedOnDevice = lockRead
        )

        if (!lockRead) {
            return notVerified("Lock status could not be read.", steps)
        }
        if (!locked) {
            return UnlockResult(
                success = true,
                verifiedOnDevice = true,
                summary = "Device already reports unlocked.",
                steps = steps
            )
        }

        steps += UnlockStepResult(
            title = "Enable super-admin features",
            status = CheckStatus.SKIPPED,
            detail = "The super-admin endpoint for this firmware revision is not confirmed yet (pending probe data). Nothing was changed on the device."
        )
        return notVerified(
            "Super-admin enable is not confirmed for this firmware revision yet. Run the Probe first and see docs/PROBE.md.",
            steps
        )
    }
}
