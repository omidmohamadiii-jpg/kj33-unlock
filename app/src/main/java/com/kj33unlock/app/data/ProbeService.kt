package com.kj33unlock.app.data

import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.model.ProbeCheck
import com.kj33unlock.app.model.ProbeResult

class ProbeService(
    private val detector: DeviceDetector,
    private val logRepo: LogRepository
) {
    suspend fun run(): ProbeResult {
        val startedAt = System.currentTimeMillis()
        val checks = mutableListOf<ProbeCheck>()
        logRepo.log("PROBE", "Probe started (read-only)")

        // 1. USB devices
        val usb = detector.detectUsbAndroid()
        checks += ProbeCheck(
            name = "usb",
            status = if (usb.isEmpty()) CheckStatus.FAILED else CheckStatus.PASSED,
            detail = if (usb.isEmpty()) {
                "No USB OTG device detected (Unisoc / SPD / ADB / modem)"
            } else {
                usb.joinToString("\n") { it.formatted() }
            }
        )
        logRepo.log("PROBE", "USB: ${usb.size} device(s)")

        // 2. ADB devices
        val adb = detector.detectAdb()
        checks += ProbeCheck(
            name = "adb",
            status = if (adb.isEmpty()) CheckStatus.FAILED else CheckStatus.PASSED,
            detail = if (adb.isEmpty()) {
                "No ADB device attached (or adb host binary unavailable on Android)"
            } else {
                adb.joinToString("\n")
            }
        )
        logRepo.log("PROBE", "ADB: ${adb.size} device(s)")

        // 3. Gateway scan
        val activeGw = detector.getActiveNetworkGateway()
        val gwCandidates = buildList {
            if (activeGw != null && activeGw !in DeviceDetector.GATEWAY_CANDIDATES) {
                add(activeGw)
            }
            addAll(DeviceDetector.GATEWAY_CANDIDATES)
        }
        var reachableGateway: String? = null
        val gwDetails = mutableListOf<String>()
        for (host in gwCandidates) {
            val res = detector.httpGet("http://$host/")
            if (res.statusCode != null) {
                if (reachableGateway == null) reachableGateway = host
                gwDetails += "$host — HTTP ${res.statusCode}"
            } else {
                gwDetails += "$host — unreachable"
            }
        }
        checks += ProbeCheck(
            name = "gateway",
            status = if (reachableGateway != null) CheckStatus.PASSED else CheckStatus.FAILED,
            detail = gwDetails.joinToString("\n")
        )
        logRepo.log("PROBE", "Gateway: ${reachableGateway ?: "none"}")

        // 4. Web-admin endpoints
        val epDetails = mutableListOf<String>()
        var anyEndpointOk = false
        if (reachableGateway != null) {
            for (path in DeviceDetector.WEB_ADMIN_PATHS) {
                val res = detector.httpGet("http://$reachableGateway$path")
                if (res.statusCode != null) {
                    anyEndpointOk = true
                    epDetails += "$path — HTTP ${res.statusCode} :: ${shortBody(res.body)}"
                } else {
                    epDetails += "$path — error"
                }
            }
        } else {
            epDetails += "Skipped — no gateway reachable"
        }
        checks += ProbeCheck(
            name = "webAdmin",
            status = when {
                reachableGateway == null -> CheckStatus.SKIPPED
                anyEndpointOk -> CheckStatus.PASSED
                else -> CheckStatus.FAILED
            },
            detail = epDetails.joinToString("\n")
        )

        val device = detector.detect()
        val passed = checks.count { it.status == CheckStatus.PASSED }
        logRepo.log("PROBE", "Probe finished: $passed/${checks.size} passed")

        return ProbeResult(
            startedAtMillis = startedAt,
            finishedAtMillis = System.currentTimeMillis(),
            checks = checks,
            device = device
        )
    }

    private fun shortBody(body: String): String {
        val compact = body.replace(Regex("\\s+"), " ").trim()
        return if (compact.length > 90) "${compact.take(90)}…" else compact
    }
}
