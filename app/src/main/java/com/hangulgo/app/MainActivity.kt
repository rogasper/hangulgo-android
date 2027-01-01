package com.hangulgo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hangulgo.app.ui.screens.MainTabShell
import com.hangulgo.app.ui.theme.HangulgoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HangulgoTheme(darkTheme = false) {
                MainTabShell()
            }
        }
    }
}
