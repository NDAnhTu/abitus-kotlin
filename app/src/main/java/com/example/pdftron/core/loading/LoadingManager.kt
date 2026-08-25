package com.example.pdftron.core.loading

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Singleton manager to track global loading state across all API requests and async operations.
 * Thread-safe reference counting ensures that concurrent requests don't prematurely hide the spinner.
 */
object LoadingManager {
    private val _loadingCount = MutableStateFlow(0)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun showLoading() {
        _loadingCount.update { count ->
            val newCount = count + 1
            _isLoading.value = newCount > 0
            newCount
        }
    }

    fun hideLoading() {
        _loadingCount.update { count ->
            val newCount = (count - 1).coerceAtLeast(0)
            _isLoading.value = newCount > 0
            newCount
        }
    }

    /**
     * Executes the given suspending block with universal loading indicator automatically enabled.
     */
    suspend fun <T> withLoading(block: suspend () -> T): T {
        showLoading()
        return try {
            block()
        } finally {
            hideLoading()
        }
    }
}
