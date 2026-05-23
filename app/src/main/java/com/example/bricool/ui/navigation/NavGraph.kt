package com.example.bricool.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bricool.ui.MainViewModel
import com.example.bricool.ui.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Map : Screen("map")
    object Chatbot : Screen("chatbot")
    object ProviderDetail : Screen("provider_detail")
}

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController, viewModel)
        }
        composable(Screen.Map.route) {
            MapScreen(navController, viewModel)
        }
        composable(Screen.Chatbot.route) {
            ChatbotScreen(navController, viewModel)
        }
        composable(Screen.ProviderDetail.route) {
            val provider by viewModel.selectedProvider.collectAsState()
            provider?.let {
                ProviderDetailScreen(navController, it)
            }
        }
    }
}
