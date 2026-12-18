package com.omnipad.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omnipad.data.connection.ConnectionManager
import com.omnipad.data.connection.ConnectionState
import com.omnipad.data.connection.ServerDevice
import com.omnipad.data.connection.transport.WifiTransport
import com.omnipad.data.input.InputManager
import com.omnipad.data.network.GamepadTransmitter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ConnectionViewModel : ViewModel() {

    private val connectionManager = ConnectionManager(
        transport = WifiTransport(),
        scope = viewModelScope
    )

    val connectionState = connectionManager.connectionState

    private val _unexpectedError = MutableStateFlow<String?>(null)
    val unexpectedError = _unexpectedError.asStateFlow()

    private val transmissionMutex = Mutex()

    private var transmissionJob: Job? = null
    private var transmissionStoppingJob: Job? = null
    private var transmissionBlocked = false

    fun connect(device: ServerDevice) {
        launchConnectionOperation("connect") {
            connectionManager.connect(device)

            if (connectionState.value is ConnectionState.Connected) {
                transmissionMutex.withLock {
                    transmissionBlocked = false
                }
            }
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            _unexpectedError.value = null

            try {
                // Block new transmissions and finish existing cleanup.
                stopGamepadTransmission(
                    blockTransmission = true
                )

                // Only disconnect after the final neutral packet attempt.
                connectionManager.disconnect()

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                reportUnexpectedError("disconnect", error)
            }
        }
    }

    private fun launchConnectionOperation(
        operation: String,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _unexpectedError.value = null

            try {
                block()

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                reportUnexpectedError(operation, error)
            }
        }
    }

    suspend fun transmitGamepadState(inputManager: InputManager) {
        _unexpectedError.value = null

        val job = startGamepadTransmission(inputManager) ?: return

        try {
            // Keep the screen's LaunchedEffect alive.
            job.join()

        } finally {
            // Screen cancellation must finish transmitter cleanup.
            withContext(NonCancellable) {
                stopGamepadTransmission(expectedJob = job)
            }
        }
    }

    private suspend fun startGamepadTransmission(
        inputManager: InputManager
    ): Job? {
        while (true) {
            val result = transmissionMutex.withLock {
                if (
                    transmissionBlocked ||
                    connectionState.value !is ConnectionState.Connected
                ) {
                    return@withLock StartResult.Blocked
                }

                val stoppingJob = transmissionStoppingJob

                if (stoppingJob != null) {
                    return@withLock StartResult.Wait(stoppingJob)
                }

                val currentJob = transmissionJob

                if (currentJob?.isActive == true) {
                    return@withLock StartResult.Run(currentJob)
                }

                val newJob = viewModelScope.launch {
                    runGamepadTransmission(inputManager)
                }

                transmissionJob = newJob

                StartResult.Run(newJob)
            }

            when (result) {
                StartResult.Blocked -> return null

                is StartResult.Run -> return result.job

                is StartResult.Wait -> {
                    result.job.join()

                    transmissionMutex.withLock {
                        if (transmissionStoppingJob === result.job) {
                            transmissionStoppingJob = null
                        }
                    }
                }
            }
        }
    }

    private suspend fun stopGamepadTransmission(
        expectedJob: Job? = null,
        blockTransmission: Boolean = false
    ) {
        val job = transmissionMutex.withLock {
            if (blockTransmission) {
                transmissionBlocked = true
            }

            val currentJob = transmissionJob
            val stoppingJob = transmissionStoppingJob

            if (expectedJob != null) {
                if (currentJob !== expectedJob &&
                    stoppingJob !== expectedJob
                ) {
                    return@withLock null
                }
            }

            if (currentJob != null) {
                transmissionJob = null
                transmissionStoppingJob = currentJob
                currentJob.cancel()
                currentJob
            } else {
                stoppingJob
            }
        }

        // Crucially, join happens OUTSIDE transmissionMutex.
        job?.join()

        if (job != null) {
            transmissionMutex.withLock {
                if (transmissionStoppingJob === job) {
                    transmissionStoppingJob = null
                }
            }
        }
    }

    private suspend fun runGamepadTransmission(
        inputManager: InputManager
    ) {
        try {
            GamepadTransmitter(
                inputManager = inputManager,
                connectionManager = connectionManager
            ).transmit()

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {
            if (connectionState.value !is ConnectionState.Error) {
                reportUnexpectedError("gamepad transmission", error)
            }
        }
    }

    private fun reportUnexpectedError(
        operation: String,
        error: Exception
    ) {
        Log.e(TAG, "Unexpected error during $operation.", error)

        _unexpectedError.value =
            error.message ?: "An unexpected error occurred."
    }

    override fun onCleared() {
        transmissionJob?.cancel()
        transmissionStoppingJob?.cancel()

        connectionManager.close()

        super.onCleared()
    }

    private sealed interface StartResult {
        data object Blocked : StartResult

        data class Run(
            val job: Job
        ) : StartResult

        data class Wait(
            val job: Job
        ) : StartResult
    }

    private companion object {
        const val TAG = "OmniPadConnectionVM"
    }
}