package com.kj33unlock.app.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.kj33unlock.app.data.unlock.FirmwareMethod
import com.kj33unlock.app.data.unlock.UnlockMethod
import com.kj33unlock.app.data.unlock.WebAdminMethod
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.model.CheckStatus
import com.kj33unlock.app.model.UnlockResult
import com.kj33unlock.app.ui.MainUiState
import com.kj33unlock.app.ui.components.CheckStatusBadge
import com.kj33unlock.app.ui.components.SafetyBanner
import com.kj33unlock.app.ui.theme.JetBrainsMonoFamily

@Composable
fun UnlockScreen(
    uiState: MainUiState,
    methods: List<UnlockMethod>,
    onSelectMethod: (Int) -> Unit,
    onAdminUserChange: (String) -> Unit,
    onAdminPassChange: (String) -> Unit,
    onFirmwareChange: (String, String) -> Unit,
    onToolPathChange: (String) -> Unit,
    onBackedUpChange: (Boolean) -> Unit,
    onStartUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val selectedMethod = methods[uiState.selectedMethodIndex]
    var showPass by remember { mutableStateOf(false) }

    val firmwarePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = resolveDisplayName(context, uri)
            onFirmwareChange(uri.toString(), name)
        }
    }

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
            SafetyBanner()

            Text(
                text = l.t("unlockMethod"),
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                methods.forEachIndexed { index, method ->
                    val selected = index == uiState.selectedMethodIndex
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMethod(index) }
                            .testTag("unlock_method_${method.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) cs.primaryContainer.copy(alpha = 0.7f)
                            else cs.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) cs.primary else cs.outline.copy(alpha = 0.4f)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectMethod(index) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = l.t(method.titleKey),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = l.t(method.descKey),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Planned steps preview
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
                    Text(
                        text = l.t("step"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    selectedMethod.plannedSteps.forEachIndexed { idx, stepTitle ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${idx + 1}. $stepTitle",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Method-specific inputs
            when (selectedMethod) {
                is WebAdminMethod -> {
                    OutlinedTextField(
                        value = uiState.adminUser,
                        onValueChange = onAdminUserChange,
                        label = { Text(l.t("adminUser")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_user_input")
                    )
                    OutlinedTextField(
                        value = uiState.adminPass,
                        onValueChange = onAdminPassChange,
                        label = { Text(l.t("adminPass")) },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pass_input")
                    )
                }

                is FirmwareMethod -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.firmwareDisplayName.ifEmpty { uiState.firmwareUriOrPath },
                            onValueChange = { onFirmwareChange(it, it) },
                            label = { Text(l.t("firmwareFile")) },
                            placeholder = { Text(l.t("firmwarePathHint")) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("firmware_path_input")
                        )
                        OutlinedButton(
                            onClick = { firmwarePicker.launch(arrayOf("*/*")) },
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("pick_firmware_button"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(l.t("pickFirmwareFile"))
                        }
                    }

                    OutlinedTextField(
                        value = uiState.toolPath,
                        onValueChange = onToolPathChange,
                        label = { Text(l.t("flashTool")) },
                        placeholder = { Text(l.t("flashToolHint")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flash_tool_input")
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBackedUpChange(!uiState.backedUp) },
                        color = cs.surfaceVariant.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = uiState.backedUp,
                                onCheckedChange = onBackedUpChange,
                                modifier = Modifier.testTag("backup_checkbox")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = l.t("iBackedUp"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = l.t("backupFirst"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.device == null) {
                Text(
                    text = l.t("detectFirstHint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.tertiary
                )
            }

            Button(
                onClick = onStartUnlock,
                enabled = !uiState.isUnlocking,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_unlock_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                if (uiState.isUnlocking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = cs.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("unlockRunning"))
                } else {
                    Icon(Icons.Filled.LockOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(l.t("startUnlock"), fontWeight = FontWeight.Bold)
                }
            }

            uiState.unlockResult?.let { result ->
                UnlockResultCard(result = result)
            }
        }
    }
}

@Composable
private fun UnlockResultCard(result: UnlockResult) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme
    val containerColor = if (result.verifiedOnDevice) cs.primaryContainer else cs.errorContainer
    val onContainer = if (result.verifiedOnDevice) cs.onPrimaryContainer else cs.onErrorContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            1.dp,
            if (result.verifiedOnDevice) cs.primary.copy(alpha = 0.5f) else cs.error.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (result.verifiedOnDevice) l.t("unlockVerified") else l.t("unlockNotVerified"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = onContainer
            )
            Text(
                text = result.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = onContainer
            )

            result.steps.forEach { step ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = cs.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            CheckStatusBadge(status = step.status)
                        }
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = cs.onSurfaceVariant
                        )
                        if (!step.verifiedOnDevice && step.status != CheckStatus.PASSED) {
                            Surface(
                                color = cs.tertiaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = l.t("needsVerification"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx) ?: uri.toString()
            }
        }
        uri.lastPathSegment ?: uri.toString()
    } catch (_: Exception) {
        uri.toString()
    }
}
