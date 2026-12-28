package com.g_larm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.g_larm.ui.MainScreen
import com.g_larm.ui.MainViewModel
import com.g_larm.ui.theme.GlarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val userPreferences by mainViewModel.userPreferences.collectAsState()

            GlarmTheme(
                themeMode = userPreferences.themeMode
            ) {
                MainScreen(viewModel = mainViewModel)
            }
        }
    }
}
