package com.atole.wallet.feature.entry

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.sp
import com.atole.wallet.R
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.PenLine
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.ColorSwatch
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.core.ui.vector
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.seed.Category

private val gutter = WalletDimens.ScreenPadding

@Composable
fun CategoryChips(categories: List<Category>, selected: Int, accent: Color, onPick: (Int) -> Unit) {
    BleedRow(spacing = 8.dp) {
        itemsIndexed(categories, key = { _, it -> it.label }) { i, category ->
            val on = i == selected
            val background by animateColorAsState(if (on) accent else WalletColors.Segment, label = "chipBg")
            val content by animateColorAsState(if (on) WalletColors.Surface else WalletColors.Text2, label = "chipFg")
            Row(
                Modifier.animateItem().height(38.dp).pressable({ onPick(i) }, CircleShape, Role.RadioButton)
                    .background(background, CircleShape).padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(category.icon.vector, null, Modifier.size(16.dp), tint = content)
                Text(category.label, style = WalletType.BodyBold, color = content)
            }
        }
    }
}

@Composable
fun AccountCards(accounts: List<Account>, selected: Int, onPick: (Int) -> Unit) {
    BleedRow(spacing = 10.dp, initial = selected) {
        itemsIndexed(accounts, key = { _, it -> it.id }) { i, account ->
            val on = i == selected
            val ring by animateDpAsState(if (on) 2.dp else 1.dp, label = "ring")
            val ringColor by animateColorAsState(if (on) WalletColors.Ink else WalletColors.Surface3, label = "ringColor")
            Row(
                Modifier.pressable({ onPick(i) }, WalletDimens.TileShape, Role.RadioButton)
                    .background(WalletColors.Surface, WalletDimens.TileShape)
                    .border(ring, ringColor, WalletDimens.TileShape)
                    .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ColorSwatch(account.style)
                Column {
                    Text(account.name, style = WalletType.BodyBold)
                    Text(Money.format(account.balance), style = WalletType.Label.numeric(), color = WalletColors.Muted)
                }
            }
        }
    }
}

@Composable
fun ConceptField(value: String, onChange: (String) -> Unit, onDone: () -> Unit, hint: String = stringResource(R.string.field_concept_hint)) {
    Row(
        Modifier.fillMaxWidth().height(48.dp).background(WalletColors.Field, WalletDimens.TileShape)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.PenLine, null, Modifier.size(18.dp), tint = WalletColors.Muted)
        BasicTextField(
            value,
            onChange,
            Modifier.weight(1f),
            textStyle = WalletType.Body.copy(fontSize = 15.sp),
            singleLine = true,
            cursorBrush = SolidColor(WalletColors.Ink),
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Text(
                        hint,
                        style = WalletType.Body.copy(fontSize = 15.sp),
                        color = WalletColors.Muted2
                    )
                    inner()
                }
            },
        )
    }
}

@Composable
fun SaveButton(text: String, color: Color, enabled: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(if (enabled) color else WalletColors.Surface3, label = "saveBg")
    val content by animateColorAsState(if (enabled) WalletColors.Surface else WalletColors.Muted, label = "saveFg")
    Box(
        Modifier.fillMaxWidth().height(56.dp).pressable(onClick, CircleShape).background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = WalletType.CardTitle, color = content) }
}

/** LazyRow que se sale del padding del sheet para que el scroll llegue al borde de la pantalla. */
@Composable
private fun BleedRow(spacing: Dp, initial: Int = 0, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyRow(
        Modifier.layout { measurable, constraints ->
            val extra = gutter.roundToPx() * 2
            val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra))
            layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
        },
        state = rememberLazyListState(initial),
        contentPadding = PaddingValues(horizontal = gutter, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}
