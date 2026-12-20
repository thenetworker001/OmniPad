package com.omnipad.ui.screens.connection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.omnipad.data.connection.ConnectionState
import com.omnipad.data.connection.ServerDevice
import com.omnipad.data.connection.TransportType
import com.omnipad.data.connection.WifiAddress
import com.omnipad.ui.theme.*
import com.omnipad.ui.viewmodel.ConnectionViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private enum class ConnectionMethod {
    WIFI, USB, BLUETOOTH
}

private enum class WifiConnectionMode {
    SCAN, MANUAL
}

@Composable
fun ConnectionScreen(
    connectionViewModel: ConnectionViewModel,
    onBack: () -> Unit
) {
    var selectedMethod by remember {
        mutableStateOf(ConnectionMethod.WIFI)
    }

    var selectedWifiMode by remember {
        mutableStateOf(WifiConnectionMode.SCAN)
    }

    var serverAddress by remember {
        mutableStateOf("")
    }

    var serverPort by remember {
        mutableStateOf("5005")
    }

    var inputError by remember {
        mutableStateOf<String?>(null)
    }

    val connectionState by
    connectionViewModel.connectionState.collectAsStateWithLifecycle()

    val isConnected = connectionState is ConnectionState.Connected

    val isConnecting =
        connectionState is ConnectionState.Connecting ||
                connectionState is ConnectionState.Reconnecting ||
                connectionState is ConnectionState.Disconnecting

    val connectionStatus = when (val state = connectionState) {
        ConnectionState.Disconnected -> "Not Connected"

        is ConnectionState.Connecting -> "Connecting..."

        is ConnectionState.Connected ->
            "Connected to ${state.connection.deviceName}"

        is ConnectionState.Reconnecting -> "Reconnecting..."

        is ConnectionState.Disconnecting -> "Disconnecting..."

        is ConnectionState.Error -> "Connection Error: ${state.message}"
    }

    val statusColor = when (connectionState) {
        is ConnectionState.Connected ->
            MaterialTheme.colorScheme.primary

        is ConnectionState.Connecting,
        is ConnectionState.Reconnecting,
        is ConnectionState.Disconnecting ->
            MaterialTheme.colorScheme.tertiary

        is ConnectionState.Error ->
            MaterialTheme.colorScheme.error

        ConnectionState.Disconnected ->
            OmniRed
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = OmniTextPrimary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Connection",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OmniTextPrimary
            )
        }

        // Connection Status
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = OmniSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CONNECTION STATUS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OmniTextSecondary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(statusColor, RoundedCornerShape(50))
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = connectionStatus,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OmniTextPrimary
                    )
                }

                if (isConnected) {
                    OutlinedButton(
                        onClick = {
                            connectionViewModel.disconnect()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isConnecting
                    ) {
                        Text("Disconnect")
                    }
                }
            }
        }

        // Connection Method Selection
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CONNECTION METHOD",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OmniTextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConnectionMethodButton(
                    text = "Wi-Fi",
                    selected = selectedMethod == ConnectionMethod.WIFI,
                    onClick = {
                        selectedMethod = ConnectionMethod.WIFI
                    },
                    modifier = Modifier.weight(1f)
                )

                ConnectionMethodButton(
                    text = "USB",
                    selected = selectedMethod == ConnectionMethod.USB,
                    onClick = {
                        selectedMethod = ConnectionMethod.USB
                    },
                    modifier = Modifier.weight(1f)
                )

                ConnectionMethodButton(
                    text = "Bluetooth",
                    selected = selectedMethod == ConnectionMethod.BLUETOOTH,
                    onClick = {
                        selectedMethod = ConnectionMethod.BLUETOOTH
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Connection Options
        when (selectedMethod) {

            ConnectionMethod.WIFI -> {

                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "CONNECT USING",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = OmniTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ConnectionMethodButton(
                            text = "Scan",
                            selected = selectedWifiMode == WifiConnectionMode.SCAN,
                            onClick = {
                                selectedWifiMode = WifiConnectionMode.SCAN
                            },
                            modifier = Modifier.weight(1f)
                        )

                        ConnectionMethodButton(
                            text = "Manual",
                            selected = selectedWifiMode == WifiConnectionMode.MANUAL,
                            onClick = {
                                selectedWifiMode = WifiConnectionMode.MANUAL
                                inputError = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    when (selectedWifiMode) {

                        // Scan for Servers
                        WifiConnectionMode.SCAN -> {

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = OmniSurface
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Find Servers",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OmniTextPrimary
                                    )

                                    Text(
                                        text = "Search your local Wi-Fi network for computers running the OmniPad server.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OmniTextSecondary
                                    )

                                    Button(
                                        onClick = {
                                            // Server discovery will be implemented later.
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = false,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Scan for Servers")
                                    }

                                    Text(
                                        text = "Automatic server discovery is coming soon. You can connect manually in the meantime.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OmniTextSecondary
                                    )
                                }
                            }
                        }

                        // Manual Connection
                        WifiConnectionMode.MANUAL -> {

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = OmniSurface
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = "Manual Connection",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OmniTextPrimary
                                    )

                                    Text(
                                        text = "Enter the IP address and port of your OmniPad Linux server.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OmniTextSecondary
                                    )

                                    OutlinedTextField(
                                        value = serverAddress,
                                        onValueChange = {
                                            serverAddress = it
                                            inputError = null
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = {
                                            Text("Server IP Address")
                                        },
                                        placeholder = {
                                            Text("192.168.1.100")
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Uri
                                        )
                                    )

                                    OutlinedTextField(
                                        value = serverPort,
                                        onValueChange = {
                                            serverPort = it.filter { char ->
                                                char.isDigit()
                                            }
                                            inputError = null
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = {
                                            Text("Port")
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number
                                        )
                                    )

                                    if (inputError != null) {
                                        Text(
                                            text = inputError!!,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Button(
                                        onClick = {

                                            val host = serverAddress.trim()
                                            val port = serverPort.toIntOrNull()

                                            when {
                                                host.isBlank() -> {
                                                    inputError =
                                                        "Enter the server IP address."
                                                }

                                                port == null || port !in 1..65535 -> {
                                                    inputError =
                                                        "Enter a valid port number."
                                                }

                                                else -> {
                                                    inputError = null

                                                    val device = ServerDevice(
                                                        id = "$host:$port",
                                                        name = host,
                                                        supportedTransports = setOf(
                                                            TransportType.WIFI
                                                        ),
                                                        wifiAddress = WifiAddress(
                                                            host = host,
                                                            port = port
                                                        )
                                                    )

                                                    connectionViewModel.connect(device)
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !isConnecting && !isConnected,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            if (isConnecting) {
                                                "Connecting..."
                                            } else {
                                                "Connect"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ConnectionMethod.USB -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = OmniSurface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "USB Connection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OmniTextPrimary
                        )

                        Text(
                            text = "USB connection support will be available in a future update.",
                            color = OmniTextSecondary
                        )
                    }
                }
            }

            ConnectionMethod.BLUETOOTH -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = OmniSurface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Bluetooth Connection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OmniTextPrimary
                        )

                        Text(
                            text = "Bluetooth connection support will be available in a future update.",
                            color = OmniTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionMethodButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                OmniSurface
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                OmniTextPrimary
            }
        )
    ) {
        Text(text)
    }
}