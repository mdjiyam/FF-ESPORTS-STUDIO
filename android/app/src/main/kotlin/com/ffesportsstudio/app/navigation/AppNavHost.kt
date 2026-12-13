package com.ffesportsstudio.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ffesportsstudio.app.BuildConfig
import com.ffesportsstudio.app.splash.SplashScreen
import com.ffesportsstudio.feature.home.HomeScreen

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier,
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.HOME) {
                        // Remove the splash from the back stack so Back exits the app.
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(versionName = BuildConfig.VERSION_NAME)
        }
    }
}
