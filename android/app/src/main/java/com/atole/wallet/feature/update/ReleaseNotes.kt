package com.atole.wallet.feature.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.Dot
import com.atole.wallet.data.update.Note
import com.atole.wallet.data.update.NoteKind

/** Alto máximo de las notas: deja los botones a la vista sin desplazar la hoja. */
private const val NOTES_MAX_HEIGHT = 0.38f

@Composable
fun ReleaseNotes(notes: List<Note>) {
    val maxHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } * NOTES_MAX_HEIGHT
    Column(
        Modifier.fillMaxWidth().clip(WalletDimens.PanelShape).background(WalletColors.Surface2)
            .heightIn(max = maxHeight).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        notes.forEach { note ->
            when (note.kind) {
                NoteKind.HEADING -> Text(bold(note.text), style = WalletType.CardTitle)
                NoteKind.TEXT -> Paragraph(note.text)
                NoteKind.BULLET -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Dot(WalletColors.GreenSoft, Modifier.padding(top = 6.dp))
                    Paragraph(note.text)
                }
            }
        }
    }
}

@Composable
private fun Paragraph(text: String) {
    Text(bold(text), style = WalletType.BodyBold.copy(fontWeight = FontWeight.Medium, lineHeight = 19.sp), color = WalletColors.Text2)
}

private fun bold(text: String) = buildAnnotatedString {
    text.split("**").forEachIndexed { i, part ->
        if (i % 2 == 0) append(part)
        else withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = WalletColors.Ink)) { append(part) }
    }
}
