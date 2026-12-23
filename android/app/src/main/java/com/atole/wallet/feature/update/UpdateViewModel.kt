package com.atole.wallet.feature.update

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.atole.wallet.R
import com.atole.wallet.data.update.Release
import com.atole.wallet.data.update.downloadApk
import com.atole.wallet.data.update.fetchRelease
import com.atole.wallet.data.update.installApk
import com.atole.wallet.data.update.isNewer
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Download {
    data object Idle : Download
    data class Running(val progress: Float) : Download
    data class Ready(val id: Long) : Download
    data object Failed : Download
}

sealed interface UpdatePrompt {
    val release: Release

    data class Available(override val release: Release, val download: Download = Download.Idle) : UpdatePrompt
    data class WhatsNew(override val release: Release) : UpdatePrompt
}

private const val KEY_SEEN = "seen_version"

class UpdateViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("wallet", Context.MODE_PRIVATE)
    private val info = app.packageManager.getPackageInfo(app.packageName, 0)
    val installed = info.versionName.orEmpty()
    private val repo = app.getString(R.string.update_repo)
    private val _prompt = MutableStateFlow<UpdatePrompt?>(null)
    val prompt = _prompt.asStateFlow()

    init {
        viewModelScope.launch {
            val seen = prefs.getString(KEY_SEEN, null)
            val freshInstall = seen == null && info.firstInstallTime == info.lastUpdateTime
            if (freshInstall) markSeen()
            val news = if (!freshInstall && seen != installed) fetchRelease(repo, "tags/$installed") else null
            if (news != null) _prompt.value = UpdatePrompt.WhatsNew(news) else checkLatest()
        }
    }

    private suspend fun checkLatest() {
        val latest = fetchRelease(repo, "latest") ?: return
        if (latest.apkUrl != null && isNewer(latest.tag, installed)) _prompt.value = UpdatePrompt.Available(latest)
    }

    fun dismiss() {
        val current = _prompt.value
        _prompt.value = null
        if (current !is UpdatePrompt.WhatsNew) return
        markSeen()
        viewModelScope.launch { checkLatest() }
    }

    fun update() {
        val current = _prompt.value as? UpdatePrompt.Available ?: return
        when (val download = current.download) {
            is Download.Running -> Unit
            is Download.Ready -> app.installApk(download.id)
            else -> start(current.release)
        }
    }

    private fun start(release: Release) = viewModelScope.launch {
        val url = release.apkUrl ?: return@launch
        set(Download.Running(0f))
        try {
            val id = app.downloadApk(url, "Wallet-${release.version}.apk") { set(Download.Running(it)) }
            set(Download.Ready(id))
            app.installApk(id)
        } catch (e: IOException) {
            set(Download.Failed)
        }
    }

    private fun set(download: Download) = _prompt.update { (it as? UpdatePrompt.Available)?.copy(download = download) ?: it }

    private fun markSeen() = prefs.edit { putString(KEY_SEEN, installed) }
}
