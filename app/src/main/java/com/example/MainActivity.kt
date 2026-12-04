package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.ui.auth.AuthScreen
import com.example.ui.call.CallScreen
import com.example.ui.home.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val auth = FirebaseAuth.getInstance()
                var currentScreen by remember {
                    mutableStateOf(if (auth.currentUser != null) "home" else "auth")
                }
                var activeCallId by remember { mutableStateOf<String?>(null) }

                when {
                    activeCallId != null -> {
                        CallScreen(
                            callId = activeCallId!!,
                            onCallEnded = { activeCallId = null }
                        )
                    }
                    currentScreen == "auth" -> {
                        AuthScreen(
                            onAuthenticated = { currentScreen = "home" }
                        )
                    }
                    else -> {
                        HomeScreen(
                            onSignOut = { currentScreen = "auth" },
                            onStartCall = { callId -> activeCallId = callId }
                        )
                    }
                }
            }
        }
    }
}
