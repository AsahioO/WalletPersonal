package com.atole.wallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletTheme
import com.atole.wallet.feature.home.HomeScreen
import com.atole.wallet.feature.onboarding.OnboardingScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        setContent {
            WalletTheme {
                var onboarded by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_ONBOARDED, false)) }
                Crossfade(onboarded, animationSpec = Motion.decelerate(), label = "onboarding") { done ->
                    if (done) HomeScreen()
                    else OnboardingScreen {
                        prefs.edit { putBoolean(KEY_ONBOARDED, true) }
                        onboarded = true
                    }
                }
            }
        }
    }

    private companion object {
        const val PREFS = "wallet"
        const val KEY_ONBOARDED = "onboarding_done"
    }
}
