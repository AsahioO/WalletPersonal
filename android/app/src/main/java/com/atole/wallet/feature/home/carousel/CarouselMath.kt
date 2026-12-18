package com.atole.wallet.feature.home.carousel

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign

data class Pose(val y: Float, val scale: Float, val alpha: Float, val z: Float)

/** Constantes del carrusel; las distancias están en dp, igual que en la versión web. */
object CarouselSpec {
    const val DP_PER_CARD = 56f
    const val SPACING = 32.5f
    const val CURVE = 1.05f
    const val MIN_SCALE = 0.58f
    const val SCALE_STEP = 0.058f
    const val FLING_CARDS_PER_DP_S = 0.00384f
    const val MAX_FLING_CARDS = 4.5f
    const val MAX_TILT = 8f
    const val TAP_SELECT_RADIUS = 0.35f
    const val SCATTER = 0.78f
    const val SCATTER_SCALE = 0.72f
}

fun wrap(i: Int, n: Int) = ((i % n) + n) % n

/** Distancia más corta (con vuelta) de la tarjeta `i` a la posición actual, en (-n/2, n/2]. */
fun deltaOf(i: Int, pos: Float, n: Int): Float {
    var d = ((i - pos) % n + n) % n
    if (d > n / 2f) d -= n
    return d
}

fun activeIndex(pos: Float, n: Int) = if (n == 0) 0 else wrap(pos.roundToInt(), n)

fun pose(delta: Float, heightDp: Float, n: Int): Pose = with(CarouselSpec) {
    val abs = abs(delta)
    val vf = (heightDp / 520f).coerceIn(0.84f, 1f)
    val fadeAt = minOf(5.2f, n / 2f - 0.1f) - 0.55f
    Pose(
        y = sign(delta) * (abs * SPACING - abs.pow(1.45f) * CURVE) * vf,
        scale = maxOf(MIN_SCALE, 1 - abs * SCALE_STEP),
        alpha = if (abs > fadeAt) (1 - (abs - fadeAt) / 0.55f).coerceIn(0f, 1f) else 1f,
        z = 1000 - abs * 100,
    )
}

fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
