package com.example.pdftron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pdftron.core.state.AppStateManager
import com.example.pdftron.ui.home.HomeScreen
import com.example.pdftron.ui.login.LoginScreen

/**
 * Main application navigation component.
 * Manages navigation between LoginScreen and HomeScreen based on global AppStateManager.
 *
 * @param modifier Modifier for styling the navigation container
 * @param navController Navigation controller managing app backstack
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    // Đọc trạng thái từ AppStateManager toàn cục (có thể truy cập ở bất kỳ đâu trong app)
    val appState by AppStateManager.appState.collectAsState()
    val startDestination = if (appState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToLogin = {
                    AppStateManager.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
