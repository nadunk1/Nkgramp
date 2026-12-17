package com.nkgram.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Nkgram Settings",
            style = MaterialTheme.typography.headlineSmall
        )

        SettingSwitch(
            "Dark Theme",
            SettingsState.darkTheme
        ) { SettingsState.darkTheme = it }

        SettingSwitch(
            "Reduce Animations",
            SettingsState.reduceAnimations
        ) { SettingsState.reduceAnimations = it }

        Divider()

        Text("Privacy & Security")

        SettingSwitch(
            "Hide Phone Number",
            SettingsState.hidePhoneNumber
        ) { SettingsState.hidePhoneNumber = it }

        SettingSwitch(
            "Passcode Lock",
            SettingsState.passcodeEnabled
        ) { SettingsState.passcodeEnabled = it }

        Divider()

        Text("Storage")

        SettingSwitch(
            "Auto Download",
            SettingsState.autoDownload
        ) { SettingsState.autoDownload = it }

        SettingSwitch(
            "Save to Gallery",
            SettingsState.saveToGallery
        ) { SettingsState.saveToGallery = it }

        Divider()

        Text("DNS over HTTPS")

        OutlinedTextField(
            value = SettingsState.dohUrl,
            onValueChange = { SettingsState.dohUrl = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("DoH URL") },
            singleLine = true
        )

        Button(
            onClick = {
                SettingsState.dohUrl =
                    "https://cloudflare-dns.com/dns-query"
            }
        ) {
            Text("Cloudflare DNS")
        }

        Divider()

        Text("Proxy Settings")

        OutlinedTextField(
            value = SettingsState.proxyHost,
            onValueChange = { SettingsState.proxyHost = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Proxy Host") },
            singleLine = true
        )

        OutlinedTextField(
            value = SettingsState.proxyPort,
            onValueChange = { SettingsState.proxyPort = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Proxy Port") },
            singleLine = true
        )

        OutlinedTextField(
            value = SettingsState.proxyType,
            onValueChange = { SettingsState.proxyType = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Proxy Type") },
            singleLine = true
        )

        Text(
            "These DNS and proxy fields are configuration placeholders. " +
                "They do not change the app's network connection yet."
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
