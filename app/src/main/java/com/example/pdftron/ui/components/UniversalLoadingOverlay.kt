package com.example.pdftron.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Universal Android default spinning progress overlay.
 * Uses standard CircularProgressIndicator with touch blocking and subtle background.
 */
@Composable
fun UniversalLoadingOverlay(
    modifier: Modifier = Modifier,
    isLoading: Boolean
) {
    if (isLoading) {
        Dialog(
            onDismissRequest = { /* Prevent dismiss during active API request */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = modifier
                    .fillMaxSize(),
//                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Color(0xFF007AFF),
                    strokeWidth = 4.dp
                )
            }
        }
    }
}
