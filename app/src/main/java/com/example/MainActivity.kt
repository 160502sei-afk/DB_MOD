package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MainDashboardApp
import com.example.ui.state.PksViewModel
import com.example.ui.theme.DamaiPksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val pksViewModel: PksViewModel = viewModel()
            val uiState by pksViewModel.uiState.collectAsStateWithLifecycle()
            DamaiPksTheme(themeId = uiState.settings.themeId) {
                MainDashboardApp(pksViewModel = pksViewModel)
            }
        }
    }
}
