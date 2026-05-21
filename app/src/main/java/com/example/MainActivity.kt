package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FormScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.DiagnosticViewModel
import com.example.viewmodel.Screen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val viewModel: DiagnosticViewModel = ViewModelProvider(
      this,
      ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )[DiagnosticViewModel::class.java]

    setContent {
      MyApplicationTheme {
        val screen by viewModel.currentScreen.collectAsState()

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          AnimatedContent(
            targetState = screen,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
              fadeIn(animationSpec = tween(350)) togetherWith fadeOut(animationSpec = tween(350))
            },
            label = "ScreenTransition"
          ) { targetScreen ->
            when (targetScreen) {
              Screen.Dashboard -> DashboardScreen(
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize()
              )
              Screen.Form -> FormScreen(
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize()
              )
              Screen.Result -> ResultScreen(
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize()
              )
            }
          }
        }
      }
    }
  }
}

