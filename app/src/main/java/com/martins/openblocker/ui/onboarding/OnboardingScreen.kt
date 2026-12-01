package com.martins.openblocker.ui.onboarding

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.martins.openblocker.R
import com.martins.openblocker.service.BlockerAccessibilityService

private fun isServiceEnabled(context: Context): Boolean {
    val enabled = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    val mine = ComponentName(context, BlockerAccessibilityService::class.java)
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == mine }
}

@Composable
fun OnboardingScreen() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(false) }

    // Reavalia toda vez que o usuário volta para o app (ex: depois de ativar nas configurações)
    LifecycleResumeEffect(Unit) {
        enabled = isServiceEnabled(context)
        onPauseOrDispose { }
    }

    Column(Modifier.padding(16.dp).fillMaxSize()) {
        Text(
            stringResource(R.string.activation_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (enabled) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.errorContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (enabled) R.string.activation_status_on else R.string.activation_status_off
                ),
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.activation_disclosure),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }) { Text(stringResource(R.string.activation_open_settings)) }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.activation_restricted_tip),
            style = MaterialTheme.typography.bodySmall
        )
    }
}