package com.example.app.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GreetingScreen(greeting: String) {
    Text(greeting, Modifier.padding(24.dp), style = MaterialTheme.typography.headlineMedium)
}
