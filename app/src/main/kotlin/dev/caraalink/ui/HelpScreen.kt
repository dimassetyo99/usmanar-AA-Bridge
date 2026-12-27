package dev.caraalink.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.settings.AppSettings
import dev.caraalink.ui.theme.LocalErtigaColors

@Composable
fun HelpScreen(onBack: () -> Unit, onRunSetup: () -> Unit) {
    val context = LocalContext.current
    ErtigaSubScreen(stringResource(R.string.help), onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HelpCard(R.string.help_blank_q, R.string.help_blank_a, showMenu = true)
            HelpCard(R.string.help_tap_q, R.string.help_tap_a, showMenu = true)
            HelpCard(R.string.help_ask_q, R.string.help_ask_a, showMenu = false)
            Spacer(Modifier.height(4.dp))
            SecondaryActionButton(
                text = stringResource(R.string.help_setup_again),
                onClick = {
                    AppSettings.setSetupComplete(context, false)
                    AppSettings.setDevModeConfirmed(context, false)
                    onRunSetup()
                },
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HelpCard(question: Int, answer: Int, showMenu: Boolean) {
    val colors = LocalErtigaColors.current
    ErtigaCard {
        Text(
            stringResource(question),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(answer),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        if (showMenu) {
            Spacer(Modifier.height(12.dp))
            MenuHint(stringResource(R.string.menu_start_server))
        }
    }
}
