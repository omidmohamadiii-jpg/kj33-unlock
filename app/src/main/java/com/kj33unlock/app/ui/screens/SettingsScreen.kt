package com.kj33unlock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.ui.components.SectionHeader

@Composable
fun SettingsScreen(
    localeCode: String,
    darkTheme: Boolean,
    onSelectLocale: (String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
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
            // Language Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(icon = Icons.Filled.Language, title = l.t("language"))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLocale("fa") }
                            .padding(vertical = 8.dp)
                            .testTag("lang_fa_option"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = localeCode == "fa",
                            onClick = { onSelectLocale("fa") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(l.t("persian"), style = MaterialTheme.typography.bodyLarge)
                    }
                    HorizontalDivider(color = cs.outline.copy(alpha = 0.35f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLocale("en") }
                            .padding(vertical = 8.dp)
                            .testTag("lang_en_option"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = localeCode == "en",
                            onClick = { onSelectLocale("en") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(l.t("english"), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // Theme Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTheme(!darkTheme) }
                        .padding(16.dp)
                        .testTag("theme_toggle_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            tint = cs.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(l.t("theme"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (darkTheme) l.t("dark") else l.t("light"),
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onToggleTheme,
                        modifier = Modifier.testTag("theme_switch")
                    )
                }
            }

            // About Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cs.surface),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(icon = Icons.Filled.Info, title = l.t("about"))
                    Text(
                        text = l.t("aboutBody"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}
