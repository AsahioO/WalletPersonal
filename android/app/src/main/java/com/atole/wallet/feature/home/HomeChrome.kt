package com.atole.wallet.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.animatedLong
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.core.ui.raised
import com.composables.icons.lucide.ChartColumn
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Undo2

@Composable
fun TopBar(netWorth: Long, detailOpen: Boolean, onNetWorth: () -> Unit, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = WalletDimens.ScreenPadding, end = WalletDimens.ScreenPadding, top = 24.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(stringResource(R.string.title_manage), style = WalletType.Display)
            Text(stringResource(R.string.title_finances), style = WalletType.Display.copy(fontWeight = FontWeight.Bold), color = WalletColors.Muted2)
        }
        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NetWorthPill(netWorth, onNetWorth)
            val rotation by animateFloatAsState(if (detailOpen) 180f else 0f, Motion.emphasized(380), label = "chevron")
            val description = stringResource(if (detailOpen) R.string.cd_close_detail else R.string.cd_open_detail)
            Box(Modifier.size(36.dp).pressable(onToggle, CircleShape).semantics { contentDescription = description }, Alignment.Center) {
                Icon(Lucide.ChevronDown, null, Modifier.size(20.dp).rotate(rotation), tint = WalletColors.Muted)
            }
        }
    }
}

@Composable
private fun NetWorthPill(netWorth: Long, onClick: () -> Unit) {
    val pulse = remember { Animatable(1f) }
    val previous = remember { mutableLongStateOf(0L) }
    LaunchedEffect(netWorth) {
        val loaded = previous.longValue != 0L
        previous.longValue = netWorth
        if (loaded) {
            pulse.snapTo(1.08f)
            pulse.animateTo(1f, Motion.bouncy())
        }
    }
    val description = stringResource(R.string.cd_net_worth)
    Column(
        Modifier.scale(pulse.value).pressable(onClick, CircleShape).semantics { contentDescription = description }
            .raised(CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(stringResource(R.string.net_worth).uppercase(), style = WalletType.Nano, color = WalletColors.Muted)
        Text(
            Money.format(animatedLong(netWorth), decimals = false),
            style = WalletType.BodyBold.numeric().copy(fontWeight = FontWeight.ExtraBold),
        )
    }
}

@Composable
fun Dock(onSummary: () -> Unit, onAdd: () -> Unit, onHome: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 8.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DockSide(Lucide.ChartColumn, stringResource(R.string.cd_summary), onSummary)
        Column(Modifier.pressable(onAdd, RoundedCornerShape(12.dp)), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(40.dp).shadow(4.dp, CircleShape).background(WalletColors.Ink, CircleShape),
                Alignment.Center,
            ) { Icon(Lucide.Plus, null, Modifier.size(20.dp), tint = WalletColors.Surface) }
            Text(stringResource(R.string.add_entry), Modifier.padding(top = 6.dp), style = WalletType.Label.copy(fontWeight = FontWeight.SemiBold), color = WalletColors.Muted)
        }
        DockSide(Lucide.Undo2, stringResource(R.string.cd_home), onHome)
    }
}

private val dashed = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))

@Composable
private fun DockSide(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(54.dp)
            .pressable(onClick, CircleShape)
            .semantics { contentDescription = description }
            .drawBehind {
                drawCircle(WalletColors.App.copy(alpha = 0.8f))
                drawCircle(WalletColors.DockBorder, style = Stroke(1.5.dp.toPx(), pathEffect = dashed))
            },
        Alignment.Center,
    ) { Icon(icon, null, Modifier.size(20.dp), tint = WalletColors.Ink) }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier, onCreate: () -> Unit) {
    Column(
        modifier.padding(horizontal = WalletDimens.ScreenPadding).widthIn(max = WalletDimens.CardMaxWidth).fillMaxWidth().height(WalletDimens.CardHeight)
            .pressable(onCreate, WalletDimens.CardShape)
            .drawBehind {
                drawRoundRect(WalletColors.DockBorder, style = Stroke(1.5.dp.toPx(), pathEffect = dashed), cornerRadius = CornerRadius(22.dp.toPx()))
            },
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(40.dp).background(WalletColors.Ink, CircleShape), Alignment.Center) {
            Icon(Lucide.Plus, null, Modifier.size(20.dp), tint = WalletColors.Surface)
        }
        Text(stringResource(R.string.empty_title), style = WalletType.CardTitle, color = WalletColors.Ink)
        Text(stringResource(R.string.empty_body), style = WalletType.Label, color = WalletColors.Muted)
    }
}
