package com.example.securesession

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.securesession.data.OtpManager
import com.example.securesession.ui.LoginScreen
import com.example.securesession.ui.OtpScreen
import com.example.securesession.ui.SessionScreen
import com.example.securesession.ui.theme.SecureSessionTheme
import com.example.securesession.viewmodel.AuthViewModel
import timber.log.Timber

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }

        enableEdgeToEdge()
        setContent {
            SecureSessionTheme {
                val navController = rememberNavController()
                val otpManager = remember { OtpManager() }
                val authViewModel = remember { AuthViewModel(otpManager) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(navController, authViewModel)
                        }
                        composable("otp") {
                            OtpScreen(navController, authViewModel)
                        }
                        composable("session") {
                            SessionScreen(navController, authViewModel)
                        }
                    }
                }
            }
        }
    }
}