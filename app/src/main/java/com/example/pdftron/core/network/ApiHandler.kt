package com.example.pdftron.core.network

import com.example.pdftron.core.loading.LoadingManager
import com.example.pdftron.core.utils.DefaultDispatcherProvider
import com.example.pdftron.core.utils.DispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/**
 * Universal helper function to execute API calls with:
 * 1. Automatic Universal Loading indicator display
 * 2. Background thread execution
 * 3. Consistent error handling and ApiResult wrapping
 */
suspend fun <T> safeApiCall(
    showGlobalLoading: Boolean = true,
    dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider(),
    apiCall: suspend () -> T
): ApiResult<T> {
    return withContext(dispatcherProvider.io) {
        val execution = suspend {
            try {
                val result = apiCall()
                ApiResult.Success(result)
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (throwable: Throwable) {
                ApiResult.Error(
                    message = throwable.localizedMessage ?: "Đã xảy ra lỗi không xác định",
                    cause = throwable
                )
            }
        }

        if (showGlobalLoading) {
            LoadingManager.withLoading {
                execution()
            }
        } else {
            execution()
        }
    }
}
