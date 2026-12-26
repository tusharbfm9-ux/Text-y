package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ai.configureAppCheck
import com.example.ui.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GeminiChatViewModel
import com.example.viewmodel.NexusViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: NexusViewModel by viewModels()
  private val chatViewModel: GeminiChatViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Configure App Check before UI or Firebase operations
    configureAppCheck(this, intent)

    setContent {
      val isDarkTheme by viewModel.isDarkTheme.collectAsState()
      MyApplicationTheme(darkTheme = isDarkTheme) {
        MainScreen(viewModel = viewModel, chatViewModel = chatViewModel)
      }
    }
  }
}
