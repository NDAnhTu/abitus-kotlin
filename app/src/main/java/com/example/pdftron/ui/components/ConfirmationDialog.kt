package com.example.pdftron.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val DialogBackgroundColor = Color.White
private val DividerColor = Color(0xFFE5E5EA)
private val PrimaryTextColor = Color(0xFF1C1B1F)
private val SecondaryTextColor = Color(0xFF666666)
private val ActionBlue = Color(0xFF007AFF)
private val DestructiveRed = Color(0xFFD32F2F)

/**
 * Reusable Confirmation Dialog matching the clean iOS/Abitus application design.
 *
 * @param modifier Modifier for the dialog content container
 * @param title Optional title displayed at the top of the dialog
 * @param message Main message/prompt displayed in the dialog body
 * @param confirmText Label for the confirmation action button (defaults to "OK")
 * @param dismissText Label for the cancellation action button (defaults to "キャンセル")
 * @param isDestructive Whether the confirm action is destructive (colors text in red)
 * @param onConfirm Callback when user taps confirm button
 * @param onDismiss Callback when user taps dismiss button or outside
 */
@Composable
fun ConfirmationDialog(
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String,
    confirmText: String = "OK",
    dismissText: String = "キャンセル",
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = modifier
                .padding(horizontal = 32.dp)
                .widthIn(min = 280.dp, max = 340.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DialogBackgroundColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header & Content area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, bottom = 20.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTextColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = message,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = if (title.isNullOrBlank()) PrimaryTextColor else SecondaryTextColor,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }

                HorizontalDivider(thickness = 0.8.dp, color = DividerColor)

                // Action Buttons Row (Dismiss / Cancel | Confirm)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel / Dismiss button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dismissText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = ActionBlue,
                            textAlign = TextAlign.Center
                        )
                    }

                    VerticalDivider(thickness = 0.8.dp, color = DividerColor)

                    // Confirm button
                    val confirmColor = if (isDestructive) DestructiveRed else ActionBlue
                    val confirmWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clickable { onConfirm() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            fontSize = 16.sp,
                            fontWeight = confirmWeight,
                            color = confirmColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConfirmationDialogPreview() {
    ConfirmationDialog(
        title = "ログアウト",
        message = "ログアウトしますか？",
        confirmText = "ログアウト",
        dismissText = "キャンセル",
        isDestructive = true,
        onConfirm = {},
        onDismiss = {}
    )
}
