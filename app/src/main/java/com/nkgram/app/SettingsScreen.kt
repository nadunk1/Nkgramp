package com.nkgram.app

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.security.MessageDigest

private data class Entry(val title: String, val route: String, val icon: ImageVector)

private val LocalHideDividers = compositionLocalOf { false }

@Composable
fun SettingsScreen() {
    var route by rememberSaveable { mutableStateOf("main") }
    when (route) {
        "general" -> GeneralSettings { route = "main" }
        "translator" -> TranslatorSettings { route = "main" }
        "chats" -> ChatSettings { route = "main" }
        "passcode" -> PasscodeSettings { route = "main" }
        "turbo" -> TurboSettings { route = "main" }
        "experimental" -> ExperimentalSettings { route = "main" }
        "about" -> AboutSettings { route = "main" }
        else -> MainSettings { route = it }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    CompositionLocalProvider(LocalHideDividers provides SettingsState.hideDividers) {
        Scaffold(
            containerColor = Charcoal,
            topBar = {
                TopAppBar(
                    title = { Text(title, maxLines = 1) },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                            }
                        }
                    },
                    actions = actions,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Charcoal,
                        titleContentColor = MainText,
                        navigationIconContentColor = MutedText,
                        actionIconContentColor = MutedText
                    )
                )
            }
        ) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Charcoal)
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp)
            ) { content() }
        }
    }
}

@Composable
private fun Section(text: String) {
    Text(
        text = text.uppercase(),
        color = MutedText,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(start = 22.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
private fun Divider2() {
    if (!LocalHideDividers.current) {
        HorizontalDivider(modifier = Modifier.padding(start = 18.dp), color = SoftPanel)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = MainText)
            if (subtitle != null) Text(subtitle, color = MutedText, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Charcoal, checkedTrackColor = Accent)
        )
    }
    Divider2()
}

@Composable
private fun NavRow(title: String, subtitle: String? = null, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MutedText, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = MainText)
            if (subtitle != null) Text(subtitle, color = MutedText, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = MutedText)
    }
    Divider2()
}

@Composable
private fun ValueRow(title: String, value: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = MainText, modifier = Modifier.weight(1f))
        if (value != null) Text(value, color = MutedText)
    }
    Divider2()
}

