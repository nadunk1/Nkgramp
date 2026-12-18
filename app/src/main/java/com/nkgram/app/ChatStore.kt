package com.nkgram.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

enum class Folder { EXPOSED, CHATS }

data class ChatItem(
    val id: Long,
    val name: String,
    val message: String,
    val time: String,
    val isGroup: Boolean = false
)

object ChatStore {

    private val seed = listOf(
        ChatItem(1, "Exposed Group One", "Arun: link eka danna", "18:02", true),
        ChatItem(2, "Work Group", "Nimal: report eka iwara", "17:41", true),
        ChatItem(3, "Exposed Deals", "kasun: 50% off", "17:12", true),
        ChatItem(4, "Amma", "kanna baa gya", "16:55"),
        ChatItem(5, "Saved Messages", "notes", "12:30"),
        ChatItem(6, "Family exposed", "akka: photo danna", "11:04", true)
    )

    private val _chats = MutableStateFlow(seed)
    val chats: StateFlow<List<ChatItem>> = _chats

    fun folderOf(name: String): Folder =
        if (name.lowercase(Locale.ROOT).contains("exposed")) Folder.EXPOSED else Folder.CHATS

    fun inFolder(folder: Folder): List<ChatItem> = _chats.value.filter { folderOf(it.name) == folder }

    fun exposedCount(): Int = _chats.value.count { folderOf(it.name) == Folder.EXPOSED }

    fun rename(id: Long, newName: String) {
        _chats.value = _chats.value.map { if (it.id == id) it.copy(name = newName) else it }
    }

    fun openChat(chat: ChatItem) { /* demo */ }

    fun send(chatId: Long, text: String) {
        _chats.value = _chats.value.map {
            if (it.id == chatId) it.copy(message = text, time = "now") else it
        }
    }
}
