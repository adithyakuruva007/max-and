package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Exact 10-ray sunburst brand mark from `max-ui-reference.html`
 * (`viewBox="0 0 100 100"`, center circle r=21, 10 rays at 36° steps, #F7C65C).
 */
@Composable
fun MaxSunLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    color: Color = MaxColors.Accent,
    contentDescription: String? = "Max Logo",
) {
    val semanticsModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticsModifier.size(size)) {
        val scale = this.size.minDimension / 100f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val strokeWidth = 3f * scale

        val rayPath = Path().apply {
            moveTo(43f * scale, 4f * scale)
            lineTo(57f * scale, 4f * scale)
            lineTo(55f * scale, 21f * scale)
            lineTo(45f * scale, 21f * scale)
            close()
        }

        // Translate so (50, 50) in the 100x100 viewport sits at canvas center.
        val originOffset = Offset(center.x - 50f * scale, center.y - 50f * scale)

        drawCircle(
            color = color,
            radius = 21f * scale,
            center = center,
            style = Fill,
        )
        drawCircle(
            color = color,
            radius = 21f * scale,
            center = center,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
        )

        for (step in 0 until 10) {
            val angle = step * 36f
            rotate(degrees = angle, pivot = center) {
                drawContext.transform.translate(originOffset.x, originOffset.y)
                drawPath(path = rayPath, color = color, style = Fill)
                drawPath(
                    path = rayPath,
                    color = color,
                    style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
                )
                drawContext.transform.translate(-originOffset.x, -originOffset.y)
            }
        }
    }
}

@Preview
@Composable
private fun MaxSunLogoPreview() {
    MaxSunLogo(size = 72.dp)
}
