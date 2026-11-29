package com.omnipad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omnipad.data.connection.ConnectionManager
import com.omnipad.data.connection.ConnectionState
import com.omnipad.data.connection.ServerDevice
import com.omnipad.data.connection.transport.WifiTransport
import com.omnipad.data.input.InputManager
import com.omnipad.data.network.GamepadTransmitter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ConnectionViewModel : ViewModel() {

    private val connectionManager = ConnectionManager(
        transport = WifiTransport(),
        scope = viewModelScope
    )

    val connectionState = connectionManager.connectionState

    fun connect(device: ServerDevice) {
        viewModelScope.launch {
            connectionManager.connect(device)
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            connectionManager.disconnect()
        }
    }

    suspend fun transmitGamepadState(inputManager: InputManager) {
        try {
            GamepadTransmitter(
                inputManager = inputManager,
                connectionManager = connectionManager
            ).transmit()

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {
            // ConnectionManager handles transmission errors
            // and updates connectionState accordingly.
        }
    }

    override fun onCleared() {
        connectionManager.close()
        super.onCleared()
    }
}