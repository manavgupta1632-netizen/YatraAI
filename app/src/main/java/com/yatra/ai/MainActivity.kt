package com.yatra.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yatra.ai.domain.model.ThemePreference
import com.yatra.ai.ui.YatraApp
import com.yatra.ai.ui.YatraViewModel
import com.yatra.ai.ui.theme.YatraAITheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: YatraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val trips by viewModel.trips.collectAsStateWithLifecycle()
            val darkTheme = when (preferences.theme) {
                ThemePreference.System -> isSystemInDarkTheme()
                ThemePreference.Light -> false
                ThemePreference.Dark -> true
            }
            SideEffect {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
            YatraAITheme(darkTheme = darkTheme) {
                YatraApp(
                    preferences, trips, viewModel.history, viewModel.planner,
                    viewModel::addJourney, viewModel::setCompleted, viewModel::setTheme, viewModel::setReducedMotion,
                    viewModel::finishWelcome, viewModel::setInterest, viewModel::toggleSample
                )
            }
        }
    }
}
