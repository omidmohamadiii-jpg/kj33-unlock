package com.kj33unlock.kj33_unlock

import android.content.Context
import android.hardware.usb.UsbManager
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

/**
 * USB host platform channel for KJ33 Unlock.
 *
 * Exposes the Android USB host device list to Dart
 * (channel "kj33_unlock/usb", method "listUsbDevices").
 * Read-only: it only enumerates attached USB devices so the app can
 * spot a KJ33 (Unisoc / Spreadtrum / modem / ADB interface).
 * No permission request is made here; opening a device needs user
 * consent and is a later step, once the probe confirms the USB mode.
 */
class MainActivity : FlutterActivity() {
    private val channel = "kj33_unlock/usb"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channel)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "listUsbDevices" -> {
                        val usbManager =
                            getSystemService(Context.USB_SERVICE) as UsbManager
                        val list = usbManager.deviceList.values.map { dev ->
                            val vendor = dev.vendorId.toString(16).padStart(4, '0')
                            val product = dev.productId.toString(16).padStart(4, '0')
                            val name = dev.productName ?: dev.deviceName
                            "$name ($vendor:$product)"
                        }
                        result.success(list)
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
