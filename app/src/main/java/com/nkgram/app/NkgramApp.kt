package com.nkgram.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class AppTab { EXPOSED, CHATS, CALLS, CONTACTS, SETTINGS }

@Composable
fun NkgramApp() {
    var tab by remember { mutableStateOf(AppTab.CHATS) }
    var selectedChat by remember { mutableStateOf<ChatItem?>(null) }
    val chats by ChatStore.chats.collectAsState()

    NkgramTheme {
        Surface(Modifier.fillMaxSize(), color = Charcoal) {
            if (selectedChat != null) {
                ChatDetailScreen(selectedChat!!) { selectedChat = null }
            } else {
                Scaffold(
                    containerColor = Charcoal,
                    bottomBar = {
                        NavigationBar(containerColor = Panel) {
                            NavigationBarItem(
                                selected = tab == AppTab.EXPOSED,
                                onClick = { tab = AppTab.EXPOSED },
                                icon = { Text("🔥") },
                                label = { Text("Exposed") }
                            )
                            NavigationBarItem(
                                selected = tab == AppTab.CHATS,
                                onClick = { tab = AppTab.CHATS },
                                icon = { Text("💬") },
                                label = { Text("Chats") }
                            )
                            NavigationBarItem(
                                selected = tab == AppTab.CALLS,
                                onClick = { tab = AppTab.CALLS },
                                icon = { Icon(Icons.Rounded.Call, "Calls") },
                                label = { Text("Calls") }
                            )
                            NavigationBarItem(
                                selected = tab == AppTab.CONTACTS,
                                onClick = { tab = AppTab.CONTACTS },
                                icon = { Icon(Icons.Rounded.People, "Contacts") },
                                label = { Text("Contacts") }
                            )
                            NavigationBarItem(
                                selected = tab == AppTab.SETTINGS,
                                onClick = { tab = AppTab.SETTINGS },
                                icon = { Icon(Icons.Rounded.Settings, "Settings") },
                                label = { Text("Settings") }
                            )
                        }
                    }
                ) { padding ->
                    Column(Modifier.fillMaxSize().background(Charcoal).padding(padding)) {
                        when (tab) {
                            AppTab.EXPOSED -> ChatList("Exposed", Folder.EXPOSED) { selectedChat = it }
                            AppTab.CHATS -> ChatList("Chats", Folder.CHATS) { selectedChat = it }
                            AppTab.CALLS -> Placeholder("Calls", "Recent calls will appear here.")
                            AppTab.CONTACTS -> Placeholder("Contacts", "Contacts will appear here.")
                            AppTab.SETTINGS -> SettingsScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatList(title: String, folder: Folder, onOpen: (ChatItem) -> Unit) {
    val chats by ChatStore.chats.collectAsState()
    val filtered = chats.filter { ChatStore.folderOf(it.name) == folder }

    Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(18.dp))

    LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
        if (filtered.isEmpty()) {
            item { Text("No chats here.", color = MutedText, modifier = Modifier.padding(18.dp)) }
        }
        items(filtered, key = { it.id }) { chat ->
            Row(
                Modifier.fillMaxWidth().clickable { ChatStore.openChat(chat); onOpen(chat) }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MatteAvatar(chat.name)
                Column(Modifier.weight(1f)) {
                    Text(chat.name, style = MaterialTheme.typography.titleMedium)
                    Text(chat.message, color = MutedText, maxLines = 1)
                }
                Text(chat.time, color = MutedText)
            }
        }
    }
}

@Composable
private fun Placeholder(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(18.dp))
    Text(body, color = MutedText, modifier = Modifier.padding(18.dp))
}
