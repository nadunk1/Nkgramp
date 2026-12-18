package com.nkgram.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

private enum class AppTab {
    CHATS, CALLS, CONTACTS, SETTINGS
}

@Composable
fun NkgramApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(AppTab.CHATS) }
    var selectedChat by remember { mutableStateOf<ChatItem?>(null) }

    val chats by ChatStore.chats.collectAsState()

    NkgramTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Charcoal
        ) {
            if (!isLoggedIn) {
                LoginScreen(
                    onLoginSuccess = { isLoggedIn = true }
                )
            } else if (selectedChat != null) {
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
                                icon = { Text("💬") },
                                label = { Text("Chats") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == AppTab.CALLS,
                                onClick = { selectedTab = AppTab.CALLS },
                                icon = { Text("📞") },
                                label = { Text("Calls") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == AppTab.CONTACTS,
                                onClick = { selectedTab = AppTab.CONTACTS },
                                icon = { Text("👥") },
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
                                    text = "Nkgram",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    if (chats.isEmpty()) {
                                        item {
                                            Text(
                                                text = "No chats yet.",
                                                color = MutedText,
                                                modifier = Modifier.padding(18.dp)
                                            )
                                        }
                                    }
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
                                            MatteAvatar(label = chat.name)
                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = chat.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = chat.message,
                                                    color = MutedText
                                                )
                                            }
                                            Text(
                                                text = chat.time,
                                                color = MutedText
                                            )
                                        }
                                    }
                                }
                            }

                            AppTab.CALLS -> {
                                Text(
                                    text = "Calls",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                                Text(
                                    text = "Your recent calls will appear here.",
                                    color = MutedText,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }

                            AppTab.CONTACTS -> {
                                Text(
                                    text = "Contacts",
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                                Text(
                                    text = "Your contacts will appear here.",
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

@Composable
private fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    var phoneOrUser by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nkgram Login",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = phoneOrUser,
            onValueChange = { phoneOrUser = it },
            singleLine = true,
            label = { Text("Phone or username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onLoginSuccess,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue")
        }
    }
}

@Composable
private fun MatteAvatar(label: String) {
    val initial = label.firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Panel),
        contentAlignment = Alignment.Center
    ) {
        Text(text = initial)
    }
}