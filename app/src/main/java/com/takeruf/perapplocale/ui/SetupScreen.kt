package com.takeruf.perapplocale.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.shizuku.ShizukuState

private const val SHIZUKU_RELEASES = "https://github.com/RikkaApps/Shizuku/releases/latest"

/**
 * The whole Shizuku story on one screen: where the app currently stands, the four steps that get
 * it to READY, and the two things people trip over (reboots, and the wireless-debugging pairing).
 */
@Composable
fun SetupScreen(
    shizuku: ShizukuState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRequestPermission: () -> Unit,
    onRecheck: () -> Unit,
    onOpenShizukuApp: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    DocScaffold(
        title = stringResource(R.string.shizuku_setup_guide),
        subtitle = stringResource(R.string.setup_subtitle),
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    ) {
        CurrentStatus(
            shizuku = shizuku,
            onRequestPermission = onRequestPermission,
            onRecheck = onRecheck,
            onOpenShizukuApp = onOpenShizukuApp,
            onOpenReleases = { onOpenUrl(SHIZUKU_RELEASES) },
        )

        DocSection(stringResource(R.string.why_shizuku_title)) {
            DocBody(stringResource(R.string.why_shizuku_body))
        }

        DocSection(stringResource(R.string.steps_title)) {
            DocStep(
                1,
                stringResource(R.string.setup_install_title),
                stringResource(R.string.setup_install_body),
            )
            DocStep(
                2,
                stringResource(R.string.setup_on_device_title),
                stringResource(R.string.setup_on_device_body),
            )
            DocStep(
                3,
                stringResource(R.string.setup_computer_title),
                stringResource(R.string.setup_computer_body),
            )
            DocStep(
                4,
                stringResource(R.string.setup_grant_title),
                stringResource(R.string.setup_grant_body, stringResource(R.string.grant_permission)),
            )
        }

        DocCallout(
            stringResource(R.string.limitation_reboot_title),
            stringResource(R.string.setup_reboot_body, 2, 3),
        )

        DocSection(stringResource(R.string.troubleshooting_title)) {
            DocBullet(
                stringResource(R.string.troubleshooting_wireless_title),
                stringResource(R.string.troubleshooting_wireless_body),
            )
            DocBullet(
                stringResource(R.string.troubleshooting_permission_title),
                stringResource(R.string.troubleshooting_permission_body),
            )
            DocBullet(
                stringResource(R.string.troubleshooting_battery_title),
                stringResource(R.string.troubleshooting_battery_body),
            )
        }

        Row(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { onOpenUrl("https://shizuku.rikka.app/guide/setup/") }) {
                Text(stringResource(R.string.shizuku_documentation))
            }
        }
    }
}

@Composable
private fun CurrentStatus(
    shizuku: ShizukuState,
    onRequestPermission: () -> Unit,
    onRecheck: () -> Unit,
    onOpenShizukuApp: () -> Unit,
    onOpenReleases: () -> Unit,
) {
    val (title, body) = when (shizuku) {
        ShizukuState.READY ->
            stringResource(R.string.connected) to stringResource(R.string.connected_body)
        ShizukuState.PERMISSION_REQUIRED ->
            stringResource(R.string.waiting_for_permission) to
                stringResource(R.string.waiting_for_permission_body, 4)
        ShizukuState.NOT_RUNNING ->
            stringResource(R.string.shizuku_installed_not_running) to
                stringResource(R.string.shizuku_installed_not_running_body, 2, 3)
        ShizukuState.NOT_INSTALLED ->
            stringResource(R.string.shizuku_not_installed) to
                stringResource(R.string.shizuku_not_installed_short_body, 1)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (shizuku == ShizukuState.PERMISSION_REQUIRED) {
                    Button(onClick = onRequestPermission, shapes = ButtonDefaults.shapes()) { Text(stringResource(R.string.grant_permission)) }
                }
                if (shizuku == ShizukuState.NOT_INSTALLED) {
                    Button(onClick = onOpenShizukuApp, shapes = ButtonDefaults.shapes()) {
                        Text(stringResource(R.string.google_play))
                    }
                    OutlinedButton(onClick = onOpenReleases) {
                        Text(stringResource(R.string.github_releases))
                    }
                } else {
                    Button(onClick = onOpenShizukuApp, shapes = ButtonDefaults.shapes()) {
                        Text(stringResource(R.string.open_shizuku))
                    }
                }
                TextButton(onClick = onRecheck) {
                    Text(stringResource(R.string.recheck), color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}
