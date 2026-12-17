package com.nkgram.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object SettingsState {
    var darkTheme by mutableStateOf(true)
    var reduceAnimations by mutableStateOf(false)
    var hidePhoneNumber by mutableStateOf(true)
    var passcodeEnabled by mutableStateOf(false)
    var autoDownload by mutableStateOf(false)
    var saveToGallery by mutableStateOf(false)

    var dohUrl by mutableStateOf("https://cloudflare-dns.com/dns-query")
    var proxyHost by mutableStateOf("")
    var proxyPort by mutableStateOf("1080")
    var proxyType by mutableStateOf("SOCKS5")
}
