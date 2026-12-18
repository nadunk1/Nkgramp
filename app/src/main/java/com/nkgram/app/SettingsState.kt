package com.nkgram.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import org.json.JSONObject
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

object SettingsState {

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences("nk_settings", Context.MODE_PRIVATE)
    }

    private fun bool(key: String, def: Boolean) = object : ReadWriteProperty<Any?, Boolean> {
        private val state = mutableStateOf(prefs.getBoolean(key, def))
        override fun getValue(thisRef: Any?, property: KProperty<*>) = state.value
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) {
            state.value = value
            prefs.edit().putBoolean(key, value).apply()
        }
    }

    private fun str(key: String, def: String) = object : ReadWriteProperty<Any?, String> {
        private val state = mutableStateOf(prefs.getString(key, def) ?: def)
        override fun getValue(thisRef: Any?, property: KProperty<*>) = state.value
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
            state.value = value
            prefs.edit().putString(key, value).apply()
        }
    }

    private fun int(key: String, def: Int) = object : ReadWriteProperty<Any?, Int> {
        private val state = mutableStateOf(prefs.getInt(key, def))
        override fun getValue(thisRef: Any?, property: KProperty<*>) = state.value
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
            state.value = value
            prefs.edit().putInt(key, value).apply()
        }
    }

    // General
    var hideDividers by bool("hide_dividers", false)
    var hidePremiumInSettings by bool("hide_premium", true)
    var switchStyle by str("switch_style", "Default")
    var titleBarDecoration by str("title_bar_decoration", "Depends on date")
    var useCenteredTitle by bool("centered_title", false)
    var disableAvatarBlur by bool("disable_avatar_blur", false)
    var preferIpv6 by bool("prefer_ipv6", true)
    var dnsResolver by str("dns_resolver", "Telegram")

    // Translator
    var showTranslateButton by bool("show_translate_button", true)
    var translationProvider by str("translation_provider", "Google Translate")
    var withOriginalText by str("with_original_text", "Off")
    var targetLanguage by str("target_language", "Sinhala (Sri Lanka)")
    var aiModel by str("ai_model", "gemini-flash-latest")
    var aiApiKey by str("ai_api_key", "")
    var aiApiUrl by str("ai_api_url", "https://generativelanguage.googleapis.com/v1beta/openai")

    // Chats
    var messageTextSize by int("message_text_size", 16)
    var bubbleRadius by int("bubble_radius", 18)
    var sendByEnter by bool("send_by_enter", true)

    // Passcode
    var passcodeEnabled by bool("passcode_enabled", false)
    var passcodeHash by str("passcode_hash", "")
    var autoLock by str("auto_lock", "Immediately")

    // Turbo
    var avatarShape by str("avatar_shape", "Circle")
    var showDateInMessages by str("show_date_in_messages", "18:04")
    var photoHdr by bool("photo_hdr", true)
    var downloadSpeedBoost by bool("download_boost", true)
    var compactSize by bool("compact_size", false)
    var hideAiButton by bool("hide_ai_button", false)
    var disableComplexAnimations by bool("disable_complex_animations", true)
    var blurAndGlass by bool("blur_and_glass", true)
    var showUnreadCounters by bool("show_unread_counters", true)
    var hideAllChatsTab by bool("hide_all_chats_tab", true)

    // Experimental
    var messageFilters by bool("message_filters", true)
    var saveLastSeenDate by bool("save_last_seen_date", false)
    var toastRpcErrors by bool("toast_rpc_errors", false)
    var disableSensitiveContentFiltering by bool("no_sensitive_filter", true)
    var disableStories by bool("disable_stories", true)

    fun exportJson(): String {
        val json = JSONObject()
        prefs.all.forEach { (key, value) -> json.put(key, value) }
        return json.toString(2)
    }

    fun importJson(text: String) {
        val json = JSONObject(text)
        val editor = prefs.edit()
        json.keys().forEach { key ->
            when (val value = json.get(key)) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Double -> editor.putFloat(key, value.toFloat())
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()
    }

    fun resetAll() = prefs.edit().clear().apply()
}
