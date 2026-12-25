package com.inspiredandroid.max.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/**
 * Single consistent outline icon set matching `max-ui-reference.html`
 * (24×24 viewport, 1.8 stroke width, round caps and joins, no fill).
 */
object MaxOutlineIcons {
    private const val STROKE = 1.8f

    private fun outlineIcon(
        name: String,
        autoMirror: Boolean = false,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = "MaxOutline.$name",
        defaultWidth = 22.dp,
        defaultHeight = 22.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        addPath(
            pathData = PathBuilder().apply(block).nodes,
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

    // Reference: M4 7h16M4 12h10M4 17h16
    val Menu: ImageVector by lazy {
        outlineIcon("Menu", autoMirror = true) {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(4f, 12f)
            lineTo(14f, 12f)
            moveTo(4f, 17f)
            lineTo(20f, 17f)
        }
    }

    // Reference: M4 4h16v6H4zM4 14h16v6H4z
    val Services: ImageVector by lazy {
        outlineIcon("Services") {
            moveTo(4f, 4f)
            lineTo(20f, 4f)
            lineTo(20f, 10f)
            lineTo(4f, 10f)
            close()
            moveTo(4f, 14f)
            lineTo(20f, 14f)
            lineTo(20f, 20f)
            lineTo(4f, 20f)
            close()
        }
    }

    // Reference: M12 5v14M5 12h14
    val Plus: ImageVector by lazy {
        outlineIcon("Plus") {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
    }

    // Reference: M6 9l6 6 6-6
    val ChevronDown: ImageVector by lazy {
        outlineIcon("ChevronDown") {
            moveTo(6f, 9f)
            lineTo(12f, 15f)
            lineTo(18f, 9f)
        }
    }

    // Reference: M15 5l-7 7 7 7
    val ChevronLeft: ImageVector by lazy {
        outlineIcon("ChevronLeft", autoMirror = true) {
            moveTo(15f, 5f)
            lineTo(8f, 12f)
            lineTo(15f, 19f)
        }
    }

    // Reference: M9 6l6 6-6 6
    val ChevronRight: ImageVector by lazy {
        outlineIcon("ChevronRight", autoMirror = true) {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    // Reference: M9 6a3 3 0 016 0v5a3 3 0 01-6 0zM5 11a7 7 0 0014 0M12 18v3
    val Mic: ImageVector by lazy {
        outlineIcon("Mic") {
            moveTo(9f, 6f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15f, 6f)
            lineTo(15f, 11f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9f, 11f)
            close()
            moveTo(5f, 11f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = false, 19f, 11f)
            moveTo(12f, 18f)
            lineTo(12f, 21f)
        }
    }

    // Upward arrow matching stroke style for Send
    val ArrowUp: ImageVector by lazy {
        outlineIcon("ArrowUp") {
            moveTo(12f, 19f)
            lineTo(12f, 5f)
            moveTo(6f, 11f)
            lineTo(12f, 5f)
            lineTo(18f, 11f)
        }
    }

    // Rounded square outline for Stop
    val Stop: ImageVector by lazy {
        outlineIcon("Stop") {
            moveTo(7.5f, 7.5f)
            lineTo(16.5f, 7.5f)
            lineTo(16.5f, 16.5f)
            lineTo(7.5f, 16.5f)
            close()
        }
    }

    // Reference: M4 7h16M4 17h16M9 4v6M15 14v6
    val Context: ImageVector by lazy {
        outlineIcon("Context") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(4f, 17f)
            lineTo(20f, 17f)
            moveTo(9f, 4f)
            lineTo(9f, 10f)
            moveTo(15f, 14f)
            lineTo(15f, 20f)
        }
    }

    // Reference: M6 16V10a6 6 0 0112 0v6l2 2H4zM10 21h4
    val Bell: ImageVector by lazy {
        outlineIcon("Bell") {
            moveTo(6f, 16f)
            lineTo(6f, 10f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, 18f, 10f)
            lineTo(18f, 16f)
            lineTo(20f, 18f)
            lineTo(4f, 18f)
            close()
            moveTo(10f, 21f)
            lineTo(14f, 21f)
        }
    }

    // Reference: M12 9a3 3 0 100 6 3 3 0 000-6M12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M5 19l2-2M17 7l2-2
    val Settings: ImageVector by lazy {
        outlineIcon("Settings") {
            moveTo(12f, 9f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 15f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = false, 12f, 9f)
            moveTo(12f, 2f)
            lineTo(12f, 5f)
            moveTo(12f, 19f)
            lineTo(12f, 22f)
            moveTo(2f, 12f)
            lineTo(5f, 12f)
            moveTo(19f, 12f)
            lineTo(22f, 12f)
            moveTo(5f, 5f)
            lineTo(7f, 7f)
            moveTo(17f, 17f)
            lineTo(19f, 19f)
            moveTo(5f, 19f)
            lineTo(7f, 17f)
            moveTo(17f, 7f)
            lineTo(19f, 5f)
        }
    }

    // Reference: M4 5h16v11H9l-5 4z
    val Agent: ImageVector by lazy {
        outlineIcon("Agent") {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 16f)
            lineTo(9f, 16f)
            lineTo(4f, 20f)
            close()
        }
    }

    // Reference: M14 6a4 4 0 005 5l-9 9-4-4 9-9
    val Tools: ImageVector by lazy {
        outlineIcon("Tools") {
            moveTo(14f, 6f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, 19f, 11f)
            lineTo(10f, 20f)
            lineTo(6f, 16f)
            lineTo(15f, 7f)
        }
    }

    // Terminal box outline for Sandbox
    val Sandbox: ImageVector by lazy {
        outlineIcon("Sandbox") {
            moveTo(4f, 6f)
            lineTo(20f, 6f)
            lineTo(20f, 18f)
            lineTo(4f, 18f)
            close()
            moveTo(8f, 10f)
            lineTo(11f, 12f)
            lineTo(8f, 14f)
            moveTo(13f, 14f)
            lineTo(16f, 14f)
        }
    }

    // Link / Integration outline
    val Integrations: ImageVector by lazy {
        outlineIcon("Integrations") {
            moveTo(10f, 14f)
            lineTo(14f, 10f)
            moveTo(8.5f, 10.5f)
            lineTo(6.5f, 12.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 11.5f, 17.5f)
            lineTo(13.5f, 15.5f)
            moveTo(15.5f, 13.5f)
            lineTo(17.5f, 11.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 12.5f, 6.5f)
            lineTo(10.5f, 8.5f)
        }
    }

    // Reference: 6 grip dots (x = 9, 15; y = 6, 12, 18)
    val DragHandle: ImageVector by lazy {
        outlineIcon("DragHandle") {
            moveTo(9f, 6f)
            lineTo(9.01f, 6f)
            moveTo(15f, 6f)
            lineTo(15.01f, 6f)
            moveTo(9f, 12f)
            lineTo(9.01f, 12f)
            moveTo(15f, 12f)
            lineTo(15.01f, 12f)
            moveTo(9f, 18f)
            lineTo(9.01f, 18f)
            moveTo(15f, 18f)
            lineTo(15.01f, 18f)
        }
    }

    val MoreVertical: ImageVector by lazy {
        outlineIcon("MoreVertical") {
            moveTo(12f, 6f)
            lineTo(12.01f, 6f)
            moveTo(12f, 12f)
            lineTo(12.01f, 12f)
            moveTo(12f, 18f)
            lineTo(12.01f, 18f)
        }
    }

    val Edit: ImageVector by lazy {
        outlineIcon("Edit") {
            moveTo(4f, 20f)
            lineTo(8f, 19f)
            lineTo(19f, 8f)
            lineTo(16f, 5f)
            lineTo(5f, 16f)
            close()
        }
    }

    val Trash: ImageVector by lazy {
        outlineIcon("Trash") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(9f, 7f)
            lineTo(9f, 4f)
            lineTo(15f, 4f)
            lineTo(15f, 7f)
            moveTo(6f, 7f)
            lineTo(7f, 20f)
            lineTo(17f, 20f)
            lineTo(18f, 7f)
        }
    }

    val Star: ImageVector by lazy {
        outlineIcon("Star") {
            moveTo(12f, 4f)
            lineTo(14.5f, 9f)
            lineTo(20f, 9.8f)
            lineTo(16f, 13.7f)
            lineTo(17f, 19.2f)
            lineTo(12f, 16.5f)
            lineTo(7f, 19.2f)
            lineTo(8f, 13.7f)
            lineTo(4f, 9.8f)
            lineTo(9.5f, 9f)
            close()
        }
    }

    val File: ImageVector by lazy {
        outlineIcon("File") {
            moveTo(6f, 3f)
            lineTo(14f, 3f)
            lineTo(18f, 7f)
            lineTo(18f, 21f)
            lineTo(6f, 21f)
            close()
            moveTo(14f, 3f)
            lineTo(14f, 7f)
            lineTo(18f, 7f)
        }
    }

    val Image: ImageVector by lazy {
        outlineIcon("Image") {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
            moveTo(4f, 15f)
            lineTo(9f, 11f)
            lineTo(14f, 15f)
            lineTo(17f, 13f)
            lineTo(20f, 16f)
            moveTo(9f, 9f)
            lineTo(9.01f, 9f)
        }
    }

    val Camera: ImageVector by lazy {
        outlineIcon("Camera") {
            moveTo(4f, 7f)
            lineTo(8f, 7f)
            lineTo(10f, 5f)
            lineTo(14f, 5f)
            lineTo(16f, 7f)
            lineTo(20f, 7f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
            moveTo(12f, 9.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 16.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 12f, 9.5f)
        }
    }

    val Close: ImageVector by lazy {
        outlineIcon("Close") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Info: ImageVector by lazy {
        outlineIcon("Info") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 21f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = false, 12f, 3f)
            moveTo(12f, 11f)
            lineTo(12f, 16f)
            moveTo(12f, 8f)
            lineTo(12.01f, 8f)
        }
    }

    val Check: ImageVector by lazy {
        outlineIcon("Check") {
            moveTo(5f, 12f)
            lineTo(10f, 17f)
            lineTo(19f, 7f)
        }
    }

    val Search: ImageVector by lazy {
        outlineIcon("Search") {
            moveTo(11f, 4f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11f, 18f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = false, 11f, 4f)
            moveTo(16.5f, 16.5f)
            lineTo(20f, 20f)
        }
    }
}
