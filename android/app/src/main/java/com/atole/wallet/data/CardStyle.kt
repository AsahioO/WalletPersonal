package com.atole.wallet.data

import androidx.room.ColumnInfo
import java.io.File

/** Aspecto de una tarjeta: `seed` cambia la figura fija por una generada; `imagePath` la cubre con una foto. */
data class CardStyle(
    val color: String,
    val artwork: Artwork,
    val accent: String? = null,
    val seed: Long? = null,
    val imagePath: String? = null,
    @ColumnInfo(defaultValue = "0.3") val imageDim: Float = DEFAULT_DIM,
) {
    companion object {
        const val DEFAULT_DIM = 0.3f
    }
}

fun deleteCardImage(path: String?) {
    path?.let { File(it).delete() }
}
