package com.inspiredandroid.max.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.geist_medium
import max.composeapp.generated.resources.geist_regular
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Exact design tokens from `max-ui-reference.html`.
 * Flat dark surfaces with no shadows, gradients, or blue accents.
 */
object MaxColors {
    val Background = Color(0xFF1A1A1E)
    val Card = Color(0xFF242428)
    val Outline = Color(0xFF35353B)
    val Text = Color(0xFFF4F4F5)
    val Muted = Color(0xFF96969E)
    val Accent = Color(0xFFF7C65C)
    val Ok = Color(0xFF4CC38A)
    val Warning = Color(0xFFF08C3A)
    val Error = Color(0xFFE5534B)
    val Scrim = Color(0xFF0C0C0E)
}

object MaxRadii {
    val Card = 20.dp
    val Composer = 24.dp
    val Field = 16.dp
    val Control = 12.dp
    val Pill = 24.dp
}

val MaxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(MaxRadii.Control),
    medium = RoundedCornerShape(MaxRadii.Card),
    large = RoundedCornerShape(MaxRadii.Composer),
    // Keep extraLarge a normal card radius — CircleShape here causes Material 3
    // ModalBottomSheet (which uses extraLarge.top()) to render as a giant arch clipping content.
    extraLarge = RoundedCornerShape(MaxRadii.Card),
)

val MaxDarkColorScheme: ColorScheme = darkColorScheme(
    primary = MaxColors.Accent,
    onPrimary = MaxColors.Background,
    primaryContainer = MaxColors.Card,
    onPrimaryContainer = MaxColors.Accent,
    secondary = MaxColors.Text,
    onSecondary = MaxColors.Background,
    secondaryContainer = MaxColors.Card,
    onSecondaryContainer = MaxColors.Text,
    tertiary = MaxColors.Accent,
    onTertiary = MaxColors.Background,
    tertiaryContainer = MaxColors.Card,
    onTertiaryContainer = MaxColors.Accent,
    background = MaxColors.Background,
    onBackground = MaxColors.Text,
    surface = MaxColors.Card,
    onSurface = MaxColors.Text,
    surfaceVariant = MaxColors.Card,
    onSurfaceVariant = MaxColors.Muted,
    surfaceContainerLowest = MaxColors.Background,
    surfaceContainerLow = MaxColors.Background,
    surfaceContainer = MaxColors.Card,
    surfaceContainerHigh = MaxColors.Card,
    surfaceContainerHighest = MaxColors.Outline,
    outline = MaxColors.Outline,
    outlineVariant = MaxColors.Outline,
    error = MaxColors.Error,
    onError = MaxColors.Background,
    errorContainer = MaxColors.Error.copy(alpha = 0.16f),
    onErrorContainer = MaxColors.Error,
    scrim = MaxColors.Scrim,
)

// Backwards-compatible aliases pointing to the reference color scheme so
// existing entry points remain source-compatible with zero blue/gradient leaks.
val PixelPlayerDarkColorScheme: ColorScheme = MaxDarkColorScheme
val DarkClaymorphismColorScheme: ColorScheme = MaxDarkColorScheme

@Composable
fun rememberGeistFontFamily(): FontFamily {
    val regular = Font(Res.font.geist_regular, weight = FontWeight.Normal)
    val medium = Font(Res.font.geist_medium, weight = FontWeight.Medium)
    val semiBold = Font(Res.font.geist_medium, weight = FontWeight.SemiBold)
    val bold = Font(Res.font.geist_medium, weight = FontWeight.Bold)
    return remember(regular, medium, semiBold, bold) {
        FontFamily(regular, medium, semiBold, bold)
    }
}

@Composable
fun rememberMaxTypography(): Typography {
    val geist = rememberGeistFontFamily()
    return remember(geist) {
        Typography(
            displayLarge = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp),
            displayMedium = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 34.sp),
            displaySmall = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 32.sp),
            headlineLarge = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 32.sp),
            headlineMedium = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
            headlineSmall = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
            titleLarge = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
            titleMedium = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
            titleSmall = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontFamily = geist, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 21.6.sp),
            bodyMedium = TextStyle(fontFamily = geist, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontFamily = geist, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
            labelLarge = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontFamily = geist, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp),
            labelSmall = TextStyle(fontFamily = geist, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 17.sp),
        )
    }
}

val SansSerifFontFamily: FontFamily = FontFamily.SansSerif

val AppTypography: Typography = Typography(
    displayLarge = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp),
    displayMedium = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 34.sp),
    displaySmall = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 21.6.sp),
    bodyMedium = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = SansSerifFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 17.sp),
)

fun Modifier.handCursor() = pointerHoverIcon(PointerIcon.Hand, overrideDescendants = true)

fun ColorScheme.withBlackBackground(): ColorScheme = copy(
    background = MaxColors.Background,
    surface = MaxColors.Card,
    surfaceContainerLowest = MaxColors.Background,
)

@Composable
fun maxAdaptiveCardColors(): CardColors = CardDefaults.cardColors(
    containerColor = MaxColors.Card,
    contentColor = MaxColors.Text,
)

@Composable
fun maxAdaptiveCardBorder(): BorderStroke? = null

@Composable
fun Modifier.maxAdaptiveCardSurface(
    shape: Shape = RoundedCornerShape(MaxRadii.Card),
): Modifier = this
    .clip(shape)
    .background(MaxColors.Card, shape)

@Composable
fun Modifier.maxInputSurface(
    isFocused: Boolean,
    shape: Shape = RoundedCornerShape(MaxRadii.Composer),
): Modifier = this
    .clip(shape)
    .background(MaxColors.Card, shape)
    .border(
        width = 1.dp,
        color = if (isFocused) MaxColors.Accent else MaxColors.Outline,
        shape = shape,
    )

@Composable
fun Modifier.maxIconButtonSurface(
    shape: Shape = CircleShape,
): Modifier = this
    .clip(shape)
    .border(BorderStroke(1.dp, MaxColors.Outline), shape)

@Composable
fun outlineTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaxColors.Accent,
    unfocusedBorderColor = MaxColors.Outline,
    disabledBorderColor = MaxColors.Outline.copy(alpha = 0.5f),
    focusedTextColor = MaxColors.Text,
    unfocusedTextColor = MaxColors.Text,
    focusedLabelColor = MaxColors.Accent,
    unfocusedLabelColor = MaxColors.Muted,
    focusedPlaceholderColor = MaxColors.Muted,
    unfocusedPlaceholderColor = MaxColors.Muted,
    cursorColor = MaxColors.Accent,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
)

@Composable
fun MaxOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        label = label,
        placeholder = placeholder,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(MaxRadii.Field),
        colors = outlineTextFieldColors(),
    )
}

@Composable
fun MaxClearableTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    MaxOutlinedTextField(
        modifier = modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        value = value,
        onValueChange = onValueChange,
        label = label,
        singleLine = singleLine,
        trailingIcon = {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.handCursor()
                    .alpha(if (focused && value.isNotEmpty()) 1f else 0f),
                enabled = value.isNotEmpty(),
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = null,
                    tint = MaxColors.Muted,
                )
            }
        },
    )
}

/**
 * Returns a flat solid brush matching the reference spec (no gradients).
 */
@Composable
fun rememberGradientBrush(): Brush = remember { SolidColor(MaxColors.Text) }

@Composable
@Preview
fun Theme(
    colorScheme: ColorScheme = MaxDarkColorScheme,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = rememberMaxTypography(),
        shapes = MaxShapes,
    ) {
        content()
    }
}
