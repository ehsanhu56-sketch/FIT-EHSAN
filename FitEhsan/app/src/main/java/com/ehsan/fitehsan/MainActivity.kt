package com.ehsan.fitehsan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ehsan.fitehsan.ui.navigation.FitEhsanNavHost
import com.ehsan.fitehsan.ui.theme.FitEhsanTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FitEhsanApp).container

        setContent {
            FitEhsanTheme {
                FitEhsanNavHost(container = container)
            }
        }
    }
}
