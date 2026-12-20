package com.omnipad.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omnipad.data.model.BuiltInLayouts
import com.omnipad.ui.theme.*
import com.omnipad.ui.viewmodel.LayoutViewModel
import com.omnipad.data.connection.ConnectionState
import com.omnipad.ui.viewmodel.ConnectionViewModel

@Composable
fun HomeScreen(
    layoutViewModel: LayoutViewModel,
    connectionViewModel: ConnectionViewModel,
    onStartController: () -> Unit,
    onChangeLayout: () -> Unit,
    onManageConnection: () -> Unit
) {
    val layouts by layoutViewModel.layouts.collectAsStateWithLifecycle()
    val activeLayoutId by layoutViewModel.activeLayoutId.collectAsStateWithLifecycle()

    val connectionState by connectionViewModel.connectionState.collectAsStateWithLifecycle()

    val activeLayout = layouts.find {
        it.id == activeLayoutId
    } ?: BuiltInLayouts.DEFAULT_GAMEPAD

    val connectionStatus = when (val state = connectionState) {
        ConnectionState.Disconnected -> "Not Connected"

        is ConnectionState.Connecting -> "Connecting..."

        is ConnectionState.Connected -> "Connected to ${state.connection.deviceName}"

        is ConnectionState.Reconnecting -> "Reconnecting..."

        is ConnectionState.Disconnecting -> "Disconnecting..."

        is ConnectionState.Error -> "Connection Error: ${state.message}"
    }

    val connectionColor = when (connectionState) {
        is ConnectionState.Connected -> MaterialTheme.colorScheme.primary
        is ConnectionState.Connecting,
        is ConnectionState.Reconnecting,
        is ConnectionState.Disconnecting -> MaterialTheme.colorScheme.tertiary
        is ConnectionState.Error -> MaterialTheme.colorScheme.error
        ConnectionState.Disconnected -> OmniRed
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
        Column {
            Text(
                text = "OMNIPAD",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = OmniTextPrimary
            )
            Text(
                text = "Your phone. Your PC. One controller.",
                style = MaterialTheme.typography.bodyMedium,
                color = OmniTextSecondary
            )
        }

        // Connection Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = OmniSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "CONNECTION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OmniTextSecondary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(connectionColor, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = connectionStatus,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = OmniTextPrimary
                    )
                }

                Text(
                    text = "Connect to a computer running the OmniPad Linux server.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OmniTextSecondary
                )

                Button(
                    onClick = onManageConnection,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Manage Connection")
                }
            }
        }

        // Active Layout Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = OmniSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ACTIVE LAYOUT",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OmniTextSecondary
                )

                Text(
                    text = activeLayout.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OmniTextPrimary
                )

                Text(
                    text = if (activeLayout.isBuiltIn) {
                        "Built-in layout"
                    } else {
                        "Custom layout"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = activeLayout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OmniTextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onStartController,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Start Controller")
                }

                OutlinedButton(
                    onClick = onChangeLayout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Change Layout")
                }
            }
        }

        // Recent Connections
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "RECENT CONNECTIONS",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OmniTextSecondary
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = OmniSurface
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "No recent connections",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = OmniTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Your connected computers will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OmniTextSecondary
                    )
                }
            }
        }
    }
}