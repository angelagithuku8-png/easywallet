package com.chelsea.transactions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chelsea.transactions.ui.HomeScreen
import com.chelsea.transactions.ui.LoginScreen
import com.chelsea.transactions.ui.SignUpScreen
import com.chelsea.transactions.ui.theme.TransactionsTheme
import com.chelsea.transactions.viewmodel.AuthViewModel
import com.chelsea.transactions.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TransactionsTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val transactionViewModel: TransactionViewModel = viewModel()
                val currentUser by authViewModel.currentUser.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = if (currentUser == null) "login" else "home"
                ) {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { email, password ->
                                authViewModel.login(email, password)
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToSignUp = {
                                navController.navigate("signup")
                            }
                        )
                    }
                    composable("signup") {
                        SignUpScreen(
                            onSignUpSuccess = { name, email, phone, password ->
                                authViewModel.signUp(name, email, phone, password)
                                navController.navigate("home") {
                                    popUpTo("signup") { inclusive = true }
                                }
                            },
                            onNavigateToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            authViewModel = authViewModel,
                            transactionViewModel = transactionViewModel,
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
