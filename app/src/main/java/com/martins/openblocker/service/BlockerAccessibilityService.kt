package com.martins.openblocker.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.martins.openblocker.OpenBlockerApp
import kotlinx.coroutines.*
import androidx.core.net.toUri
import com.martins.openblocker.MainActivity
import com.martins.openblocker.R
import com.martins.openblocker.data.prefs.SettingsDataStore
import com.martins.openblocker.data.repository.BlockListRepository
import kotlin.jvm.java

class BlockerAccessibilityService : AccessibilityService() {

    // ID da barra de URL de cada navegador
    private val urlBarIds = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "org.mozilla.firefox" to "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
        "com.brave.browser" to "com.brave.browser:id/url_bar",
        "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar",
        "com.sec.android.app.sbrowser" to "com.sec.android.app.sbrowser:id/location_bar_edit_text"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var blockedDomains: Set<String> = emptySet()

    @Volatile
    private var redirectUrl: String = SettingsDataStore.DEFAULT_URL

    private var lastRedirect = 0L

    private fun dump(node: AccessibilityNodeInfo?, depth: Int = 0) {
        if (node == null) return
        val id = node.viewIdResourceName
        val text = node.text?.toString()
        if (id != null && (text != null || node.isEditable)) {
            Log.d("OpenBlocker", "${"  ".repeat(depth)}id=$id | text=$text | focused=${node.isFocused} | editable=${node.isEditable}")
        }
        for (i in 0 until node.childCount) dump(node.getChild(i), depth + 1)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val viewId = urlBarIds[pkg] ?: return

        val root = rootInActiveWindow ?: return
        val node = root.findAccessibilityNodeInfosByViewId(viewId).firstOrNull() ?: return

// Usuário ainda está digitando (ou o autocomplete está sugerindo): ignora
        if (node.isFocused) return

        val urlText = node.text?.toString() ?: return

        if (isBlocked(urlText)) redirect(pkg, node)
    }

    private fun isBlocked(raw: String): Boolean {
        val host = BlockListRepository.normalize(raw)
        return blockedDomains.any { host == it || host.endsWith(".$it") }
    }

    private val handler = Handler(Looper.getMainLooper())

    private fun redirect(browserPkg: String, urlNode: AccessibilityNodeInfo) {
        val now = System.currentTimeMillis()
        if (now - lastRedirect < 2000) return   // evita loop de redirecionamento
        lastRedirect = now

        // 1. Escreve o endereço de destino na barra, na mesma aba
        urlNode.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val args = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                redirectUrl
            )
        }
        val textSet = urlNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

        // 2. Aperta Enter depois de um instante curto
        handler.postDelayed({
            val entered = textSet && urlNode.performAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id
            )
            if (!entered) openInNewTab(browserPkg)   // plano B
        }, 150)
    }

    private fun openInNewTab(browserPkg: String) {
        val intent = Intent(Intent.ACTION_VIEW, redirectUrl.toUri()).apply {
            setPackage(browserPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    private fun startAsForeground() {
        try {
            val channelId = "blocker_status_min"
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    setShowBadge(false)
                    lockscreenVisibility = Notification.VISIBILITY_SECRET
                }
            )
            val openApp = PendingIntent.getActivity(
                this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
            )
            val notification = Notification.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_shield)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setContentIntent(openApp)
                .setOngoing(true)
                .build()
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(1, notification)
            }        } catch (e: Exception) {
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        startAsForeground()
        val app = application as OpenBlockerApp
        scope.launch { app.repository.domains.collect { blockedDomains = it; Log.d("OpenBlocker", "lista: ${it.size} sites") } }
        scope.launch { app.settings.redirectUrl.collect { redirectUrl = it } }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onInterrupt() {}
}