package com.tomatoclock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tomatoclock.app.ui.components.TimerViewModel
import com.tomatoclock.app.ui.screens.TimerScreen
import com.tomatoclock.app.ui.theme.Background
import com.tomatoclock.app.ui.theme.TomatoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TomatoTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding(),
                    color = Background,
                ) {
                    val viewModel: TimerViewModel = viewModel()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    TimerScreen(
                        state = state,
                        onToggle = viewModel::toggleTimer,
                        onReset = viewModel::reset,
                        onPreset = viewModel::setPreset,
                    )
                }
            }
        }
    }
}