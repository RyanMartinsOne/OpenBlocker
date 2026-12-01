package com.martins.openblocker.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.martins.openblocker.R
import com.martins.openblocker.security.BiometricHelper

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val lockEnabled by viewModel.biometricLock.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var lockUnavailable by remember { mutableStateOf(false) }
    val saved by viewModel.savedUrl.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    var justSaved by remember { mutableStateOf(false) }

    // Preenche o campo uma vez, quando o valor salvo chega do DataStore
    LaunchedEffect(saved) {
        if (input.isEmpty() && saved != null) input = saved!!
    }

    Column(Modifier.padding(16.dp).fillMaxSize()) {
        Text(
            stringResource(R.string.settings_redirect_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.settings_redirect_description),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it; justSaved = false },
            label = { Text(stringResource(R.string.settings_redirect_label)) },
            singleLine = true,
            isError = viewModel.hasError,
            supportingText = {
                when {
                    viewModel.hasError -> Text(stringResource(R.string.settings_redirect_error))
                    justSaved -> Text(stringResource(R.string.settings_saved))
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                viewModel.save(input) { url -> input = url; justSaved = true }
            }) { Text(stringResource(R.string.settings_save)) }

            OutlinedButton(onClick = {
                viewModel.reset { url -> input = url; justSaved = true }
            }) { Text(stringResource(R.string.settings_reset)) }
        }
        Spacer(Modifier.height(24.dp))
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_lock_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.settings_lock_description), style = MaterialTheme.typography.bodyMedium)
                    if (lockUnavailable) {
                        Text(
                            stringResource(R.string.settings_lock_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = lockEnabled,
                    onCheckedChange = { wanted ->
                        if (wanted && !BiometricHelper.isAvailable(context)) {
                            lockUnavailable = true
                        } else {
                            lockUnavailable = false
                            viewModel.setBiometricLock(wanted)
                        }
                    }
                )
            }
        }
    }
}