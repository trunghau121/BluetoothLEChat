package com.bluetoothlechat.presentation.chat

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluetoothlechat.domain.repository.BleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(private val repo: BleRepository): ViewModel() {
    val messages = mutableStateListOf<String>()
    var isConnected = mutableStateOf(false)

    init {
        viewModelScope.launch {
            repo.messages.collectLatest {
                messages += it
            }
        }

        viewModelScope.launch {
            repo.isConnected.collectLatest {
                isConnected.value = it
            }
        }
    }

    fun send(text: String) {
        messages += "You: $text"
        repo.send(text)
    }

    override fun onCleared() {
        messages.clear()
        super.onCleared()
    }
}

