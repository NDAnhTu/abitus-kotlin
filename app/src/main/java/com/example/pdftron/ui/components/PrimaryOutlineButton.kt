package com.example.pdftron.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BorderColor = Color(0xFFC7C7CC)
private val BlueTextColor = Color(0xFF007AFF)

/**
 * Outline button matching the "ログイン" button in the design.
 */
@Composable
fun PrimaryOutlineButton(
    modifier: Modifier = Modifier,
    text: String = "ログイン",
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val buttonShape = RoundedCornerShape(8.dp)

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = buttonShape,
        border = BorderStroke(width = 1.dp, color = BorderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = BlueTextColor,
            disabledContainerColor = Color.White.copy(alpha = 0.6f),
            disabledContentColor = BlueTextColor.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = BlueTextColor
            )
        )
    }
}
