package com.atole.wallet.data.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private const val APK_TYPE = "application/vnd.android.package-archive"
private const val TIMEOUT_MILLIS = 10_000
private const val POLL_MILLIS = 300L
private val json = Json { ignoreUnknownKeys = true }

/** `path` es `latest` o `tags/<tag>`; devuelve null sin conexión o si el release no existe. */
suspend fun fetchRelease(repo: String, path: String): Release? = withContext(Dispatchers.IO) {
    runCatching {
        val connection = URL("https://api.github.com/repos/$repo/releases/$path").openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        try {
            json.decodeFromString<Release>(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}

/** Descarga con DownloadManager informando el avance (0..1); devuelve el id o lanza IOException. */
suspend fun Context.downloadApk(url: String, fileName: String, onProgress: (Float) -> Unit): Long {
    val manager = getSystemService(DownloadManager::class.java)
    getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.resolve(fileName)?.delete()
    val id = manager.enqueue(
        DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .setMimeType(APK_TYPE)
            .setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName),
    )
    while (true) {
        val (status, progress) = manager.query(DownloadManager.Query().setFilterById(id)).use { c ->
            if (!c.moveToFirst()) throw IOException("cancelled")
            fun long(column: String) = c.getLong(c.getColumnIndexOrThrow(column))
            val total = long(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val done = long(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            long(DownloadManager.COLUMN_STATUS).toInt() to if (total > 0) done.toFloat() / total else 0f
        }
        when (status) {
            DownloadManager.STATUS_SUCCESSFUL -> return id
            DownloadManager.STATUS_FAILED -> throw IOException("failed")
        }
        onProgress(progress)
        delay(POLL_MILLIS)
    }
}

/** Abre el instalador del sistema, que pide permitir "apps desconocidas" si hace falta. */
fun Context.installApk(downloadId: Long) {
    val uri = getSystemService(DownloadManager::class.java).getUriForDownloadedFile(downloadId) ?: return
    startActivity(
        Intent(Intent.ACTION_VIEW).setDataAndType(uri, APK_TYPE)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

fun Context.openReleasePage(repo: String) =
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/$repo/releases/latest")))
