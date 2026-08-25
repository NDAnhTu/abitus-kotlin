package com.example.pdftron.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdftron.core.loading.LoadingManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel providing:
 * 1. Coroutine launching with automated universal loading tracking
 * 2. Channel-based one-time UI event emission
 */
abstract class BaseViewModel : ViewModel() {

    private val _uiEventChannel = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<UiEvent> = _uiEventChannel.receiveAsFlow()

    /**
     * Send a one-time event to the UI layer
     */
    protected fun sendEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEventChannel.send(event)
        }
    }

    /**
     * Helper to launch coroutines with optional automatic universal loading tracking and error handling
     */
    protected fun launchWithLoading(
        showLoading: Boolean = true,
        onError: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit
    ): Job {
        return viewModelScope.launch {
            try {
                if (showLoading) {
                    LoadingManager.withLoading {
                        block()
                    }
                } else {
                    block()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                onError?.invoke(t) ?: sendEvent(UiEvent.ShowToast(t.localizedMessage ?: "Có lỗi xảy ra"))
            }
        }
    }
}
