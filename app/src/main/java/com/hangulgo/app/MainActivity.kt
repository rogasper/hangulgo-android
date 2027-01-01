package com.hangulgo.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.hangulgo.app.ui.screens.MainTabShell
import com.hangulgo.app.ui.theme.HangulgoTheme
import com.hangulgo.app.ui.viewmodel.HangulGoViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: HangulGoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleDeepLink(intent?.dataString)
        setContent {
            HangulgoTheme(darkTheme = false) {
                MainTabShell(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.dataString)
    }
}
