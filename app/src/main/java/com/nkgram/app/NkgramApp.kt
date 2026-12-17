package com.nkgram.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class AppTab {
    CHATS, CALLS, CONTACTS, SETTINGS
}

@Composable
fun NkgramApp() {
    var selectedTab by remember { mutableStateOf(AppTab.CHATS) }
    var selectedChat by remember { mutableStateOf<ChatItem?>(null) }

    val chats by ChatStore.chats.collectAsState()

    NkgramTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Charcoal
        ) {
            if (selectedChat != null) {
                ChatDetailScreen(
                    chat = selectedChat!!,
                    onBack = { selectedChat = null }
                )
            } else {
                Scaffold(
                    containerColor = Charcoal,
                    bottomBar = {
                        NavigationBar(
                            containerColor = Panel
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == AppTab.CHATS,
                                onClick = { selectedTab = AppTab.CHATS },
                                icon = { Text("●") },
                                label = { Text("Chats") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == AppTab.CALLS,
                                onClick = { selectedTab = AppTab.CALLS },
                                icon = { Text("☎") },
                                label = { Text("Calls") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == AppTab.CONTACTS,
                                onClick = { selectedTab = AppTab.CONTACTS },
                                icon = { Text("♙") },
                                label = { Text("Contacts") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == AppTab.SETTINGS,
                                onClick = { selectedTab = AppTab.SETTINGS },
                                icon = { Text("⚙") },
                                label = { Text("Settings") }
                            )
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Charcoal)
                            .padding(padding)
                    ) {
                        when (selectedTab) {
                            AppTab.CHATS -> {
                                Text(
                                    "Nkgram",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )

                                LazyColumn {
                                    items(chats, key = { it.id }) { chat ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    ChatStore.openChat(chat)
                                                    selectedChat = chat
                                                }
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            MatteAvatar()

                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    chat.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    chat.message,
                                                    color = MutedText
                                                )
                                            }

                                            Text(
                                                chat.time,
                                                color = MutedText
                                            )
                                        }
                                    }
                                }
                            }

                            AppTab.CALLS -> {
                                Text(
                                    "Calls",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                                Text(
                                    "Your recent calls will appear here.",
                                    color = MutedText,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }

                            AppTab.CONTACTS -> {
                                Text(
                                    "Contacts",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                                Text(
                                    "Your contacts will appear here.",
                                    color = MutedText,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }

                            AppTab.SETTINGS -> {
                                SettingsScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
