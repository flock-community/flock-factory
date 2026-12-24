package com.example.app.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.app.app.ui.GreetingScreen
import com.example.app.domain.greeting

@Composable
fun App() {
    MaterialTheme { GreetingScreen(greeting("Ada")) }
}
