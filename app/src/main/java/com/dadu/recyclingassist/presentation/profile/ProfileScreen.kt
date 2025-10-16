package com.dadu.recyclingassist.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.dadu.recyclingassist.presentation.profile.components.MaterialBreakdownCard
import com.dadu.recyclingassist.presentation.profile.components.QuickStatsSection
import com.dadu.recyclingassist.presentation.profile.components.RecentActivityCard
import com.dadu.recyclingassist.presentation.profile.components.UserProfileHeader

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val user by viewModel.currentUser.collectAsState()
    val stats by viewModel.userStats.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        item {
            UserProfileHeader(
                user = user,
                onSignOut = { viewModel.signOut() }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Quick Stats Cards
        item {
            QuickStatsSection(stats)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Material Breakdown
        item {
            MaterialBreakdownCard(stats.materialBreakdown)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Recent Activity Summary
        item {
            RecentActivityCard(stats)
        }

        item {
            Spacer(modifier = Modifier.height(100.dp)) // Bottom padding for navigation
        }
    }
}

