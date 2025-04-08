package com.dadu.recyclingassist.navgraph

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun RecycleAssistApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "camera",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("camera") {
                CameraScreen(navController = navController)
            }
            composable("map") {
                MapScreen(navController = navController)
            }
            composable("profile") {
                ProfileScreen(navController = navController)
            }
            composable(
                "results/{objectType}",
                arguments = listOf(navArgument("objectType") { type = NavType.StringType })
            ) { backStackEntry ->
                val objectType = backStackEntry.arguments?.getString("objectType") ?: "unknown"
                ResultsScreen(
                    objectType = objectType,
                    navController = navController
                )
            }
        }
    }
}