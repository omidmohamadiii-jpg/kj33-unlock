package com.kj33unlock.app.model

enum class LockStatus {
    UNKNOWN,
    LOCKED,
    UNLOCKED
}

enum class CheckStatus {
    PENDING,
    RUNNING,
    PASSED,
    FAILED,
    SKIPPED
}

data class UsbDeviceEntry(
    val name: String,
    val vendorIdHex: String,
    val productIdHex: String,
    val deviceClass: Int,
    val isLikelyModem: Boolean
) {
    fun formatted(): String = "$name ($vendorIdHex:$productIdHex)"
}

data class DeviceInfo(
    val imei: String? = null,
    val firmwareVersion: String? = null,
    val hardwareVersion: String? = null,
    val carrier: String? = null,
    val lockStatus: LockStatus = LockStatus.UNKNOWN,
    val gatewayIp: String? = null,
    val activeNetworkGateway: String? = null,
    val usbPresent: Boolean = false,
    val adbPresent: Boolean = false,
    val webAdminReachable: Boolean = false,
    val usbDevices: List<UsbDeviceEntry> = emptyList(),
    val adbDevices: List<String> = emptyList(),
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class ProbeCheck(
    val name: String,
    val status: CheckStatus,
    val detail: String
)

data class ProbeResult(
    val startedAtMillis: Long,
    val finishedAtMillis: Long? = null,
    val checks: List<ProbeCheck>,
    val device: DeviceInfo
) {
    val passedCount: Int get() = checks.count { it.status == CheckStatus.PASSED }
    val failedCount: Int get() = checks.count { it.status == CheckStatus.FAILED }
}

data class UnlockStepResult(
    val title: String,
    val status: CheckStatus,
    val detail: String,
    val verifiedOnDevice: Boolean = false
)

data class UnlockResult(
    val success: Boolean,
    val verifiedOnDevice: Boolean,
    val summary: String,
    val steps: List<UnlockStepResult>
)

data class LogEntry(
    val timestampMillis: Long,
    val tag: String,
    val message: String
)
