package com.atole.wallet.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import kotlinx.coroutines.launch

/** Por debajo del borde superior: a altura completa M3 solo deja arrastrar desde el handle. */
private const val SHEET_MAX_HEIGHT = 0.9f

/** Se queda con el sobrante del scroll hacia arriba: si no, M3 empuja la hoja más allá de su tope y tiembla. */
private object NoLiftPastTop : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
        Offset(0f, available.y.coerceAtMost(0f))

    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = Velocity(0f, available.y.coerceAtMost(0f))
}

/** Bottom sheet de la app; `content` recibe `close`, que anima la salida antes de descartar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { state.hide() }.invokeOnCompletion { onDismiss() } }
    val handleArea = 12.dp + 6.dp + 16.dp
    val maxHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } * SHEET_MAX_HEIGHT - handleArea
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = WalletDimens.SheetShape,
        containerColor = WalletColors.Surface,
        scrimColor = WalletColors.Scrim,
        dragHandle = { Box(Modifier.padding(top = 12.dp, bottom = 16.dp).size(40.dp, 6.dp).background(WalletColors.Handle, CircleShape)) },
    ) {
        Column(
            Modifier.heightIn(max = maxHeight).nestedScroll(NoLiftPastTop).verticalScroll(rememberScrollState()).padding(horizontal = WalletDimens.ScreenPadding).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content(close) }
    }
}

