package com.bluetoothlechat.presentation.chat.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement

@Composable
fun MessageList(messages: List<String>, listState: LazyListState) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(messages) { _, msg ->
            val isMe = msg.startsWith("You:")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.Bottom
            ) {
                if (!isMe) {
                    ChatAvatar("B", false)
                    Spacer(Modifier.width(6.dp))
                }

                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(250)) + slideInVertically(tween(250))
                ) {
                    ChatBubble(msg, isMe)
                }

                if (isMe) {
                    Spacer(Modifier.width(6.dp))
                    ChatAvatar("A", true)
                }
            }
        }
    }
}