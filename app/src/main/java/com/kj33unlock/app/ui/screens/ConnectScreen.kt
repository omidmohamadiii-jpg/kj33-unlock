package com.kj33unlock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.ui.components.SectionHeader
import com.kj33unlock.app.ui.components.StatusPill
import com.kj33unlock.app.ui.theme.JetBrainsMonoFamily

@Composable
fun ConnectScreen(
    device: DeviceInfo?,
    isDetecting: Boolean,
    onDetect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = l.t("connectPrompt"),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant
            )

            Button(
                onClick = onDetect,
                enabled = !isDetecting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("detect_device_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isDetecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = cs.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("detecting"))
                } else {
                    Icon(Icons.Filled.Usb, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("detectDevice"), fontWeight = FontWeight.Bold)
                }
            }

            if (device != null) {
                // USB Devices Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(icon = Icons.Filled.Usb, title = l.t("usbDevices"))
                            StatusPill(
                                label = if (device.usbPresent) l.t("found") else l.t("notFound"),
                                ok = device.usbPresent
                            )
                        }

                        if (device.usbDevices.isEmpty()) {
                            Text(
                                text = l.t("notFound"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            device.usbDevices.forEach { usb ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = cs.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (usb.isLikelyModem) cs.primary.copy(alpha = 0.6f)
                                        else cs.outline.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = usb.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (usb.isLikelyModem) {
                                                Surface(
                                                    color = cs.primaryContainer,
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = l.t("usbModeLikely"),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = cs.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "VID:PID ${usb.vendorIdHex}:${usb.productIdHex}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = JetBrainsMonoFamily
                                            ),
                                            color = cs.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ADB Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(icon = Icons.Filled.DeveloperBoard, title = l.t("adbDevices"))
                            StatusPill(
                                label = if (device.adbPresent) l.t("found") else l.t("notFound"),
                                ok = device.adbPresent
                            )
                        }
                        Text(
                            text = if (device.adbDevices.isEmpty()) l.t("notFound")
                            else device.adbDevices.joinToString("\n"),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = if (device.adbDevices.isNotEmpty()) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily
                            ),
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                // Gateway Scan Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(icon = Icons.Filled.Lan, title = l.t("gatewayScan"))
                            StatusPill(
                                label = if (device.webAdminReachable) l.t("reachable") else l.t("unreachable"),
                                ok = device.webAdminReachable
                            )
                        }
                        if (device.activeNetworkGateway != null) {
                            Text(
                                text = "${l.t("activeGateway")}: ${device.activeNetworkGateway}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = cs.secondary
                            )
                        }
                        Text(
                            text = device.gatewayIp ?: DeviceDetector.GATEWAY_CANDIDATES.joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (device.gatewayIp != null) cs.primary else cs.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
