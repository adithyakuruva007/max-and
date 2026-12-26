package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.imageResource

/**
 * Displays the original Max logo statically (no spinning animation).
 */
@Composable
fun LogoAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 144.dp,
) {
    val imageBitmap = imageResource(Res.drawable.logo)
    Image(
        bitmap = imageBitmap,
        contentDescription = "Max Logo",
        modifier = modifier.size(size),
        filterQuality = FilterQuality.High,
    )
}
