package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors

/**
 * Flat solid outline border replacing the legacy animated gradient border
 * to adhere strictly to the no-gradient / no-shadow reference design.
 */
@Composable
fun Modifier.animatedGradientBorder(
    cornerRadius: Dp,
    borderWidth: Dp = 1.dp,
    backgroundColor: Color? = null,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val base = this.clip(shape)
    val withBg = if (backgroundColor != null) base.background(backgroundColor, shape) else base
    return withBg.border(borderWidth, MaxColors.Outline, shape)
}
