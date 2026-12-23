package com.atole.wallet.data.seed

import com.atole.wallet.data.AccountKind
import com.atole.wallet.data.Artwork
import com.atole.wallet.data.CardStyle
import com.atole.wallet.data.MovementIcon
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SeedFile(val categories: Categories, val presets: List<Preset>, val merchantIcons: Map<MovementIcon, List<String>> = emptyMap())

@Serializable
data class Category(val label: String, val icon: MovementIcon)

@Serializable
data class Categories(val expense: List<Category>, val income: List<Category>)

@Serializable
data class Preset(
    val name: String,
    val description: String,
    val kind: AccountKind,
    val color: String,
    val artwork: Artwork,
    val icon: MovementIcon,
) {
    val style get() = CardStyle(color, artwork)
}

private val json = Json { ignoreUnknownKeys = true }

fun parseSeed(text: String): SeedFile = json.decodeFromString(text)
