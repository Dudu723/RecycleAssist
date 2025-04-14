package com.dadu.recyclingassist.domain.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.dadu.recyclingassist.navigation.Screen

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val contentDescriptionResId: Int
)