// ProfileViewModel.kt
package com.dadu.recyclingassist.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadu.recyclingassist.data.repository.AuthRepository
import com.dadu.recyclingassist.domain.model.User
import com.dadu.recyclingassist.domain.model.UserStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _userStats = MutableStateFlow(UserStats())
    val userStats: StateFlow<UserStats> = _userStats.asStateFlow()

    init {
        observeCurrentUser()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                _currentUser.value = user
                if (user != null) {
                    calculateUserStats(user)
                }
            }
        }
    }

    private fun calculateUserStats(user: User) {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()

        // Calculate week start (Monday)
        calendar.timeInMillis = now
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val weekStart = calendar.timeInMillis

        // Calculate month start
        calendar.timeInMillis = now
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val monthStart = calendar.timeInMillis

        // For now, we'll use simple calculations
        // In a real app, you'd query scan history from Firebase
        val thisWeekScans = if (user.lastScanDate >= weekStart) {
            minOf(user.totalScans, 7) // Simplified calculation
        } else 0

        val thisMonthScans = if (user.lastScanDate >= monthStart) {
            minOf(user.totalScans, 30) // Simplified calculation
        } else 0

        // Calculate environmental impact (simplified estimates)
        // Removed environmental impact calculations

        val stats = UserStats(
            totalScans = user.totalScans,
            totalRecycledItems = user.totalRecycledItems,
            currentStreak = user.streakDays,
            longestStreak = user.streakDays, // Simplified - would track separately in real app
            materialBreakdown = user.materialStats,
            thisWeekScans = thisWeekScans,
            thisMonthScans = thisMonthScans
        )

        _userStats.value = stats
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}