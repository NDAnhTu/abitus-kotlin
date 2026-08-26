package com.example.pdftron.ui.navigation

/**
 * Sealed class representing app navigation routes.
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
}
