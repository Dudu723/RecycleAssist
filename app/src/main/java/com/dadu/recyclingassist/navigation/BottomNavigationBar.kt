package com.dadu.recyclingassist.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dadu.recycleassist.R

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem(
            screen = Screen.Map,
            icon = Icons.Default.LocationOn,
            contentDescriptionResId = R.string.map_screen
        ),

        BottomNavItem(
            screen = Screen.Camera,
            icon = Icons.Default.AddCircle,
            contentDescriptionResId = R.string.camera_screen
        ),

        BottomNavItem(
            screen = Screen.Profile,
            icon = Icons.Default.Person,
            contentDescriptionResId = R.string.profile_screen
        )
    )

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.screen.route.replaceFirstChar { it.uppercase() }) },
                selected = currentRoute == item.screen.route,
                onClick = {
                    if (currentRoute != item.screen.route) {
                        navController.navigate(item.screen.route) {
                            launchSingleTop = true
                            popUpTo(navController.graph.startDestinationId)
                        }
                    }
                }
            )
        }
    }
}

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val contentDescriptionResId: Int
)
