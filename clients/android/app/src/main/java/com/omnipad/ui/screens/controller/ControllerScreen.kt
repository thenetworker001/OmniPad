package com.omnipad.ui.screens.controller

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.omnipad.data.connection.ConnectionState
import com.omnipad.data.input.InputManager
import com.omnipad.data.model.ControllerLayout
import com.omnipad.ui.components.controls.ControlRenderer
import com.omnipad.ui.viewmodel.ConnectionViewModel

@Composable
fun ControllerScreen(
    layout: ControllerLayout,
    connectionViewModel: ConnectionViewModel,
    onExit: () -> Unit = {}
) {
    val controls = layout.controls

    val inputManager = remember {
        InputManager()
    }

    val connectionState by
    connectionViewModel.connectionState.collectAsState()

    // Reset all inputs when the app moves to the background.
    // The connection and transmitter remain active.
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                inputManager.reset()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Start transmission when connected.
    // Cancellation stops transmission when disconnected
    // or when this screen leaves composition.
    LaunchedEffect(connectionState) {
        if (connectionState is ConnectionState.Connected) {
            connectionViewModel.transmitGamepadState(inputManager)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        controls.forEach { control ->
            ControlRenderer(
                control = control,
                modifier = Modifier.fillMaxSize(),
                interactionEnabled = true,

                onButtonPressed = { button ->
                    inputManager.pressButton(button)
                },

                onButtonReleased = { button ->
                    inputManager.releaseButton(button)
                },

                onAxisValueChanged = { axis, value ->
                    inputManager.updateAxis(axis, value)
                },

                onTriggerValueChanged = { axis, value ->
                    inputManager.updateAxis(axis, value)
                }
            )
        }

        Text(
            text = "✕",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable {
                    inputManager.reset()
                    onExit()
                },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleLarge
        )
    }
}