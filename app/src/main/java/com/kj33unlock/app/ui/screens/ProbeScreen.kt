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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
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
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.model.ProbeResult
import com.kj33unlock.app.ui.components.CheckStatusBadge
import com.kj33unlock.app.ui.components.SectionHeader
import com.kj33unlock.app.ui.theme.JetBrainsMonoFamily

@Composable
fun ProbeScreen(
    probeResult: ProbeResult?,
    isProbing: Boolean,
    onRunProbe: () -> Unit,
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
                text = l.t("probeDesc"),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant
            )

            Button(
                onClick = onRunProbe,
                enabled = !isProbing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("run_probe_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isProbing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = cs.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("probeRunning"))
                } else {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("runProbe"), fontWeight = FontWeight.Bold)
                }
            }

            if (probeResult != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = cs.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${l.t("probeDone")} — ${probeResult.passedCount}/${probeResult.checks.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                probeResult.checks.forEach { check ->
                    val title = when (check.name) {
                        "usb" -> l.t("usbDevices")
                        "adb" -> l.t("adbDevices")
                        "gateway" -> l.t("gatewayScan")
                        "webAdmin" -> l.t("webAdminEndpoints")
                        else -> check.name
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = cs.surfaceVariant.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.45f)),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface
                                )
                                CheckStatusBadge(status = check.status)
                            }
                            SelectionContainer {
                                Text(
                                    text = check.detail,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Probe guide card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cs.surface),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.4f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(icon = Icons.Filled.MenuBook, title = l.t("probeGuideTitle"))
                    Text(
                        text = l.t("probeGuideBody"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}
