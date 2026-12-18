package com.atole.wallet.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.WalletColors

suspend fun SnackbarHostState.show(message: String, action: String, onAction: (() -> Unit)?) {
    val duration = if (onAction != null) SnackbarDuration.Long else SnackbarDuration.Short
    if (showSnackbar(message, action, duration = duration) == SnackbarResult.ActionPerformed) onAction?.invoke()
}

@Composable
fun WalletSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier.padding(horizontal = 20.dp)) { data ->
        Snackbar(
            data,
            shape = RoundedCornerShape(16.dp),
            containerColor = WalletColors.Ink,
            contentColor = WalletColors.Surface,
            actionColor = WalletColors.Mint,
        )
    }
}
