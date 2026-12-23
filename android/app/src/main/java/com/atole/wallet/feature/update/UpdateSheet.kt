package com.atole.wallet.feature.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.WalletSheet
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.data.update.openReleasePage
import com.atole.wallet.data.update.parseNotes
import com.atole.wallet.feature.customize.Action
import com.atole.wallet.feature.entry.SaveButton
import com.composables.icons.lucide.Download as DownloadIcon
import com.composables.icons.lucide.ExternalLink
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Sparkles

/** Hoja de actualización disponible o, ya actualizada la app, de novedades. */
@Composable
fun UpdateSheet(vm: UpdateViewModel = viewModel()) {
    val prompt by vm.prompt.collectAsStateWithLifecycle()
    val current = prompt ?: return
    val notes = remember(current.release) { parseNotes(current.release.body.orEmpty()) }
    WalletSheet(vm::dismiss) { close ->
        when (current) {
            is UpdatePrompt.WhatsNew -> {
                Header(Lucide.Sparkles, stringResource(R.string.whats_new_title), stringResource(R.string.whats_new_subtitle, current.release.version))
                ReleaseNotes(notes)
                SaveButton(stringResource(R.string.whats_new_done), WalletColors.Ink, enabled = true, onClick = close)
            }
            is UpdatePrompt.Available -> {
                Header(Lucide.DownloadIcon, stringResource(R.string.update_title), stringResource(R.string.update_subtitle, current.release.version, vm.installed))
                if (notes.isNotEmpty()) ReleaseNotes(notes)
                AvailableActions(current.download, vm::update, close)
            }
        }
    }
}

@Composable
private fun AvailableActions(download: Download, onUpdate: () -> Unit, onLater: () -> Unit) {
    val context = LocalContext.current
    val repo = stringResource(R.string.update_repo)
    val label = when (download) {
        Download.Idle -> stringResource(R.string.update_now)
        is Download.Running -> stringResource(R.string.update_downloading, (download.progress * 100).toInt())
        is Download.Ready -> stringResource(R.string.update_install)
        Download.Failed -> stringResource(R.string.update_retry)
    }
    if (download == Download.Failed) Text(stringResource(R.string.update_error), style = WalletType.Label, color = WalletColors.Red)
    SaveButton(label, WalletColors.Ink, enabled = download !is Download.Running, onClick = onUpdate)
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        Action(Lucide.ExternalLink, stringResource(R.string.update_browser)) { context.openReleasePage(repo) }
        Text(
            stringResource(R.string.update_later),
            Modifier.pressable(onLater).padding(horizontal = 16.dp, vertical = 8.dp),
            style = WalletType.Label.copy(fontWeight = FontWeight.SemiBold),
            color = WalletColors.Muted,
        )
    }
}

@Composable
private fun Header(icon: ImageVector, title: String, subtitle: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(WalletColors.Ink, WalletDimens.TileShape), Alignment.Center) {
            Icon(icon, null, Modifier.size(22.dp), tint = WalletColors.Mint)
        }
        Column {
            Text(title, style = WalletType.SheetTitle)
            Text(subtitle, style = WalletType.Label.copy(fontWeight = FontWeight.Normal), color = WalletColors.Muted)
        }
    }
}
