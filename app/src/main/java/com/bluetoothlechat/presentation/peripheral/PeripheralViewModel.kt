package com.bluetoothlechat.presentation.peripheral

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.bluetoothlechat.domain.repository.BleRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class PeripheralViewModel @Inject constructor(private val repo: BleRepository) : ViewModel() {
    val incoming = mutableStateListOf<String>()
    val events = mutableStateListOf<String>()

    init {
        viewModelScope.launch {
            repo.incomingEvents.collectLatest {
                events += it
            }
        }

        viewModelScope.launch {
            repo.incomingMessages.collectLatest {
                incoming += it
            }
        }
    }

    fun startAdvertising() = repo.startPeripheralAdvertising()
    fun stopAdvertising() = repo.stopPeripheralAdvertising()
    fun notifyToCentral(msg: String) = repo.notifyToCentral(msg)

    override fun onCleared() {
        incoming.clear()
        events.clear()
        super.onCleared()
    }
}
