package com.atole.wallet.core.ui

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Clic corto de baja latencia; más agudo y suave cuanto más seguidos llegan los ticks. */
class TickSound(private val pool: SoundPool, private val id: Int) {
    private var last = 0L

    fun play() {
        val now = SystemClock.uptimeMillis()
        val gap = now - last
        if (gap < MIN_GAP_MS) return
        last = now
        val speed = (1f - (gap - MIN_GAP_MS) / 200f).coerceIn(0f, 1f)
        val volume = 0.7f - speed * 0.25f
        pool.play(id, volume, volume, 1, 0, 0.9f + speed * 0.3f)
    }

    private companion object {
        const val MIN_GAP_MS = 35L
    }
}

@Composable
fun rememberTickSound(@RawRes res: Int): TickSound {
    val context = LocalContext.current
    val sound = remember(res) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build()
        TickSound(pool, pool.load(context, res, 1)) to pool
    }
    DisposableEffect(sound) { onDispose { sound.second.release() } }
    return sound.first
}
