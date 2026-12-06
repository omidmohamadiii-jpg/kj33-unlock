package com.kj33unlock.app.data

import android.content.Context
import android.hardware.usb.UsbManager
import android.net.ConnectivityManager
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.LockStatus
import com.kj33unlock.app.model.UsbDeviceEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.CookieHandler
import java.net.CookieManager
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.URL
import java.net.URLEncoder

data class HttpResponseResult(
    val statusCode: Int?,
    val body: String,
    val setCookieHeader: String? = null
)

class DeviceDetector(
    private val context: Context,
    private val logRepo: LogRepository
) {
    init {
        if (CookieHandler.getDefault() == null) {
            CookieHandler.setDefault(CookieManager())
        }
    }

    companion object {
        val GATEWAY_CANDIDATES = listOf("192.168.0.1", "192.168.1.1")
        val WEB_ADMIN_PATHS = listOf(
            "/",
            "/index.html",
            "/login.html",
            "/api/deviceinfo",
            "/goform/getStatus"
        )
        // Known Unisoc/Spreadtrum (1782), Qualcomm (05c6), Google/ADB (18d1), ZTE/ZLT (19d2)
        private val MODEM_VENDOR_IDS = setOf("1782", "05c6", "18d1", "19d2", "2cb7")
    }

    suspend fun detectUsbAndroid(): List<UsbDeviceEntry> = withContext(Dispatchers.IO) {
        try {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
                ?: return@withContext emptyList()
            val devices = usbManager.deviceList.values.map { dev ->
                val vendor = dev.vendorId.toString(16).padStart(4, '0').lowercase()
                val product = dev.productId.toString(16).padStart(4, '0').lowercase()
                val label = dev.productName?.takeIf { it.isNotBlank() }
                    ?: dev.manufacturerName?.takeIf { it.isNotBlank() }
                    ?: dev.deviceName
                val isModem = vendor in MODEM_VENDOR_IDS ||
                    label.contains("unisoc", ignoreCase = true) ||
                    label.contains("spreadtrum", ignoreCase = true) ||
                    label.contains("zlt", ignoreCase = true) ||
                    label.contains("modem", ignoreCase = true) ||
                    label.contains("adb", ignoreCase = true)
                UsbDeviceEntry(
                    name = label,
                    vendorIdHex = vendor,
                    productIdHex = product,
                    deviceClass = dev.deviceClass,
                    isLikelyModem = isModem
                )
            }
            logRepo.log("USB", "Android USB host devices: ${devices.size}")
            devices
        } catch (e: Exception) {
            logRepo.log("USB", "Android USB host scan failed: ${e.message}")
            emptyList()
        }
    }

    fun getActiveNetworkGateway(): String? {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return null
            val network = cm.activeNetwork ?: return null
            val linkProps = cm.getLinkProperties(network) ?: return null
            linkProps.routes
                .firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
                ?.gateway
                ?.hostAddress
        } catch (_: Exception) {
            null
        }
    }

    suspend fun detectAdb(): List<String> = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("adb", "devices", "-l")
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                logRepo.log("ADB", "adb command timed out")
                return@withContext emptyList()
            }
            val output = process.inputStream.bufferedReader().readText()
            val lines = output.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("List of devices") }
            logRepo.log("ADB", "adb devices: ${lines.size}")
            lines
        } catch (e: Exception) {
            logRepo.log("ADB", "adb host binary not available on Android: ${e.javaClass.simpleName}")
            emptyList()
        }
    }

    suspend fun httpGet(urlString: String): HttpResponseResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlString)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4000
                readTimeout = 4000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            HttpResponseResult(
                statusCode = code,
                body = body.take(1024),
                setCookieHeader = conn.getHeaderField("Set-Cookie")
            )
        } catch (e: Exception) {
            HttpResponseResult(
                statusCode = null,
                body = e.message ?: e.javaClass.simpleName
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun httpPostForm(
        urlString: String,
        fields: Map<String, String>
    ): HttpResponseResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val encodedBody = fields.entries.joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }
            val url = URL(urlString)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 4000
                readTimeout = 4000
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(encodedBody)
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            HttpResponseResult(
                statusCode = code,
                body = body.take(1024),
                setCookieHeader = conn.getHeaderField("Set-Cookie")
            )
        } catch (e: Exception) {
            HttpResponseResult(
                statusCode = null,
                body = e.message ?: e.javaClass.simpleName
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun detect(): DeviceInfo {
        logRepo.log("DETECT", "Starting device detection…")
        val usb = detectUsbAndroid()
        val adb = detectAdb()
        val activeGw = getActiveNetworkGateway()
        if (activeGw != null) {
            logRepo.log("NET", "Active network default gateway: $activeGw")
        }

        val candidates = buildList {
            if (activeGw != null && activeGw !in GATEWAY_CANDIDATES) {
                add(activeGw)
            }
            addAll(GATEWAY_CANDIDATES)
        }

        var gateway: String? = null
        var webOk = false
        var firmware: String? = null
        var hardware: String? = null
        var imei: String? = null
        var carrier: String? = null
        var lockStatus = LockStatus.UNKNOWN

        for (host in candidates) {
            val res = httpGet("http://$host/")
            if (res.statusCode != null) {
                gateway = host
                webOk = true
                logRepo.log("WEB", "$host/ -> HTTP ${res.statusCode}")
                val fwMatch = Regex("(KJ33|ZLT|firmware[^<]{0,40})", RegexOption.IGNORE_CASE)
                    .find(res.body)
                if (fwMatch != null) {
                    logRepo.log("WEB", "Web admin looks like a ZLT device: ${fwMatch.value}")
                }
                break
            } else {
                logRepo.log("WEB", "$host/ unreachable: ${res.body}")
            }
        }

        if (gateway != null) {
            for (path in listOf("/api/deviceinfo", "/goform/getStatus")) {
                val res = httpGet("http://$gateway$path")
                if (res.statusCode == 200) {
                    logRepo.log("WEB", "$path -> ${res.body.take(300)}")
                    firmware = firmware ?: extract(res.body, listOf("firmware", "sw_version", "version"))
                    hardware = hardware ?: extract(res.body, listOf("hardware", "hw_version"))
                    imei = imei ?: extract(res.body, listOf("imei"))
                    carrier = carrier ?: extract(res.body, listOf("carrier", "operator"))
                    val lockVal = extract(res.body, listOf("simlock", "lock", "locked"))
                    if (lockVal != null) {
                        lockStatus = if (lockVal == "1" || lockVal.equals("true", ignoreCase = true)) {
                            LockStatus.LOCKED
                        } else {
                            LockStatus.UNLOCKED
                        }
                    }
                }
            }
        }

        val info = DeviceInfo(
            imei = imei,
            firmwareVersion = firmware,
            hardwareVersion = hardware,
            carrier = carrier,
            lockStatus = lockStatus,
            gatewayIp = gateway,
            activeNetworkGateway = activeGw,
            usbPresent = usb.isNotEmpty(),
            adbPresent = adb.isNotEmpty(),
            webAdminReachable = webOk,
            usbDevices = usb,
            adbDevices = adb
        )
        logRepo.log(
            "DETECT",
            "Done: usb=${usb.size} adb=${adb.size} web=${if (webOk) gateway else "none"}"
        )
        return info
    }

    private fun extract(body: String, keys: List<String>): String? {
        for (key in keys) {
            val jsonRegex = Regex("\"$key\"\\s*:\\s*\"?([^\",}\\r\\n]{1,60})\"?", RegexOption.IGNORE_CASE)
            val m1 = jsonRegex.find(body)
            if (m1 != null) return m1.groupValues[1].trim()

            val kvRegex = Regex("$key=([^&\\s]{1,60})", RegexOption.IGNORE_CASE)
            val m2 = kvRegex.find(body)
            if (m2 != null) return m2.groupValues[1].trim()
        }
        return null
    }
}
