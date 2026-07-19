package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainAppContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DualAppsViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: DualAppsViewModel = viewModel(factory = DualAppsViewModel.Factory)
      val themeMode by viewModel.themeMode.collectAsState()
      val dynamicColors by viewModel.dynamicColors.collectAsState()

      val isDarkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
      }

      MyApplicationTheme(
        darkTheme = isDarkTheme,
        dynamicColor = dynamicColors
      ) {
        MainAppContainer(viewModel = viewModel)
      }
    }
  }
}

