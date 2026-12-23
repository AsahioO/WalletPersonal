package com.atole.wallet.data.bank

import android.app.Notification
import android.content.Context
import android.content.pm.ApplicationInfo
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.atole.wallet.R
import com.atole.wallet.WalletApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Registra solo los pagos y depósitos de los bancos de [banks] en la cuenta vinculada, aunque la app esté cerrada. */
class BankListener : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification
        if (sbn.isOngoing || notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val bank = bankFor(sbn.packageName) ?: return
        val extras = notification.extras
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString() ?: return
        val movement = bank.parse(text) ?: return
        val merchant = movement.merchant ?: getString(R.string.auto_income)
        scope.launch {
            (application as WalletApp).repository
                .addAutoMovement(bank.packageName, "${sbn.key}|$text", merchant, movement.amount, sbn.postTime)
        }
    }

    // En debug, `adb shell cmd notification post` llega como com.android.shell y se lee con el primer banco.
    private fun bankFor(packageName: String): Bank? = banks.find { it.packageName == packageName }
        ?: banks.first().takeIf { packageName == "com.android.shell" && applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

fun Context.canReadNotifications() = packageName in NotificationManagerCompat.getEnabledListenerPackages(this)
