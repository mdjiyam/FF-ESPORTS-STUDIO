package com.ffesportsstudio.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ffesportsstudio.app.navigation.AppNavHost
import com.ffesportsstudio.core.design.theme.FfEsportsStudioTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate(). Shows the system splash,
        // then switches to the post-splash theme.
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // The app is dark-only, so keep system bar icons light over transparent bars.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            FfEsportsStudioTheme {
                AppNavHost()
            }
        }
    }
}
