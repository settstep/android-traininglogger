package com.settekorn.traininglogger.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.settekorn.traininglogger.ui.screens.*

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {

            HomeScreen(
                onTrainingClick = {
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable("settings") {
            SettingsScreen()
        }
    }
}