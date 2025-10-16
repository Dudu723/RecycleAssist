package com.dadu.recyclingassist.presentation.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun QuickStatsSection(stats: com.dadu.recyclingassist.domain.model.UserStats) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Your Impact",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            item {
                StatCard(
                    icon = Icons.Default.QrCodeScanner,
                    value = stats.totalScans.toString(),
                    label = "Total Scans",
                    color = Color(0xFF2196F3)
                )
            }
            item {
                StatCard(
                    icon = Icons.Default.Recycling,
                    value = stats.totalRecycledItems.toString(),
                    label = "Items Recycled",
                    color = Color(0xFF4CAF50)
                )
            }
            item {
                StatCard(
                    icon = Icons.Default.LocalFireDepartment,
                    value = stats.currentStreak.toString(),
                    label = "Day Streak",
                    color = Color(0xFFFF9800)
                )
            }
            item {
                StatCard(
                    icon = Icons.Default.Timeline,
                    value = stats.thisWeekScans.toString(),
                    label = "This Week",
                    color = Color(0xFF9C27B0)
                )
            }
        }
    }
}
