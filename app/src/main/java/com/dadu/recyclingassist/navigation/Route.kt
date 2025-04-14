package com.dadu.recyclingassist.navigation

sealed class Screen(val route: String) {
    data object Camera : Screen("camera")
    data object Map : Screen("map")
    data object Profile : Screen("profile")

}
