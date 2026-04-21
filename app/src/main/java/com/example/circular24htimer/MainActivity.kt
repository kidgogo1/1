package com.example.circular24htimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.example.circular24htimer.di.AppContainer
import com.example.circular24htimer.presentation.timer.TimerScreen
import com.example.circular24htimer.ui.theme.Circular24hTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Circular24hTimerTheme {
                val container = remember { AppContainer(applicationContext) }
                val viewModel = remember { container.provideTimerViewModel() }
                TimerScreen(viewModel = viewModel)
            }
        }
    }
}
