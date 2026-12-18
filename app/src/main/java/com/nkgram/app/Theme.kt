package com.nkgram.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Charcoal = Color(0xFF171717)
val Panel = Color(0xFF222222)
val SoftPanel = Color(0xFF2C2C2C)
val Accent = Color(0xFFB9B9B9)
val AccentWarm = Color(0xFFE0709A)
val MainText = Color(0xFFF1F1F1)
val MutedText = Color(0xFF999999)

private val NkgramDarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color.Black,
    background = Charcoal,
    onBackground = MainText,
    surface = Panel,
    onSurface = MainText,
    secondary = MutedText
)

@Composable
fun NkgramTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NkgramDarkColors, content = content)
}

@Composable
fun MatteAvatar(label: String, size: Int = 48) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(SoftPanel, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.firstOrNull()?.uppercase() ?: "?",
            color = MainText,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
