package com.dadu.recyclingassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dadu.recyclingassist.navigation.AppNavigation
import com.dadu.recyclingassist.ui.theme.RecyclingAssistTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RecyclingAssistTheme {
                AppNavigation()
            }
        }
    }
}

