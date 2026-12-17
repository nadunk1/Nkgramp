package com.nkgram.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatItem(
    val id: Int,
    val name: String,
    val message: String,
    val time: String,
    val unread: Int = 0
)

data class ChatMessage(
    val id: Long,
    val text: String,
    val mine: Boolean,
    val time: String
)

object ChatStore {

    private val initialChats = listOf(
        ChatItem(1, "Nkgram Support", "Welcome to Nkgram", "Now", 1),
        ChatItem(2, "Friends Group", "Hello everyone", "Yesterday"),
        ChatItem(3, "Saved Messages", "Your saved messages", "Mon")
    )

    private val _chats = MutableStateFlow(initialChats)
    val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _messages =
        MutableStateFlow<List<ChatMessage>>(emptyList())

    val messages: StateFlow<List<ChatMessage>> =
        _messages.asStateFlow()

    fun openChat(chat: ChatItem) {
        _messages.value = listOf(
            ChatMessage(
                id = 1,
                text = "Welcome to ${chat.name}",
                mine = false,
                time = chat.time
            )
        )
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val newMessage = ChatMessage(
            id = System.currentTimeMillis(),
            text = text.trim(),
            mine = true,
            time = "Now"
        )

        _messages.value = _messages.value + newMessage
    }
}
