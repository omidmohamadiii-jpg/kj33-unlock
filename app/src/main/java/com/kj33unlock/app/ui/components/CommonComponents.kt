package com.kj33unlock.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.ui.theme.JetBrainsMonoFamily

@Composable
fun SafetyBanner(modifier: Modifier = Modifier) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cs.errorContainer),
        border = BorderStroke(1.dp, cs.error.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = l.t("safetyTitle"),
                tint = cs.error,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = l.t("safetyTitle"),
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onErrorContainer,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = l.t("safetyBody"),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onErrorContainer.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    neutral: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val bg: Color
    val fg: Color
    val icon: ImageVector
    when {
        neutral -> {
            bg = cs.surfaceVariant
            fg = cs.onSurfaceVariant
            icon = Icons.Filled.HourglassEmpty
        }
        ok -> {
            bg = cs.primaryContainer
            fg = cs.onPrimaryContainer
            icon = Icons.Filled.CheckCircle
        }
        else -> {
            bg = cs.surfaceVariant
            fg = cs.onSurfaceVariant
            icon = Icons.Filled.Cancel
        }
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (ok) cs.primary else fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CheckStatusBadge(status: CheckStatus) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme
    val (bg, fg, icon, label) = when (status) {
        CheckStatus.PASSED -> Quad(cs.primaryContainer, cs.primary, Icons.Filled.CheckCircle, l.t("passed"))
        CheckStatus.FAILED -> Quad(cs.errorContainer, cs.error, Icons.Filled.Cancel, l.t("failed"))
        CheckStatus.SKIPPED -> Quad(cs.tertiaryContainer, cs.tertiary, Icons.Filled.SkipNext, l.t("skipped"))
        CheckStatus.RUNNING -> Quad(cs.secondaryContainer, cs.secondary, Icons.Filled.HourglassEmpty, l.t("running"))
        CheckStatus.PENDING -> Quad(cs.surfaceVariant, cs.onSurfaceVariant, Icons.Filled.HourglassEmpty, l.t("pending"))
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun TelemetryRow(
    label: String,
    value: String,
    mono: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurface
        )
    }
}

@Composable
fun SectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
