package com.atole.wallet.feature.customize

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.Segmented
import com.atole.wallet.core.ui.SegmentedStyle
import com.atole.wallet.data.bank.banks
import com.atole.wallet.data.bank.canReadNotifications
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.Lucide

/** Vincula la tarjeta con un banco; si falta el permiso de notificaciones, ofrece abrir el ajuste del sistema. */
@Composable
fun BankLink(bank: String?, onChange: (String?) -> Unit) {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(context.canReadNotifications()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = context.canReadNotifications() }
    val selected = banks.indexOfFirst { it.packageName == bank } + 1

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.bank_link), style = WalletType.Label, color = WalletColors.Muted)
        Segmented(
            listOf(stringResource(R.string.bank_none)) + banks.map { it.name }, selected,
            { onChange(banks.getOrNull(it - 1)?.packageName) }, style = SegmentedStyle.Ink,
        )
        if (selected == 0) return@Column
        Text(stringResource(R.string.bank_hint, banks[selected - 1].name), style = WalletType.Caption, color = WalletColors.Muted)
        if (!allowed) Action(Lucide.Bell, stringResource(R.string.bank_permission)) {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }
}
