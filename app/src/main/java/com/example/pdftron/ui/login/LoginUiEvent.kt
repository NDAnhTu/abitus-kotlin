package com.example.pdftron.ui.login

import com.example.pdftron.core.base.UiEvent

/**
 * Specific UI Events for Login screen.
 */
sealed interface LoginUiEvent : UiEvent {
    data class LoginSuccess(val message: String) : LoginUiEvent
    data class LoginFailed(val error: String) : LoginUiEvent
}
