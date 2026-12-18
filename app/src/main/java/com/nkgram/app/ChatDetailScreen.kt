package com.nkgram.app

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult

data class Bubble(val text: String, val mine: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(chat: ChatItem, onBack: () -> Unit) {
    val context = LocalContext.current
    val bubbles = remember {
        mutableStateListOf(
            Bubble("mokada karanne", false),
            Bubble("weda", true),
            Bubble(chat.message, false)
        )
    }
    var input by remember { mutableStateOf("") }
    var translated by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        PhotoStore.add(uri)
        Toast.makeText(context, "Photo added", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        containerColor = Charcoal,
        topBar = {
            TopAppBar(
                title = { Column { Text(chat.name, maxLines = 1); Text("online", color = MutedText, style = MaterialTheme.typography.bodySmall) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                actions = {
                    if (SettingsState.showTranslateButton) {
                        IconButton(onClick = { translated = !translated }) {
                            Icon(Icons.Rounded.Translate, "Translate",
                                tint = if (translated) Accent else MutedText)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Charcoal, titleContentColor = MainText)
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().background(Panel).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { picker.launch("image/*") }) {
                    Icon(Icons.Rounded.AttachFile, "Attach", tint = MutedText)
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message", color = MutedText) },
                    maxLines = 4
                )
                IconButton(onClick = {
                    if (input.isNotBlank()) {
                        bubbles.add(Bubble(input, true))
                        ChatStore.send(chat.id, input)
                        input = ""
                    }
                }) { Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = Accent) }
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(bubbles) { bubble ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (bubble.mine) Arrangement.End else Arrangement.Start
                ) {
                    Text(
                        text = if (translated && !bubble.mine) "[SI] ${bubble.text}" else bubble.text,
                        color = MainText,
                        fontSize = SettingsState.messageTextSize.sp(),
                        modifier = Modifier
                            .background(
                                if (bubble.mine) SoftPanel else Panel,
                                RoundedCornerShape(SettingsState.bubbleRadius.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            if (PhotoStore.photos.isNotEmpty()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhotoStore.photos.take(6).forEach { uri ->
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    modifier = Modifier.size(90.dp).clickable {
                                        PhotoStore.copyToCache(context, uri)
                                        Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                Icon(
                                    Icons.Rounded.Download, "Save", tint = MainText,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Int.sp() = androidx.compose.ui.unit.TextUnit(
    this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp
)
