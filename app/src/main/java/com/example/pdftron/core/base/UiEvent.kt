package com.example.pdftron.core.base

/**
 * Common UI Events for one-time side effects (e.g. Snackbars, Toasts, Navigation).
 */
interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data class ShowSnackbar(val message: String) : UiEvent
    data class Navigate(val route: String) : UiEvent
}
