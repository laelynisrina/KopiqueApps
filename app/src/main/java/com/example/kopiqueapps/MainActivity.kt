package com.example.kopiqueapps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kopiqueapps.core.ComposeApp
import com.example.kopiqueapps.core.OrderManager
import com.example.kopiqueapps.core.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val isLogin = PreferenceManager
            .isLoggedIn(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        OrderManager.loadFromLocalStorage(this)
        setContent {
            ComposeApp()
        }
    }
}

annotation class AndroidEntryPoint
