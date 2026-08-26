package com.example.pdftron.core.state

import com.example.pdftron.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Data class representing global application state.
 */
data class AppStateData(
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val token: String? = null
)

/**
 * Global AppStateManager managing application-wide states (login status, current user, auth tokens).
 * Similar to LoadingManager, this is a thread-safe singleton with StateFlow support,
 * allowing any screen, Composable, ViewModel or Repository to observe and update global states.
 */
object AppStateManager {
    private val _appState = MutableStateFlow(AppStateData())
    val appState: StateFlow<AppStateData> = _appState.asStateFlow()

    /**
     * Helper to read current login status immediately.
     */
    val isLoggedIn: Boolean
        get() = _appState.value.isLoggedIn

    /**
     * Helper to read current logged-in user immediately.
     */
    val currentUser: User?
        get() = _appState.value.currentUser

    /**
     * Updates login state upon successful authentication.
     */
    fun setLoggedIn(isLoggedIn: Boolean, user: User? = null, token: String? = null) {
        _appState.update {
            it.copy(
                isLoggedIn = isLoggedIn,
                currentUser = user,
                token = token
            )
        }
    }

    /**
     * Clears all session states upon logout.
     */
    fun logout() {
        _appState.update {
            AppStateData(
                isLoggedIn = false,
                currentUser = null,
                token = null
            )
        }
    }
}
