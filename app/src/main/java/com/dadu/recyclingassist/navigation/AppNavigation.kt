// AppNavigation.kt
package com.dadu.recyclingassist.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dadu.recyclingassist.presentation.auth.AuthViewModel
import com.dadu.recyclingassist.presentation.auth.LoginScreen
import com.dadu.recyclingassist.presentation.auth.SignUpScreen
import com.dadu.recyclingassist.presentation.camera.CameraScreen
import com.dadu.recyclingassist.presentation.map.MapScreen
import com.dadu.recyclingassist.presentation.profile.ProfileScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    if (authState.isLoggedIn) {
        // User is logged in - show main app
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
    } else {
        // User is not logged in - show authentication flow
        NavHost(
            navController = navController,
            startDestination = AuthScreen.Login.route
        ) {
            composable(AuthScreen.Login.route) {
                LoginScreen(
                    onNavigateToSignUp = {
                        navController.navigate(AuthScreen.SignUp.route)
                    },
                    onLoginSuccess = {
                        // Navigation will happen automatically when authState.isLoggedIn becomes true
                    },
                    viewModel = authViewModel
                )
            }

            composable(AuthScreen.SignUp.route) {
                SignUpScreen(
                    onNavigateToLogin = {
                        navController.navigate(AuthScreen.Login.route) {
                            popUpTo(AuthScreen.Login.route) { inclusive = true }
                        }
                    },
                    onSignUpSuccess = {
                        // Navigation will happen automatically when authState.isLoggedIn becomes true
                    },
                    viewModel = authViewModel
                )
            }
        }
    }
}

// AuthScreen.kt

sealed class AuthScreen(val route: String) {
    data object Login : AuthScreen("login")
    data object SignUp : AuthScreen("signup")
}