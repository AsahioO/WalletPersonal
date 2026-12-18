package com.atole.wallet.feature.customize

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.CardBackground
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.data.Artwork
import com.atole.wallet.data.CardStyle
import com.composables.icons.lucide.ImagePlus
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import kotlin.random.Random

data class Palette(val color: String, val accent: String)

@Composable
fun cardPalettes(): List<Palette> = stringArrayResource(R.array.card_palettes).map { item ->
    item.split(' ').let { (color, accent) -> Palette(color, accent) }
}

fun newSeed() = Random.nextLong()

/** Elegir color o figura quita la foto: si no, el cambio quedaría oculto debajo de ella. */
@Composable
fun PalettePicker(draft: CardStyle, palettes: List<Palette>, onPick: (CardStyle) -> Unit) = ChoiceGrid {
    palettes.forEachIndexed { i, p ->
        val style = draft.copy(color = p.color, accent = p.accent, imagePath = null)
        Choice(draft.color == p.color && draft.accent == p.accent, stringResource(R.string.cd_palette, i + 1), { onPick(style) }, style)
    }
}

@Composable
fun PatternPicker(draft: CardStyle, onPick: (CardStyle) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(stringResource(R.string.customize_shapes_hint), style = WalletType.Caption, color = WalletColors.Muted)
    ChoiceGrid {
        val generated = draft.copy(seed = draft.seed ?: newSeed(), imagePath = null)
        Choice(draft.seed != null, stringResource(R.string.cd_generated), { onPick(generated.copy(seed = newSeed())) }, generated)
        Artwork.entries.forEachIndexed { i, art ->
            val style = draft.copy(artwork = art, seed = null, imagePath = null)
            Choice(draft.seed == null && draft.artwork == art, stringResource(R.string.cd_pattern, i + 1), { onPick(style) }, style)
        }
    }
}

@Composable
fun PhotoPanel(draft: CardStyle, error: Boolean, onPickPhoto: () -> Unit, onChange: (CardStyle) -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val has = draft.imagePath != null
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Action(Lucide.ImagePlus, stringResource(if (has) R.string.customize_change_photo else R.string.customize_pick_photo), onPickPhoto)
            if (has) Action(Lucide.Trash2, stringResource(R.string.customize_remove_photo)) { onChange(draft.copy(imagePath = null)) }
        }
        if (error) Text(stringResource(R.string.customize_photo_error), style = WalletType.Caption, color = WalletColors.Red)
        if (has) {
            Text(stringResource(R.string.customize_dim), style = WalletType.Label)
            Slider(
                draft.imageDim, { onChange(draft.copy(imageDim = it)) }, valueRange = 0.1f..0.7f,
                colors = SliderDefaults.colors(thumbColor = WalletColors.Ink, activeTrackColor = WalletColors.Ink, inactiveTrackColor = WalletColors.Segment),
            )
        }
    }

@Composable
fun Action(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.height(40.dp).pressable(onClick, CircleShape).border(1.dp, WalletColors.Surface3, CircleShape).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = WalletColors.Ink)
        Text(label, style = WalletType.BodyBold, color = WalletColors.Ink)
    }
}

@Composable
private fun ChoiceGrid(content: @Composable () -> Unit) =
    FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) { content() }

@Composable
private fun Choice(selected: Boolean, description: String, onClick: () -> Unit, style: CardStyle) {
    val ring by animateColorAsState(if (selected) WalletColors.Ink else Color.Transparent, label = "choiceRing")
    Box(
        Modifier.border(2.dp, ring, WalletDimens.TileShape).padding(4.dp)
            .pressable(onClick, WalletDimens.SwatchShape, Role.RadioButton)
            .semantics { contentDescription = description; this.selected = selected },
    ) { CardBackground(style, Modifier.size(68.dp, 43.dp).clip(WalletDimens.SwatchShape)) }
}
