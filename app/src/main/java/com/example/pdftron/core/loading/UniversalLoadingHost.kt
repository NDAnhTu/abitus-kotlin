package com.example.pdftron.core.loading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.pdftron.ui.components.UniversalLoadingOverlay

/**
 * Root Composable wrapper that connects global LoadingManager state to UniversalLoadingOverlay.
 * Wrap any screen or root App content with this host to get universal loading spinner across all API calls.
 */
@Composable
fun UniversalLoadingHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isLoading by LoadingManager.isLoading.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        content()
        UniversalLoadingOverlay(isLoading = isLoading)
    }
}
