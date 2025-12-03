package com.bluetoothlechat.presentation.chat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bluetoothlechat.common.util.EmptyFunc
import com.bluetoothlechat.common.util.ParamFunc

@Composable
fun InputBar(
    input: String,
    onInputChange: ParamFunc<String>,
    onSend: EmptyFunc
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = input,
            onValueChange = onInputChange,
            placeholder = { Text("Input message...") }
        )
        Button(onClick = { if (input.isNotBlank()) onSend() }) {
            Text("Send")
        }
    }
}
