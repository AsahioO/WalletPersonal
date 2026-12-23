package com.atole.wallet.data.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Asset(val name: String, @SerialName("browser_download_url") val url: String)

@Serializable
data class Release(@SerialName("tag_name") val tag: String, val body: String? = null, val assets: List<Asset> = emptyList()) {
    val version get() = tag.removePrefix("v")
    val apkUrl get() = assets.firstOrNull { it.name.endsWith(".apk") }?.url
}

fun isNewer(tag: String, current: String): Boolean {
    fun parts(version: String) = version.removePrefix("v").split('.').map { it.toIntOrNull() ?: 0 }
    val new = parts(tag)
    val old = parts(current)
    val diff = (0 until maxOf(new.size, old.size)).map { new.getOrElse(it) { 0 } - old.getOrElse(it) { 0 } }
    return (diff.firstOrNull { it != 0 } ?: 0) > 0
}

enum class NoteKind { HEADING, BULLET, TEXT }

data class Note(val kind: NoteKind, val text: String)

/** Subconjunto de Markdown de las notas: títulos, viñetas y párrafos; las `**negritas**` se resuelven al pintar. */
fun parseNotes(body: String): List<Note> = body.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
    val wholeBold = line.length > 4 && line.startsWith("**") && line.endsWith("**") && line.split("**").size == 3
    when {
        line.startsWith("#") -> Note(NoteKind.HEADING, line.trimStart('#').trim())
        wholeBold -> Note(NoteKind.HEADING, line.removeSurrounding("**"))
        line.startsWith("- ") || line.startsWith("* ") -> Note(NoteKind.BULLET, line.drop(2).trim())
        else -> Note(NoteKind.TEXT, line)
    }
}