@Composable
private fun DropdownRow(title: String, value: String, options: List<String>, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ValueRow(title, value) { open = true }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            containerColor = Panel,
            title = { Text(title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    options.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onSelect(option); open = false }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(option == value, { onSelect(option); open = false })
                            Text(option, color = MainText, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TextRow(title: String, value: String, password: Boolean = false, onChange: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(value) }
    ValueRow(title, if (value.isBlank()) "—" else if (password) "••••••" else value) {
        draft = value; open = true
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            containerColor = Panel,
            title = { Text(title) },
            text = { OutlinedTextField(draft, { draft = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { TextButton(onClick = { onChange(draft); open = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Chips(title: String, value: String, options: List<String>, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(title, color = MainText)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val selected = option == value
                Text(
                    option,
                    color = if (selected) Charcoal else MainText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .background(if (selected) Accent else SoftPanel, MaterialTheme.shapes.small)
                        .clickable { onSelect(option) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
    Divider2()
}

@Composable
private fun MainSettings(onOpen: (String) -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    val entries = listOf(
        Entry("General", "general", Icons.Rounded.Settings),
        Entry("Translator", "translator", Icons.Rounded.Translate),
        Entry("Chats", "chats", Icons.Rounded.ChatBubbleOutline),
        Entry("Passcode", "passcode", Icons.Rounded.Key),
        Entry("Turbo", "turbo", Icons.Rounded.RocketLaunch),
        Entry("Experimental", "experimental", Icons.Rounded.StarBorder)
    )

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { it.write(SettingsState.exportJson().toByteArray()) }
            Toast.makeText(context, "Exported", Toast.LENGTH_SHORT).show()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.use {
                SettingsState.importJson(it.readBytes().decodeToString())
            }
            Toast.makeText(context, "Imported, restarting…", Toast.LENGTH_SHORT).show()
            restartApp(context)
        }
    }

    SettingsScaffold(
        title = "N-Settings",
        actions = { IconButton(onClick = { confirmReset = true }) { Icon(Icons.Rounded.Refresh, "Reset") } }
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            placeholder = { Text("Search settings", color = MutedText) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true
        )
        entries.filter { query.isBlank() || it.title.contains(query, true) }.forEach {
            NavRow(it.title, icon = it.icon) { onOpen(it.route) }
        }
        Section("Backup")
        NavRow("Export Settings", "Save to JSON file", Icons.Rounded.Upload) {
            exportLauncher.launch("nkgram-settings.json")
        }
        NavRow("Import Settings", "Restore from JSON file", Icons.Rounded.Download) {
            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        }
        Section("App")
        NavRow("Reset Settings", "Restore every option", Icons.Rounded.Refresh) { confirmReset = true }
        NavRow("Restart App", icon = Icons.Rounded.RestartAlt) { restartApp(context) }
        NavRow("About", "Nkgram 1.0.0", Icons.Rounded.Info) { onOpen("about") }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Panel,
            title = { Text("Reset settings?") },
            text = { Text("Everything goes back to default.", color = MutedText) },
            confirmButton = {
                TextButton(onClick = {
                    SettingsState.resetAll(); confirmReset = false; restartApp(context)
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun GeneralSettings(onBack: () -> Unit) {
    SettingsScaffold("General", onBack) {
        Section("Appearance")
        SwitchRow("Hide Dividers", checked = SettingsState.hideDividers) { SettingsState.hideDividers = it }
        SwitchRow("Hide Premium in Settings", checked = SettingsState.hidePremiumInSettings) { SettingsState.hidePremiumInSettings = it }
        DropdownRow("Switch Style", SettingsState.switchStyle, listOf("Default", "Material", "iOS")) { SettingsState.switchStyle = it }
        DropdownRow("Title Bar Decoration", SettingsState.titleBarDecoration, listOf("Depends on date", "Off")) { SettingsState.titleBarDecoration = it }
        SwitchRow("Use Centered Title", checked = SettingsState.useCenteredTitle) { SettingsState.useCenteredTitle = it }
        Section("Blur")
        SwitchRow("Disable Avatar Blur", checked = SettingsState.disableAvatarBlur) { SettingsState.disableAvatarBlur = it }
        Section("Connections")
        SwitchRow("Prefer IPv6", checked = SettingsState.preferIpv6) { SettingsState.preferIpv6 = it }
        DropdownRow("DNS Resolver", SettingsState.dnsResolver, listOf("Telegram", "System", "Custom DoH")) { SettingsState.dnsResolver = it }
    }
}

@Composable
private fun TranslatorSettings(onBack: () -> Unit) {
    SettingsScaffold("Translator", onBack) {
        SwitchRow("Show Translate Button", checked = SettingsState.showTranslateButton) { SettingsState.showTranslateButton = it }
        DropdownRow("Translation Provider", SettingsState.translationProvider, listOf("Google Translate", "DeepL", "AI")) { SettingsState.translationProvider = it }
        DropdownRow("With Original Text", SettingsState.withOriginalText, listOf("Off", "Below", "Above")) { SettingsState.withOriginalText = it }
        Section("Languages")
        DropdownRow("Target Language", SettingsState.targetLanguage, listOf("Sinhala (Sri Lanka)", "English", "Tamil", "Auto")) { SettingsState.targetLanguage = it }
        Section("AI Translator")
        TextRow("Model", SettingsState.aiModel) { SettingsState.aiModel = it }
        TextRow("API Key", SettingsState.aiApiKey, password = true) { SettingsState.aiApiKey = it }
        TextRow("API URL", SettingsState.aiApiUrl) { SettingsState.aiApiUrl = it }
    }
}

@Composable
private fun ChatSettings(onBack: () -> Unit) {
    SettingsScaffold("Chats", onBack) {
        Section("Text")
        Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text("Message text size — ${SettingsState.messageTextSize}sp", color = MainText)
            Slider(
                value = SettingsState.messageTextSize.toFloat(),
                onValueChange = { SettingsState.messageTextSize = it.toInt() },
                valueRange = 12f..24f, steps = 11
            )
        }
        Divider2()
        Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text("Bubble corner radius — ${SettingsState.bubbleRadius}dp", color = MainText)
            Slider(
                value = SettingsState.bubbleRadius.toFloat(),
                onValueChange = { SettingsState.bubbleRadius = it.toInt() },
                valueRange = 0f..26f, steps = 25
            )
        }
        Divider2()
        Section("Behaviour")
        SwitchRow("Send with Enter", checked = SettingsState.sendByEnter) { SettingsState.sendByEnter = it }
    }
}

@Composable
private fun PasscodeSettings(onBack: () -> Unit) {
    val context = LocalContext.current
    var dialog by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }

    SettingsScaffold("Passcode", onBack) {
        SwitchRow("Passcode Lock", "Ask for a PIN at launch", SettingsState.passcodeEnabled) { enabled ->
            if (enabled && SettingsState.passcodeHash.isBlank()) dialog = true
            else SettingsState.passcodeEnabled = enabled
        }
        ValueRow("Change Passcode", if (SettingsState.passcodeHash.isBlank()) "Not set" else "Set") { dialog = true }
        DropdownRow("Auto Lock", SettingsState.autoLock, listOf("Immediately", "1 minute", "5 minutes")) { SettingsState.autoLock = it }
    }

    if (dialog) {
        AlertDialog(
            onDismissRequest = { dialog = false },
            containerColor = Panel,
            title = { Text("Enter new PIN") },
            text = {
                OutlinedTextField(pin, { if (it.length <= 8) pin = it.filter(Char::isDigit) }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pin.length >= 4) {
                        SettingsState.passcodeHash = sha256(pin)
                        SettingsState.passcodeEnabled = true
                        pin = ""; dialog = false
                        Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(context, "Min 4 digits", Toast.LENGTH_SHORT).show()
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { dialog = false }) { Text("Cancel") } }
        )
    }
}

private fun sha256(value: String): String =
    MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

@Composable
private fun TurboSettings(onBack: () -> Unit) {
    SettingsScaffold("Turbo", onBack) {
        Section("Avatar")
        Chips("Avatar shape", SettingsState.avatarShape, listOf("Square", "Almost square", "Rounded", "Circle")) { SettingsState.avatarShape = it }
        Section("Media")
        DropdownRow("Show date in messages", SettingsState.showDateInMessages, listOf("Off", "18:04", "04.18")) { SettingsState.showDateInMessages = it }
        SwitchRow("Photo HDR", checked = SettingsState.photoHdr) { SettingsState.photoHdr = it }
        Section("Network")
        SwitchRow("Download speed boost", checked = SettingsState.downloadSpeedBoost) { SettingsState.downloadSpeedBoost = it }
        Section("Appearance")
        SwitchRow("Compact size", checked = SettingsState.compactSize) { SettingsState.compactSize = it }
        SwitchRow("Hide AI button", checked = SettingsState.hideAiButton) { SettingsState.hideAiButton = it }
        SwitchRow("Disable complex animations", checked = SettingsState.disableComplexAnimations) { SettingsState.disableComplexAnimations = it }
        SwitchRow("Blur and glass", checked = SettingsState.blurAndGlass) { SettingsState.blurAndGlass = it }
        Section("Chat Settings")
        SwitchRow("Show unread counters", checked = SettingsState.showUnreadCounters) { SettingsState.showUnreadCounters = it }
        SwitchRow("Hide All Chats tab", checked = SettingsState.hideAllChatsTab) { SettingsState.hideAllChatsTab = it }
    }
}

@Composable
private fun ExperimentalSettings(onBack: () -> Unit) {
    SettingsScaffold("Experimental", onBack) {
        Section("AyuMoments")
        SwitchRow("Message filters", checked = SettingsState.messageFilters) { SettingsState.messageFilters = it }
        SwitchRow("Save last seen date", checked = SettingsState.saveLastSeenDate) { SettingsState.saveLastSeenDate = it }
        Section("Other")
        SwitchRow("Toast RPC errors", checked = SettingsState.toastRpcErrors) { SettingsState.toastRpcErrors = it }
        SwitchRow("Disable sensitive content filtering", checked = SettingsState.disableSensitiveContentFiltering) { SettingsState.disableSensitiveContentFiltering = it }
        Section("Story")
        SwitchRow("Disable stories", checked = SettingsState.disableStories) { SettingsState.disableStories = it }
    }
}

@Composable
private fun AboutSettings(onBack: () -> Unit) {
    SettingsScaffold("About", onBack) {
        Column(Modifier.padding(22.dp)) {
            Text("Nkgram", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Version 1.0.0", color = MutedText, modifier = Modifier.padding(top = 4.dp))
            Text("com.nkgram.app", color = MutedText)
            Text("Personal build. Settings stay on this device.", color = MutedText, modifier = Modifier.padding(top = 16.dp))
        }
    }
}
