package com.kj33unlock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kj33unlock.app.R
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.LockStatus
import com.kj33unlock.app.ui.components.SafetyBanner
import com.kj33unlock.app.ui.components.SectionHeader
import com.kj33unlock.app.ui.components.StatusPill
import com.kj33unlock.app.ui.components.TelemetryRow
import com.kj33unlock.app.ui.theme.SpaceGroteskFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    device: DeviceInfo?,
    onNavigateConnect: () -> Unit,
    onNavigateProbe: () -> Unit,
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
            // Hero hardware banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = cs.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_modem_hero_1796526131076),
                        contentDescription = "ZLT KJ33 5G CPE",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x33040B09),
                                        Color(0xCC06110E),
                                        Color(0xF507120F)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xAA0B241E),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = l.t("chipsetBadge"),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = SpaceGroteskFamily
                                    ),
                                    color = Color(0xFF99F6E4),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (device != null) {
                                StatusPill(
                                    label = when (device.lockStatus) {
                                        LockStatus.LOCKED -> l.t("locked")
                                        LockStatus.UNLOCKED -> l.t("unlocked")
                                        LockStatus.UNKNOWN -> l.t("unknown")
                                    },
                                    ok = device.lockStatus == LockStatus.UNLOCKED,
                                    neutral = device.lockStatus == LockStatus.UNKNOWN
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "ZLT KJ33 5G CPE",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SpaceGroteskFamily
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (device == null) l.t("notConnected") else l.t("deviceStatus"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD1FAF0)
                            )
                        }
                    }
                }
            }

            // Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateConnect,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_connect_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Usb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(l.t("goToConnect"))
                }
                OutlinedButton(
                    onClick = onNavigateProbe,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_probe_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(l.t("goToProbe"))
                }
            }

            // Safety Banner
            SafetyBanner()

            // Device Status & Telemetry Card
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
                    SectionHeader(
                        icon = Icons.Filled.Router,
                        title = l.t("deviceStatus")
                    )

                    if (device == null) {
                        Text(
                            text = l.t("connectPrompt"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    } else {
                        TelemetryRow(l.t("imei"), device.imei ?: "—", mono = true)
                        HorizontalDivider(color = cs.outline.copy(alpha = 0.35f))
                        TelemetryRow(l.t("firmware"), device.firmwareVersion ?: l.t("unknown"), mono = true)
                        HorizontalDivider(color = cs.outline.copy(alpha = 0.35f))
                        TelemetryRow(l.t("carrier"), device.carrier ?: "—")
                        HorizontalDivider(color = cs.outline.copy(alpha = 0.35f))
                        TelemetryRow(l.t("gateway"), device.gatewayIp ?: "—", mono = true)

                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                label = "${l.t("usb")}: ${if (device.usbPresent) l.t("found") else l.t("notFound")}",
                                ok = device.usbPresent
                            )
                            StatusPill(
                                label = "${l.t("adb")}: ${if (device.adbPresent) l.t("found") else l.t("notFound")}",
                                ok = device.adbPresent
                            )
                            StatusPill(
                                label = "${l.t("webAdmin")}: ${if (device.webAdminReachable) l.t("reachable") else l.t("unreachable")}",
                                ok = device.webAdminReachable
                            )
                        }
                    }
                }
            }

            // Honest verification guarantee card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium),
                colors = CardDefaults.cardColors(containerColor = cs.surface),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = cs.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = l.t("honestNote"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sensors,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = l.t("chipsetBadge"),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = SpaceGroteskFamily
                                ),
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
