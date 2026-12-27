package dev.caraalink.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.connection.ManagedConnectionState
import dev.caraalink.connection.PreferredConnectionMode
import dev.caraalink.ui.theme.LocalErtigaColors

@Composable
fun ConnectionScreen(
    onOpenNearby: () -> Unit,
    onOpenDiagnostics: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val uiState by ConnectionManager.uiState.collectAsState()
    val status = uiState.systemStatus

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nav_connect),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
            val stateColor = when (uiState.state) {
                ManagedConnectionState.CONNECTED_USB, ManagedConnectionState.CONNECTED_WIRELESS -> colors.success
                ManagedConnectionState.ERROR, ManagedConnectionState.PERMISSION_REQUIRED -> colors.error
                ManagedConnectionState.RECONNECTING -> colors.warning
                ManagedConnectionState.DISCOVERING, ManagedConnectionState.CONNECTING -> colors.primary
                else -> colors.textSecondary
            }
            StatusPill(
                label = uiState.state.name.replace('_', ' '),
                dotColor = stateColor,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ErtigaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_usb),
                        contentDescription = null,
                        tint = if (status.usbAttached) colors.success else colors.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (status.usbAttached) {
                                status.usbAccessoryName ?: stringResource(R.string.status_attached)
                            } else {
                                stringResource(R.string.conn_usb_ready)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.conn_usb_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
                if (status.usbAttached && uiState.state != ManagedConnectionState.CONNECTED_USB) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryActionButton(
                        text = stringResource(R.string.conn_usb_open_action),
                        onClick = { ConnectionManager.connectUsb(context) },
                    )
                }

                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = colors.border)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_wifi),
                        contentDescription = null,
                        tint = if (status.wifiEnabled) colors.accent else colors.warning,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (status.wifiEnabled) stringResource(R.string.conn_wireless_section) else stringResource(R.string.home_wifi_off_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.conn_wireless_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                SecondaryActionButton(
                    text = stringResource(R.string.conn_scan_devices),
                    onClick = onOpenNearby,
                )
            }

            SectionTitle(stringResource(R.string.conn_automation_section))
            ErtigaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.conn_auto_connect),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.conn_auto_connect_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                    Switch(
                        checked = uiState.autoConnect,
                        onCheckedChange = { ConnectionManager.setAutoConnect(context, it) },
                    )
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.conn_auto_reconnect),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.conn_auto_reconnect_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                    Switch(
                        checked = uiState.autoReconnect,
                        onCheckedChange = { ConnectionManager.setAutoReconnect(context, it) },
                    )
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.conn_preferred_mode),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                SegmentedSelector(
                    options = listOf(
                        PreferredConnectionMode.AUTOMATIC to "Auto",
                        PreferredConnectionMode.USB_PREFERRED to "USB",
                        PreferredConnectionMode.WIRELESS_PREFERRED to "Wireless",
                    ),
                    selected = uiState.preferredMode,
                    onSelect = { ConnectionManager.setPreferredMode(context, it) },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.conn_mode_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            SectionTitle(stringResource(R.string.conn_last_device))
            ErtigaCard {
                val car = uiState.rememberedCar
                if (car == null) {
                    Text(
                        text = stringResource(R.string.conn_no_device),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = car.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = car.address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                        TextButton(onClick = { ConnectionManager.forgetRememberedCar(context) }) {
                            Text(
                                text = stringResource(R.string.conn_forget_device),
                                color = colors.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            if (uiState.state == ManagedConnectionState.ERROR || uiState.state == ManagedConnectionState.DISCONNECTED) {
                PrimaryActionButton(
                    text = stringResource(R.string.home_retry_connection),
                    onClick = {
                        if (!ConnectionManager.retry(context)) onOpenNearby()
                    },
                )
            }

            SecondaryActionButton(
                text = stringResource(R.string.conn_diagnostics_btn),
                onClick = onOpenDiagnostics,
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
