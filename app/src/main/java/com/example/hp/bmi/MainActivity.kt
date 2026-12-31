package com.example.hp.bmi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.hp.bmi.ui.navigation.BmiNavHost
import com.example.hp.bmi.ui.navigation.Routes
import com.example.hp.bmi.ui.theme.BmiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as BmiApplication).container
        val startDestination = if (container.profileRepository.isRegistered()) {
            Routes.CALCULATOR
        } else {
            Routes.REGISTRATION
        }

        setContent {
            BmiTheme {
                BmiNavHost(
                    container = container,
                    startDestination = startDestination,
                    onExit = { finish() },
                )
            }
        }
    }
}
