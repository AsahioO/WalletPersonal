package com.atole.wallet.core.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.toColor
import com.atole.wallet.data.CardStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.random.Random

/** Por debajo de esta luminancia el texto blanco contrasta más que el negro. */
private const val DARK_LUMINANCE = 0.18f
private const val VIEW_W = 340f
private const val VIEW_H = 214f

val CardStyle.isDark: Boolean get() = imagePath != null || color.toColor().luminance() < DARK_LUMINANCE

@Composable
fun CardBackground(style: CardStyle, modifier: Modifier = Modifier, parallax: Float = 0f) {
    val accent = style.accent?.toColor()
    Box(modifier.background(style.color.toColor())) {
        val layer = Modifier.matchParentSize().graphicsLayer { translationY = parallax * density }
        if (style.seed != null) {
            val ink = if (style.isDark) Color.White else Color.Black
            GeneratedArt(style.seed, accent ?: ink.copy(alpha = 0.35f), ink, layer)
        } else {
            val tint = accent?.let { ColorFilter.tint(it) }
            Image(painterResource(style.artwork.drawable), null, layer, contentScale = ContentScale.Crop, colorFilter = tint)
        }
        style.imagePath?.let { path ->
            rememberCardImage(path)?.let { Image(it, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop) }
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = style.imageDim)))
        }
    }
}

@Composable
fun ColorSwatch(style: CardStyle, modifier: Modifier = Modifier) {
    CardBackground(style, modifier.size(48.dp, 32.dp).clip(WalletDimens.SwatchShape))
}

@Composable
private fun rememberCardImage(path: String): ImageBitmap? = produceState<ImageBitmap?>(null, path) {
    value = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(path)?.asImageBitmap() }
}.value

enum class Figure { CIRCLE, RING, HALF, QUARTER, BAR }

/** Figura en coordenadas de la tarjeta (340×214); `tone` elige acento, acento suave o tinta. */
data class Placed(val figure: Figure, val x: Float, val y: Float, val size: Float, val turns: Int, val tone: Int)

/** Rejilla de 5×4 y tamaños escalonados: composiciones tipo Bauhaus, siempre las mismas para un `seed`. */
fun generateFigures(seed: Long): List<Placed> {
    val random = Random(seed)
    return List(random.nextInt(3, 6)) {
        Placed(
            Figure.entries.random(random),
            x = random.nextInt(5) * VIEW_W / 4,
            y = random.nextInt(4) * VIEW_H / 3,
            size = random.nextInt(3, 9) * 24f,
            turns = random.nextInt(4),
            tone = random.nextInt(3),
        )
    }
}

@Composable
private fun GeneratedArt(seed: Long, accent: Color, ink: Color, modifier: Modifier) {
    val figures = generateFigures(seed)
    val tones = listOf(accent, accent.copy(alpha = accent.alpha * 0.55f), ink.copy(alpha = 0.14f))
    Canvas(modifier) {
        val zoom = max(size.width / VIEW_W, size.height / VIEW_H)
        scale(zoom, pivot = Offset.Zero) { figures.forEach { draw(it, tones[it.tone]) } }
    }
}

private fun DrawScope.draw(p: Placed, color: Color) = rotate(p.turns * 90f, Offset(p.x, p.y)) {
    val r = p.size / 2
    val center = Offset(p.x, p.y)
    when (p.figure) {
        Figure.CIRCLE -> drawCircle(color, r, center)
        Figure.RING -> drawCircle(color, r, center, style = Stroke(p.size * 0.16f))
        Figure.HALF -> drawArc(color, 180f, 180f, true, Offset(p.x - r, p.y - r), Size(p.size, p.size))
        Figure.QUARTER -> drawArc(color, 180f, 90f, true, Offset(p.x - p.size, p.y - p.size), Size(p.size * 2, p.size * 2))
        Figure.BAR -> drawRoundRect(color, Offset(p.x - p.size, p.y - r * 0.36f), Size(p.size * 2, r * 0.72f), CornerRadius(r * 0.36f))
    }
}
