package com.atole.wallet.feature.customize

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.Segmented
import com.atole.wallet.core.ui.SegmentedStyle
import com.atole.wallet.core.ui.WalletSheet
import com.atole.wallet.data.CardStyle
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.deleteCardImage
import com.atole.wallet.feature.entry.SaveButton
import com.atole.wallet.feature.home.carousel.WalletCard
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Shuffle
import kotlinx.coroutines.launch

@Composable
fun CustomizeSheet(account: Account, onSave: (CardStyle, String?) -> Unit, onDismiss: () -> Unit) = WalletSheet(onDismiss) { close ->
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palettes = cardPalettes()
    var draft by remember { mutableStateOf(account.style) }
    var bank by remember { mutableStateOf(account.bank) }
    var tab by remember { mutableIntStateOf(if (account.style.imagePath != null) 2 else 0) }
    var photoError by remember { mutableStateOf(false) }
    val imported = remember { mutableStateListOf<String>() }
    var kept by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) { onDispose { imported.filter { it != kept }.forEach(::deleteCardImage) } }

    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val path = importCardImage(context, uri, account.id)
            photoError = path == null
            path?.let { imported += it; draft = draft.copy(imagePath = it) }
        }
    }

    Text(stringResource(R.string.customize_title), style = WalletType.SheetTitle)
    WalletCard(
        account.copy(style = draft), parallax = 0f,
        Modifier.align(Alignment.CenterHorizontally).widthIn(max = WalletDimens.CardMaxWidth).fillMaxWidth().height(WalletDimens.CardHeight),
    )
    Segmented(
        listOf(stringResource(R.string.customize_colors), stringResource(R.string.customize_shapes), stringResource(R.string.customize_photo)),
        tab, { tab = it }, style = SegmentedStyle.Ink,
    )
    when (tab) {
        0 -> PalettePicker(draft, palettes) { draft = it }
        1 -> PatternPicker(draft) { draft = it }
        else -> PhotoPanel(draft, photoError, { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) { draft = it }
    }
    BankLink(bank) { bank = it }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Action(Lucide.Shuffle, stringResource(R.string.customize_surprise)) {
            val palette = palettes.random()
            draft = draft.copy(color = palette.color, accent = palette.accent, seed = newSeed(), imagePath = null)
        }
        if (draft != account.style) Action(Lucide.RotateCcw, stringResource(R.string.customize_restore)) { draft = account.style }
    }
    SaveButton(stringResource(R.string.customize_save), WalletColors.Ink, enabled = draft != account.style || bank != account.bank) {
        kept = draft.imagePath
        onSave(draft, bank)
        close()
    }
}
