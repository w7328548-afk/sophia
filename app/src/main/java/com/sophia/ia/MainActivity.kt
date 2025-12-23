package com.sophia.ia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sophia.ia.data.local.PreferencesManager
import com.sophia.ia.presentation.navigation.Screen
import com.sophia.ia.presentation.navigation.SophiaNavigation
import com.sophia.ia.ui.theme.SophiaTheme

class MainActivity : ComponentActivity() {
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferencesManager = PreferencesManager(applicationContext)

        setContent {
            SophiaTheme {
                val onboardingCompleted by preferencesManager.onboardingCompletedFlow
                    .collectAsState(initial = false)

                val startDestination = if (onboardingCompleted) {
                    Screen.Chat.route
                } else {
                    Screen.Onboarding.route
                }

                SophiaNavigation(
                    preferencesManager = preferencesManager,
                    startDestination = startDestination
                )
            }
        }
    }
}