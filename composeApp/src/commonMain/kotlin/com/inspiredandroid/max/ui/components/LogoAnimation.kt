package com.inspiredandroid.max.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LogoAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    animate: Boolean = false,
) {
    val rotationModifier = if (animate) {
        val infiniteTransition = rememberInfiniteTransition(label = "logoRotation")
        val rotationAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "rotationAngle",
        )
        Modifier.rotate(rotationAngle)
    } else {
        Modifier
    }

    MaxSunLogo(
        modifier = modifier.then(rotationModifier),
        size = size,
        contentDescription = "Max Logo",
    )
}
