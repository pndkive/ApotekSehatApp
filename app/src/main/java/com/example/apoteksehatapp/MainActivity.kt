package com.example.apoteksehatapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.apoteksehatapp.ui.BuyerScreen
import com.example.apoteksehatapp.ui.MedicineScreen
import com.example.apoteksehatapp.ui.LoginScreen
import com.example.apoteksehatapp.ui.theme.ApotekSehatAppTheme
import com.example.apoteksehatapp.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ApotekSehatAppTheme {
                val context = LocalContext.current
                val authViewModel: AuthViewModel = viewModel()
                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    authViewModel.checkSession(context)
                }

                val startDest = if (!authViewModel.isLoginSuccess) {
                    "login"
                } else {
                    if (authViewModel.userEmail == "haloapoteksehat@gmail.com") {
                        "admin_home"
                    } else {
                        "buyer_home"
                    }
                }

                NavHost(navController = navController, startDestination = startDest) {

                    composable("login") {
                        LoginScreen(
                            viewModel = authViewModel,
                            onLoginSuccess = {
                                val destination = if (authViewModel.userEmail == "haloapoteksehat@gmail.com") "admin_home" else "buyer_home"

                                navController.navigate(destination) {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("admin_home") {
                        MedicineScreen(
                            onLogout = {
                                authViewModel.logout(context)
                                navController.navigate("login") {
                                    popUpTo("admin_home") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("buyer_home") {
                        BuyerScreen(
                            onLogout = {
                                authViewModel.logout(context)
                                navController.navigate("login") {
                                    popUpTo("buyer_home") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}