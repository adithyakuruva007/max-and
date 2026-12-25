package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inspiredandroid.max.Platform
import com.inspiredandroid.max.currentPlatform
import com.inspiredandroid.max.data.ServiceEntry
import com.inspiredandroid.max.data.imageExtensions
import com.inspiredandroid.max.rememberPlatformCameraLauncher
import com.inspiredandroid.max.rememberPlatformSpeechRecognizer
import com.inspiredandroid.max.skills.SkillManifest
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.components.MaxComposerCard
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.name
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.ic_up
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionInput(
    files: ImmutableList<PlatformFile>,
    addFile: (PlatformFile) -> Unit,
    removeFile: (PlatformFile) -> Unit,
    ask: (String) -> Unit,
    supportedFileExtensions: ImmutableList<String>,
    textState: TextFieldValue,
    onTextStateChange: (TextFieldValue) -> Unit,
    isLoading: Boolean = false,
    cancel: () -> Unit = {},
    availableServices: ImmutableList<ServiceEntry> = persistentListOf(),
    onSelectService: (String) -> Unit = {},
    installedSkills: ImmutableList<SkillManifest> = persistentListOf(),
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (installedSkills.isNotEmpty()) {
            val slashQuery = remember(textState.text, textState.selection) {
                detectSlashQuery(textState.text, textState.selection.start)
            }
            if (slashQuery != null) {
                SkillAutocomplete(
                    skills = installedSkills,
                    query = slashQuery,
                    onSelect = { skill ->
                        val text = textState.text
                        val firstSpace = text.indexOfFirst { it.isWhitespace() }
                        val rest = if (firstSpace < 0) "" else text.substring(firstSpace)
                        val newText = "/${skill.id}$rest"
                        val cursor = ("/" + skill.id + " ").length
                        onTextStateChange(
                            TextFieldValue(
                                text = if (rest.isEmpty()) "/${skill.id} " else newText,
                                selection = TextRange(cursor.coerceAtMost(if (rest.isEmpty()) cursor else newText.length)),
                            ),
                        )
                    },
                )
                Spacer(Modifier.height(4.dp))
            }
        }

        fun submitQuestion() {
            val text = textState.text
            if (text.isNotBlank()) {
                ask(text.trim())
                onTextStateChange(TextFieldValue(""))
            }
        }

        val allowFileAttachment = supportedFileExtensions.isNotEmpty()
        val filePickerLauncher = if (allowFileAttachment) {
            rememberFilePickerLauncher(
                type = FileKitType.File(extensions = supportedFileExtensions),
            ) { file ->
                if (file != null) addFile(file)
            }
        } else {
            null
        }

        val photoPickerLauncher = rememberFilePickerLauncher(
            type = FileKitType.Image,
        ) { file ->
            if (file != null) addFile(file)
        }

        val cameraPickerLauncher = rememberPlatformCameraLauncher { file ->
            if (file != null) addFile(file)
        }

        var isListening by remember { mutableStateOf(false) }
        val speechRecognizer = rememberPlatformSpeechRecognizer(
            onResult = { result ->
                val currentText = textState.text
                val space = if (currentText.isEmpty() || currentText.endsWith(" ")) "" else " "
                onTextStateChange(TextFieldValue(currentText + space + result))
            },
            onListeningChange = { isListening = it },
        )

        val focusRequester = remember { FocusRequester() }
        var isFocused by remember { mutableStateOf(false) }
        val hasText = textState.text.isNotBlank()

        MaxComposerCard(
            isFocused = isFocused,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        ) {
            TextField(
                value = textState,
                onValueChange = onTextStateChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    color = MaxColors.Text,
                ),
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .heightIn(min = 48.dp, max = 140.dp)
                    .onPreviewKeyEvent { event ->
                        if (currentPlatform !is Platform.Mobile && event.key.keyCode == Key.Enter.keyCode && event.type == KeyEventType.KeyDown) {
                            if (event.isShiftPressed) {
                                val currentText = textState.text
                                val selection = textState.selection
                                val start = minOf(selection.start, selection.end).coerceIn(0, currentText.length)
                                val end = maxOf(selection.start, selection.end).coerceIn(0, currentText.length)

                                val newText = currentText.replaceRange(start, end, "\n")
                                onTextStateChange(
                                    TextFieldValue(
                                        text = newText,
                                        selection = TextRange(start + 1),
                                    ),
                                )
                                return@onPreviewKeyEvent true
                            } else {
                                submitQuestion()
                                return@onPreviewKeyEvent true
                            }
                        }
                        return@onPreviewKeyEvent false
                    },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = MaxColors.Text,
                    unfocusedTextColor = MaxColors.Text,
                    cursorColor = MaxColors.Accent,
                ),
                placeholder = {
                    Text(
                        text = "Ask Max anything",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = MaxColors.Muted,
                    )
                },
                keyboardActions = if (currentPlatform !is Platform.Mobile) {
                    KeyboardActions(onSend = { submitQuestion() })
                } else {
                    KeyboardActions()
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = if (currentPlatform is Platform.Mobile) ImeAction.Default else ImeAction.Send,
                ),
            )

            if (files.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (file in files) {
                        val icon = if (file.extension.lowercase() in imageExtensions) {
                            MaxOutlineIcons.Image
                        } else {
                            MaxOutlineIcons.File
                        }
                        SuggestionChip(
                            modifier = Modifier.handCursor(),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaxColors.Outline),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaxColors.Background,
                                labelColor = MaxColors.Text,
                                iconContentColor = MaxColors.Text,
                            ),
                            onClick = { removeFile(file) },
                            icon = {
                                Icon(
                                    modifier = Modifier.size(16.dp),
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaxColors.Text,
                                )
                            },
                            label = {
                                DisableSelection {
                                    Text(
                                        modifier = Modifier.handCursor(),
                                        text = truncateFileName(file.name),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Bare '+' attach button (40dp, no circle border)
                var menuExpanded by remember { mutableStateOf(false) }
                Box {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { menuExpanded = true }
                            .handCursor(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MaxOutlineIcons.Plus,
                            contentDescription = "Attach",
                            tint = MaxColors.Text,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        shape = RoundedCornerShape(MaxRadii.Card),
                        containerColor = MaxColors.Card,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                    ) {
                        if (allowFileAttachment) {
                            DropdownMenuItem(
                                text = { Text("Add files", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text) },
                                leadingIcon = { Icon(MaxOutlineIcons.File, null, modifier = Modifier.size(18.dp), tint = MaxColors.Text) },
                                onClick = {
                                    menuExpanded = false
                                    filePickerLauncher?.launch()
                                },
                                modifier = Modifier.handCursor(),
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Add photos", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text) },
                            leadingIcon = { Icon(MaxOutlineIcons.Image, null, modifier = Modifier.size(18.dp), tint = MaxColors.Text) },
                            onClick = {
                                menuExpanded = false
                                photoPickerLauncher.launch()
                            },
                            modifier = Modifier.handCursor(),
                        )
                        DropdownMenuItem(
                            text = { Text("Click a picture", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text) },
                            leadingIcon = { Icon(MaxOutlineIcons.Camera, null, modifier = Modifier.size(18.dp), tint = MaxColors.Text) },
                            onClick = {
                                menuExpanded = false
                                cameraPickerLauncher.launch()
                            },
                            modifier = Modifier.handCursor(),
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // Model / service chip
                if (availableServices.isNotEmpty()) {
                    ServiceSelector(
                        services = availableServices,
                        onSelectService = onSelectService,
                    )
                }

                // 48dp round primary action button:
                // - Stop while loading
                // - Send when there is text
                // - Mic when field is empty
                val actionBg = when {
                    isListening && !isLoading && !hasText -> MaxColors.Error
                    else -> MaxColors.Text
                }
                val actionIcon = when {
                    isLoading -> MaxOutlineIcons.Stop
                    hasText -> MaxOutlineIcons.ArrowUp
                    else -> MaxOutlineIcons.Mic
                }
                val actionContentDescription = when {
                    isLoading -> "Stop"
                    hasText -> "Send"
                    isListening -> "Stop voice input"
                    else -> "Voice input"
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(actionBg, CircleShape)
                        .handCursor()
                        .clickable {
                            when {
                                isLoading -> cancel()
                                hasText -> submitQuestion()
                                isListening -> speechRecognizer.stopListening()
                                else -> speechRecognizer.startListening()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionContentDescription,
                        modifier = Modifier.size(22.dp),
                        tint = MaxColors.Background,
                    )
                }
            }
        }

        val inInspection = LocalInspectionMode.current
        LaunchedEffect(Unit) {
            if (!inInspection && currentPlatform !is Platform.Mobile) {
                focusRequester.requestFocus()
            }
        }
    }
}

/**
 * Returns the slash-command query string the user is currently typing, or null if
 * the cursor isn't inside a leading `/<token>`.
 */
internal fun detectSlashQuery(text: String, cursor: Int): String? {
    if (!text.startsWith('/')) return null
    val firstSpace = text.indexOfFirst { it.isWhitespace() }
    val tokenEnd = if (firstSpace < 0) text.length else firstSpace
    if (cursor > tokenEnd) return null
    return text.substring(1, tokenEnd).lowercase()
}

/**
 * Shortens a filename that is too long to display in a chip.
 */
internal fun truncateFileName(name: String, maxChars: Int = 16): String {
    if (name.length <= maxChars) return name
    val dotIndex = name.lastIndexOf('.')
    return if (dotIndex > 0 && dotIndex < name.length - 1) {
        val base = name.substring(0, dotIndex)
        val ext = name.substring(dotIndex)
        val keep = (maxChars - ext.length - 1).coerceAtLeast(1)
        "${base.take(keep)}…$ext"
    } else {
        "${name.take(maxChars - 1)}…"
    }
}

@Composable
internal fun TrailingIcon(
    icon: org.jetbrains.compose.resources.DrawableResource = Res.drawable.ic_up,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPulsing: Boolean = false,
) {
    val pulseModifier = if (isPulsing) {
        val infiniteTransition = rememberInfiniteTransition()
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        )
        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        )
        Modifier.graphicsLayer {
            scaleX = pulseScale
            scaleY = pulseScale
            alpha = pulseAlpha
        }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color = MaxColors.Text, shape = CircleShape)
            .handCursor()
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            vectorResource(icon),
            modifier = Modifier.size(22.dp).then(pulseModifier),
            contentDescription = null,
            tint = MaxColors.Background,
        )
    }
}

@Composable
internal fun CircleIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaxColors.Text,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable { onClick() }
            .handCursor(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            modifier = Modifier.size(22.dp),
            contentDescription = null,
            tint = tint,
        )
    }
}
