package dev.caraalink.ui

import android.content.Intent
import android.view.KeyEvent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.connection.AppThemeMode
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.connection.PreferredConnectionMode
import dev.caraalink.input.SteeringKeyRouter
import dev.caraalink.input.SteeringMediaSession
import dev.caraalink.settings.AppSettings
import dev.caraalink.settings.SettingsActivity
import dev.caraalink.ui.theme.LocalErtigaColors
import dev.caraalink.update.UpdateChecker

@Composable
fun SubScreen(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ErtigaSubScreen(title = title, onBack = onBack, content = content)
}

@Composable
fun SettingsScreen(
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onDiagnostics: () -> Unit,
    onLicenses: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val uiState by ConnectionManager.uiState.collectAsState()
    var steeringEnabled by remember { mutableStateOf(AppSettings.steeringControlsEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Steering Wheel Controls
            SectionTitle(stringResource(R.string.steering_section))
            ErtigaCard {
                SettingToggleRow(
                    title = stringResource(R.string.steering_toggle_title),
                    subtitle = stringResource(R.string.steering_toggle_desc),
                    checked = steeringEnabled,
                    onCheckedChange = { enabled ->
                        steeringEnabled = enabled
                        AppSettings.setSteeringControlsEnabled(context, enabled)
                        SteeringMediaSession.setActive(context, enabled && dev.caraalink.aa.AaSessionProbe.active?.isInputReady == true)
                    },
                )
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)
                Text(
                    text = stringResource(R.string.steering_test_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.steering_test_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val buttons = listOf(
                        Triple(R.string.steering_prev, KeyEvent.KEYCODE_MEDIA_PREVIOUS, "Prev"),
                        Triple(R.string.steering_play_pause, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, "Play/Pause"),
                        Triple(R.string.steering_next, KeyEvent.KEYCODE_MEDIA_NEXT, "Next"),
                    )
                    buttons.forEach { (labelRes, keyCode, labelText) ->
                        SecondaryActionButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(labelRes),
                            onClick = {
                                val route = SteeringKeyRouter.sendTestKey(context, keyCode)
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.steering_test_sent, labelText, route.name),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                        )
                    }
                }
            }

            // Appearance / Theme
            SectionTitle(stringResource(R.string.settings_appearance))
            ErtigaCard {
                Text(
                    text = stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                SegmentedSelector(
                    options = listOf(
                        AppThemeMode.SYSTEM to stringResource(R.string.theme_system),
                        AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                        AppThemeMode.DARK to stringResource(R.string.theme_dark),
                    ),
                    selected = uiState.themeMode,
                    onSelect = { ConnectionManager.setThemeMode(context, it) },
                )
            }

            // Connection & Reconnect
            SectionTitle(stringResource(R.string.settings_connection_section))
            ErtigaCard {
                Text(
                    text = stringResource(R.string.conn_preferred_mode),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedSelector(
                    options = listOf(
                        PreferredConnectionMode.AUTOMATIC to "Auto",
                        PreferredConnectionMode.USB_PREFERRED to "USB",
                        PreferredConnectionMode.WIRELESS_PREFERRED to "Wireless",
                    ),
                    selected = uiState.preferredMode,
                    onSelect = { ConnectionManager.setPreferredMode(context, it) },
                )

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.settings_timeout),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedSelector(
                    options = listOf(15, 30, 45, 60).map { it to "${it}s" },
                    selected = uiState.timeoutSeconds,
                    onSelect = { ConnectionManager.setTimeoutSeconds(context, it) },
                )

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.settings_max_retries),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedSelector(
                    options = listOf(3, 5, 8).map { it to "${it}x" },
                    selected = uiState.maxReconnectAttempts,
                    onSelect = { ConnectionManager.setMaxReconnectAttempts(context, it) },
                )
            }

            // Diagnostics & Advanced
            SectionTitle(stringResource(R.string.settings_diagnostics_section))
            ErtigaCard {
                SettingToggleRow(
                    title = stringResource(R.string.settings_diagnostic_logging),
                    subtitle = stringResource(R.string.settings_diagnostic_logging_desc),
                    checked = uiState.diagnosticLogging,
                    onCheckedChange = { ConnectionManager.setDiagnosticLogging(context, it) },
                )
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_server),
                    title = stringResource(R.string.settings_open_diagnostics),
                    onClick = onDiagnostics,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_tune),
                    title = stringResource(R.string.settings_advanced),
                    subtitle = stringResource(R.string.settings_advanced_desc),
                    onClick = { context.startActivity(Intent(context, SettingsActivity::class.java)) },
                )
            }

            // App Info
            ErtigaCard {
                SettingsNavRow(
                    icon = rememberVectorPainter(Icons.Rounded.Refresh),
                    title = stringResource(R.string.settings_updates),
                    onClick = { UpdateChecker.checkNow(context, manual = true) },
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_help),
                    title = stringResource(R.string.settings_help),
                    onClick = onHelp,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = rememberVectorPainter(Icons.Rounded.Info),
                    title = stringResource(R.string.settings_about),
                    onClick = onAbout,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_ertiga_mark),
                    title = stringResource(R.string.settings_licenses),
                    onClick = onLicenses,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = LocalErtigaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: Painter,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    val colors = LocalErtigaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }
    }
}
