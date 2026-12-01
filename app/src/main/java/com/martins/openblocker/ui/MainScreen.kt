package com.martins.openblocker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.martins.openblocker.R
import com.martins.openblocker.ui.blocklist.BlocklistScreen
import com.martins.openblocker.ui.onboarding.OnboardingScreen
import com.martins.openblocker.ui.settings.SettingsScreen

private data class Destination(val label: Int, val icon: Int)

private val destinations = listOf(
    Destination(R.string.tab_sites, R.drawable.ic_block),
    Destination(R.string.tab_settings, R.drawable.ic_settings),
    Destination(R.string.tab_activation, R.drawable.ic_shield)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = {
                            Icon(painterResource(item.icon), contentDescription = null)
                        },
                        label = { Text(stringResource(item.label)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> BlocklistScreen()
                1 -> SettingsScreen()
                else -> OnboardingScreen()
            }
        }
    }
}