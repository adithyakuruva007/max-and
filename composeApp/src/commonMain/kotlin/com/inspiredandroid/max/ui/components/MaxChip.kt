package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.handCursor

@Composable
fun MaxChip(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val containerColor = if (selected) MaxColors.Text else MaxColors.Card
    val contentColor = when {
        !enabled -> MaxColors.Muted.copy(alpha = 0.4f)
        selected -> MaxColors.Background
        else -> MaxColors.Text
    }
    val borderColor = when {
        !enabled -> MaxColors.Outline.copy(alpha = 0.4f)
        selected -> MaxColors.Text
        else -> MaxColors.Outline
    }
    val shape = CircleShape
    val border = BorderStroke(1.dp, borderColor)
    val sizeModifier = modifier.height(40.dp)

    val chipContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = sizeModifier.handCursor(),
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            content = chipContent,
        )
    } else {
        Surface(
            modifier = sizeModifier,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            content = chipContent,
        )
    }
}
