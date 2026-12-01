package com.martins.openblocker

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.martins.openblocker.security.AppLockViewModel
import com.martins.openblocker.security.BiometricHelper
import com.martins.openblocker.ui.MainScreen
import com.martins.openblocker.ui.lock.LockScreen
import com.martins.openblocker.ui.theme.OpenBlockerTheme
import kotlinx.coroutines.launch
import android.Manifest

class MainActivity : FragmentActivity() {

    private val lockVm: AppLockViewModel by viewModels { AppLockViewModel.Factory }
    private var authenticating = false
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            OpenBlockerTheme {
                if (lockVm.unlocked) MainScreen()
                else LockScreen(onUnlockClick = ::authenticate)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        authenticate()
    }

    override fun onStop() {
        super.onStop()
        // Tranca ao sair do app, mas não ao girar a tela
        if (!isChangingConfigurations) lockVm.lock()
    }

    private fun authenticate() {
        if (lockVm.unlocked || authenticating) return
        authenticating = true
        lifecycleScope.launch {
            if (!lockVm.isLockEnabled() || !BiometricHelper.isAvailable(this@MainActivity)) {
                authenticating = false
                lockVm.unlock()
                return@launch
            }
            BiometricHelper.prompt(
                activity = this@MainActivity,
                title = getString(R.string.biometric_prompt_title),
                subtitle = getString(R.string.biometric_prompt_subtitle),
                onSuccess = { authenticating = false; lockVm.unlock() },
                onFail = { authenticating = false }
            )
        }
    }
}