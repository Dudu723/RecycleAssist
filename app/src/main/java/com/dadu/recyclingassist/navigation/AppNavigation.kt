package com.dadu.recyclingassist.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dadu.recyclingassist.camera.CameraScreen
import com.dadu.recyclingassist.map.MapScreen
import com.dadu.recyclingassist.profile.ProfileScreen

sealed class Screen(val route: String) {
    data object Camera : Screen("camera")
    data object Map : Screen("map")
    data object Profile : Screen("profile")

}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Camera.route
            ) {
                composable(Screen.Camera.route) {
                    CameraScreen(navController = navController)
                }

                composable(Screen.Map.route) {
                    MapScreen(navController = navController)
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(navController = navController)
                }
            }
        }
    }
}