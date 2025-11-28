package com.bluetoothlechat.presentation.chat.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatBubble(text: String, isMe: Boolean) {
    Surface(
        color = if (isMe)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surfaceVariant,
        shape = if (isMe) bubbleShapeMe() else bubbleShapeOther(),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.widthIn(max = 260.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}