package com.example.pdftron.ui.login

import com.example.pdftron.data.model.User

/**
 * UI State for the Login screen.
 */
data class LoginUiState(
    val studentId: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null
)
