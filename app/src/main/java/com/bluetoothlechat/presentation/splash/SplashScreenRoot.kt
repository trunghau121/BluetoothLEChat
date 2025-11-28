package com.bluetoothlechat.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SplashScreenRoot(onFinished: () -> Unit) {
    LaunchedEffect(Unit) { delay(700); onFinished() }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("BLE Chat") }
}
