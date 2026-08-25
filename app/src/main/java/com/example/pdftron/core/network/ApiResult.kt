package com.example.pdftron.core.network

/**
 * Generic wrapper for API responses and data states.
 */
sealed interface ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>
    data class Error(val message: String, val code: Int? = null, val cause: Throwable? = null) : ApiResult<Nothing>
    data object Loading : ApiResult<Nothing>
}
