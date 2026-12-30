package com.gatemuster.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gatemuster.app.di.AppContainer
import com.gatemuster.app.presentation.navigation.AppNavigation
import com.gatemuster.app.presentation.theme.GateMusterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val container = AppContainer(this)
        setContent { GateMusterTheme { AppNavigation(container) } }
    }
}
