package com.vierro.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.mock.SettingsDraft
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.monoTabularTextStyle

@Composable
fun SettingsScreen(
    controller: VierroMockController,
    modifier: Modifier = Modifier,
) {
    val settings = controller.state.settings
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            LocalLanSettingsCard(
                settings = settings,
                onUpdate = controller::updateSettings,
            )
        }
        item {
            CloudOpenApiSettingsCard(
                settings = settings,
                onUpdate = controller::updateSettings,
                onTestClick = controller::runConnectionTest,
            )
        }
        item {
            KeystoreSecurityCard()
        }
    }
}

@Composable
private fun LocalLanSettingsCard(
    settings: SettingsDraft,
    onUpdate: (SettingsDraft) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Local Tuya v3.3 (TCP 6668)",
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = settings.localIp,
                onValueChange = { onUpdate(settings.copy(localIp = it)) },
                label = { Text("Device IP") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = settings.deviceId,
                onValueChange = { onUpdate(settings.copy(deviceId = it)) },
                label = { Text("Device ID (gwId)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = settings.localKeyMasked,
                onValueChange = { onUpdate(settings.copy(localKeyMasked = it)) },
                label = { Text("Local Key (Keystore)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CloudOpenApiSettingsCard(
    settings: SettingsDraft,
    onUpdate: (SettingsDraft) -> Unit,
    onTestClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Tuya Cloud OpenAPI (4G/5G Fallback)",
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = settings.cloudAccessIdMasked,
                onValueChange = { onUpdate(settings.copy(cloudAccessIdMasked = it)) },
                label = { Text("Access ID (Client ID)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = settings.cloudAccessSecretMasked,
                onValueChange = { onUpdate(settings.copy(cloudAccessSecretMasked = it)) },
                label = { Text("Access Secret (Keystore)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tuya IoT Read & Write Enabled",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Switch(
                    checked = settings.readWritePermissionGranted,
                    onCheckedChange = {
                        onUpdate(settings.copy(readWritePermissionGranted = it))
                    },
                )
            }
            TrialReminderBanner(message = settings.trialExpiryReminder)
            Button(
                onClick = onTestClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Test Connection")
            }
            Text(
                text = settings.lastTestResult,
                style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TrialReminderBanner(message: String) {
    val statusColors = LocalVierroStatusColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = statusColors.warningContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = null,
                tint = statusColors.onWarningContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = statusColors.onWarningContainer,
            )
        }
    }
}

@Composable
private fun KeystoreSecurityCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Hardware-Backed Credential Boundary",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Mock UI only in M2. In M3, keys are stored solely in " +
                        "Android Keystore / EncryptedSharedPreferences.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
