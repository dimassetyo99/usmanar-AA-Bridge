package dev.caraalink.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import dev.caraalink.R
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.settings.AppSettings
import dev.caraalink.ui.theme.LocalErtigaColors
import dev.caraalink.wireless.NearbyDevice
import dev.caraalink.wireless.WirelessLink
import dev.caraalink.wireless.listOrder
import kotlinx.coroutines.delay
import java.net.InetAddress

internal val NEARBY_PERMISSION =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.NEARBY_WIFI_DEVICES else Manifest.permission.ACCESS_FINE_LOCATION

/** Pick the car once: a live Wi-Fi Direct scan, remembered car first. */
@Composable
fun NearbyCarsScreen(onBack: () -> Unit, onConnecting: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val activity = context as? android.app.Activity
    val remembered = remember { AppSettings.wirelessCar(context) }
    var granted by remember { mutableStateOf(context.checkSelfPermission(NEARBY_PERMISSION) == PackageManager.PERMISSION_GRANTED) }
    var asks by remember { mutableStateOf(0) }
    var wifiOn by remember { mutableStateOf(true) }
    var peers by remember { mutableStateOf(emptyList<NearbyDevice>()) }
    var connecting by remember { mutableStateOf<String?>(null) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        asks++
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                granted = context.checkSelfPermission(NEARBY_PERMISSION) == PackageManager.PERMISSION_GRANTED
                wifiOn = context.getSystemService(WifiManager::class.java)?.isWifiEnabled != false
                delay(2_000)
            }
        }
    }
    LaunchedEffect(Unit) { if (!granted) ask.launch(NEARBY_PERMISSION) }

    if (granted && wifiOn) {
        DisposableEffect(Unit) {
            val link = WirelessLink(context, DiagnosticLogger(context, "wireless"), object : WirelessLink.Listener {
                override fun onPeers(found: List<NearbyDevice>) {
                    if (connecting == null) peers = listOrder(found, remembered)
                }
                override fun onCarReachable(host: String, local: InetAddress?) {}
                override fun onGroupLost() {}
                override fun onWifiOff() { wifiOn = false }
            })
            link.scan()
            onDispose { link.close() }
        }
    }

    ErtigaSubScreen(stringResource(R.string.nearby_title), onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                !granted -> NoticeCard(
                    title = stringResource(R.string.nearby_permission_title),
                    body = stringResource(R.string.nearby_permission_body),
                    button = stringResource(R.string.setup_perm_button),
                ) {
                    if (asks > 0 && activity?.shouldShowRequestPermissionRationale(NEARBY_PERMISSION) == false) {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    } else {
                        ask.launch(NEARBY_PERMISSION)
                    }
                }
                !wifiOn -> NoticeCard(
                    title = stringResource(R.string.home_wifi_off_title),
                    body = stringResource(R.string.home_wifi_off_body),
                    button = stringResource(R.string.home_wifi_settings),
                    warning = true,
                ) { context.startActivity(Intent(Settings.Panel.ACTION_WIFI)) }
                else -> {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(R.string.nearby_looking),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                    }
                    peers.forEach { device ->
                        val isRemembered = remembered?.address.equals(device.address, ignoreCase = true)
                        val note = when {
                            connecting == device.address -> R.string.home_connecting_title
                            isRemembered -> R.string.nearby_your_car
                            else -> R.string.nearby_tap
                        }
                        NearbyRow(device, stringResource(note), highlighted = isRemembered, enabled = connecting == null) {
                            connecting = device.address
                            startWireless(context, device.address, device.name)
                            onConnecting()
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.nearby_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun NearbyRow(device: NearbyDevice, note: String, highlighted: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = LocalErtigaColors.current
    ErtigaCard(
        borderColor = if (highlighted) colors.primary else colors.border,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (device.isCar) colors.primary.copy(alpha = 0.14f) else colors.surfaceSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(if (device.isCar) R.drawable.ic_car else R.drawable.ic_devices),
                    contentDescription = null,
                    tint = if (device.isCar) colors.primary else colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(device.name, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall)
                Text(note, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun NoticeCard(title: String, body: String, button: String, warning: Boolean = false, onClick: () -> Unit) {
    val colors = LocalErtigaColors.current
    ErtigaCard {
        Text(title, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(body, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))
        PrimaryActionButton(
            text = button,
            onClick = onClick,
            containerColor = if (warning) colors.warning else colors.primary,
        )
    }
}
