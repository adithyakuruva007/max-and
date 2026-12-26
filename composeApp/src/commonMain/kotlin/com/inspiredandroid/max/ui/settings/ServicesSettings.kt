@file:OptIn(ExperimentalMaterial3Api::class)

package com.inspiredandroid.max.ui.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inspiredandroid.max.data.Service
import com.inspiredandroid.max.formatFileSize
import com.inspiredandroid.max.inference.DevicePerformance
import com.inspiredandroid.max.inference.DownloadError
import com.inspiredandroid.max.inference.LocalModel
import com.inspiredandroid.max.inference.calculateDevicePerformance
import com.inspiredandroid.max.inference.estimateGpuMemoryMb
import com.inspiredandroid.max.ui.MaxClearableTextField
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.components.MaxGroupedCard
import com.inspiredandroid.max.ui.components.MaxPillButton
import com.inspiredandroid.max.ui.components.MaxSlider
import com.inspiredandroid.max.ui.components.MaxStatusDot
import com.inspiredandroid.max.ui.components.VerticalScrollbarForScroll
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.litert_cancel
import max.composeapp.generated.resources.litert_context_size
import max.composeapp.generated.resources.litert_download
import max.composeapp.generated.resources.litert_error_download_incomplete
import max.composeapp.generated.resources.litert_error_network
import max.composeapp.generated.resources.litert_error_not_enough_disk_space
import max.composeapp.generated.resources.litert_free_space
import max.composeapp.generated.resources.litert_on_device_description
import max.composeapp.generated.resources.litert_performance_good
import max.composeapp.generated.resources.litert_performance_ok
import max.composeapp.generated.resources.litert_performance_poor
import max.composeapp.generated.resources.litert_recommended
import max.composeapp.generated.resources.litert_tool_support
import max.composeapp.generated.resources.settings_add_service
import max.composeapp.generated.resources.settings_api_key_label
import max.composeapp.generated.resources.settings_api_key_optional_label
import max.composeapp.generated.resources.settings_base_url_label
import max.composeapp.generated.resources.settings_openai_compatible_or_other_service
import max.composeapp.generated.resources.settings_openai_compatible_providers
import max.composeapp.generated.resources.settings_openai_compatible_setup_ollama
import max.composeapp.generated.resources.settings_remove_service
import max.composeapp.generated.resources.settings_reorder_content_description
import max.composeapp.generated.resources.settings_sign_in_copy_api_key_from
import max.composeapp.generated.resources.settings_status_checking
import max.composeapp.generated.resources.settings_status_connected
import max.composeapp.generated.resources.settings_status_error
import max.composeapp.generated.resources.settings_status_error_connection_failed
import max.composeapp.generated.resources.settings_status_error_invalid_key
import max.composeapp.generated.resources.settings_status_error_quota_exhausted
import max.composeapp.generated.resources.settings_status_error_rate_limited
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableColumn
import kotlin.math.roundToInt

@Composable
internal fun ServicesContent(uiState: SettingsUiState, actions: SettingsActions) {
    var showAddServiceSheet by remember { mutableStateOf(false) }

    val entries = uiState.configuredServices
    if (entries.isNotEmpty()) {
        // Reference: all configured services inside ONE grouped card.
        MaxGroupedCard {
            ReorderableColumn(
                list = entries,
                onSettle = { fromIndex, toIndex ->
                    val ids = entries.map { it.instanceId }.toMutableList()
                    ids.add(toIndex, ids.removeAt(fromIndex))
                    actions.onReorderServices(ids)
                },
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) { _, entry, isDragging ->
                key(entry.instanceId) {
                    ReorderableItem {
                        ConfiguredServiceRow(
                            entry = entry,
                            isExpanded = uiState.expandedServiceId == entry.instanceId,
                            onExpand = {
                                actions.onExpandService(
                                    if (uiState.expandedServiceId == entry.instanceId) null else entry.instanceId,
                                )
                            },
                            onChangeApiKey = { apiKey -> actions.onChangeApiKey(entry.instanceId, apiKey) },
                            onChangeBaseUrl = { baseUrl -> actions.onChangeBaseUrl(entry.instanceId, baseUrl) },
                            onSelectModel = { modelId -> actions.onSelectModel(entry.instanceId, modelId) },
                            onRemove = { actions.onRemoveService(entry.instanceId) },
                            isDragging = isDragging,
                            dragHandleModifier = if (entries.size >= 2) Modifier.draggableHandle() else null,
                            localAvailableModels = uiState.localAvailableModels,
                            totalDeviceMemoryBytes = uiState.totalDeviceMemoryBytes,
                            localFreeSpaceBytes = uiState.localFreeSpaceBytes,
                            localDownloadingModelId = uiState.localDownloadingModelId,
                            localDownloadProgress = uiState.localDownloadProgress,
                            localDownloadError = uiState.localDownloadError,
                            onDownloadLocalModel = actions.onDownloadLocalModel,
                            onCancelLocalModelDownload = actions.onCancelLocalModelDownload,
                            onDeleteLocalModel = actions.onDeleteLocalModel,
                            onChangeModelContextTokens = actions.onChangeModelContextTokens,
                            modelContextTokens = uiState.modelContextTokens,
                        )
                    }
                }
            }
        }
    }

    if (uiState.availableServicesToAdd.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        MaxPillButton(
            text = stringResource(Res.string.settings_add_service),
            icon = MaxOutlineIcons.Plus,
            onClick = { showAddServiceSheet = true },
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (showAddServiceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddServiceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            containerColor = MaxColors.Card,
            contentColor = MaxColors.Text,
            tonalElevation = 0.dp,
        ) {
            val addServiceScrollState = rememberScrollState()
            Box(modifier = Modifier.navigationBarsPadding()) {
                Column(
                    modifier = Modifier
                        .verticalScroll(addServiceScrollState)
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                ) {
                    val services = uiState.availableServicesToAdd
                    services.forEach { service ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    actions.onAddService(service)
                                    showAddServiceSheet = false
                                }
                                .handCursor()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(
                                imageVector = vectorResource(service.icon),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = MaxColors.Text,
                            )
                            Text(
                                text = service.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaxColors.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                VerticalScrollbarForScroll(
                    scrollState = addServiceScrollState,
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun ConfiguredServiceRow(
    entry: ConfiguredServiceEntry,
    isExpanded: Boolean,
    onExpand: () -> Unit,
    onChangeApiKey: (String) -> Unit,
    onChangeBaseUrl: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onRemove: () -> Unit,
    isDragging: Boolean = false,
    dragHandleModifier: Modifier? = null,
    localAvailableModels: ImmutableList<LocalModel> = persistentListOf(),
    totalDeviceMemoryBytes: Long = Long.MAX_VALUE,
    localFreeSpaceBytes: Long = 0L,
    localDownloadingModelId: String? = null,
    localDownloadProgress: Float? = null,
    localDownloadError: DownloadError? = null,
    onDownloadLocalModel: (LocalModel) -> Unit = {},
    onCancelLocalModelDownload: () -> Unit = {},
    onDeleteLocalModel: (String) -> Unit = {},
    onChangeModelContextTokens: (String, Int) -> Unit = { _, _ -> },
    modelContextTokens: ImmutableMap<String, Int> = persistentMapOf(),
) {
    val dragHighlight = if (isDragging) {
        Modifier
            .background(MaxColors.Background.copy(alpha = 0.35f), RoundedCornerShape(MaxRadii.Card))
            .border(BorderStroke(1.dp, MaxColors.Outline), RoundedCornerShape(MaxRadii.Card))
    } else {
        Modifier
    }

    val dotColor = when (entry.connectionStatus) {
        ConnectionStatus.Connected -> MaxColors.Ok
        ConnectionStatus.Checking,
        ConnectionStatus.Unknown,
        ConnectionStatus.ErrorQuotaExhausted,
        -> MaxColors.Warning
        ConnectionStatus.ErrorInvalidKey,
        ConnectionStatus.ErrorRateLimited,
        ConnectionStatus.ErrorConnectionFailed,
        ConnectionStatus.Error,
        -> MaxColors.Error
    }

    val statusDescription = when (entry.connectionStatus) {
        ConnectionStatus.Connected -> stringResource(Res.string.settings_status_connected)
        ConnectionStatus.Checking -> stringResource(Res.string.settings_status_checking)
        ConnectionStatus.Unknown -> "Status unknown"
        ConnectionStatus.ErrorQuotaExhausted -> stringResource(Res.string.settings_status_error_quota_exhausted)
        ConnectionStatus.ErrorInvalidKey -> stringResource(Res.string.settings_status_error_invalid_key)
        ConnectionStatus.ErrorRateLimited -> stringResource(Res.string.settings_status_error_rate_limited)
        ConnectionStatus.ErrorConnectionFailed -> stringResource(Res.string.settings_status_error_connection_failed)
        ConnectionStatus.Error -> stringResource(Res.string.settings_status_error)
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "serviceChevronRotation",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(dragHighlight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .clickable { onExpand() }
                .handCursor()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Drag handle (reference 6-dot outline icon)
            val handleBaseModifier = if (dragHandleModifier != null) {
                dragHandleModifier.handCursor()
            } else {
                Modifier
            }
            val reorderLabel = stringResource(Res.string.settings_reorder_content_description)
            Icon(
                imageVector = MaxOutlineIcons.DragHandle,
                contentDescription = "$reorderLabel ${entry.service.displayName}",
                modifier = handleBaseModifier.size(22.dp),
                tint = if (dragHandleModifier != null) MaxColors.Text else MaxColors.Muted.copy(alpha = 0.5f),
            )

            // Service name and model id
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.service.displayName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = MaxColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.selectedModel != null && entry.selectedModel.id.isNotBlank()) {
                    Text(
                        text = entry.selectedModel.id,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaxColors.Muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Status dot (with required contentDescription)
            MaxStatusDot(
                color = dotColor,
                contentDescription = "${entry.service.displayName}: $statusDescription",
            )

            // Expand/collapse chevron
            Icon(
                imageVector = MaxOutlineIcons.ChevronDown,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaxColors.Text,
                modifier = Modifier.size(22.dp).rotate(chevronRotation),
            )
        }

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            ) {
                if (entry.service.isOnDevice) {
                    LiteRTSettings(
                        selectedModel = entry.selectedModel,
                        downloadedModels = entry.models,
                        availableModels = localAvailableModels,
                        totalDeviceMemoryBytes = totalDeviceMemoryBytes,
                        freeSpaceBytes = localFreeSpaceBytes,
                        downloadingModelId = localDownloadingModelId,
                        downloadProgress = localDownloadProgress,
                        downloadError = localDownloadError,
                        onSelectModel = onSelectModel,
                        onDownloadModel = onDownloadLocalModel,
                        onCancelDownload = onCancelLocalModelDownload,
                        onDeleteModel = onDeleteLocalModel,
                        onChangeModelContextTokens = onChangeModelContextTokens,
                        modelContextTokens = modelContextTokens,
                    )
                } else if (entry.service is Service.OpenAICompatible || entry.service is Service.OllamaLocal) {
                    OpenAICompatibleSettings(
                        service = entry.service,
                        baseUrl = entry.baseUrl,
                        onChangeBaseUrl = onChangeBaseUrl,
                        apiKey = entry.apiKey,
                        onChangeApiKey = onChangeApiKey,
                        selectedModel = entry.selectedModel,
                        models = entry.models,
                        onSelectModel = onSelectModel,
                        connectionStatus = entry.connectionStatus,
                    )
                } else {
                    ServiceSettings(
                        apiKey = entry.apiKey,
                        onChangeApiKey = onChangeApiKey,
                        apiKeyUrl = entry.service.apiKeyUrl ?: "",
                        apiKeyUrlDisplay = entry.service.apiKeyUrlDisplay ?: "",
                        selectedModel = entry.selectedModel,
                        models = entry.models,
                        onSelectModel = onSelectModel,
                        connectionStatus = entry.connectionStatus,
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        shape = CircleShape,
                        onClick = onRemove,
                        modifier = Modifier.handCursor(),
                    ) {
                        Text(
                            text = stringResource(Res.string.settings_remove_service),
                            color = MaxColors.Error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceSettings(
    apiKey: String,
    onChangeApiKey: (String) -> Unit,
    apiKeyUrl: String,
    apiKeyUrlDisplay: String,
    selectedModel: SettingsModel?,
    models: ImmutableList<SettingsModel>,
    onSelectModel: (String) -> Unit,
    connectionStatus: ConnectionStatus,
    testTag: String? = null,
) {
    ApiKeyField(
        apiKey = apiKey,
        onChangeApiKey = onChangeApiKey,
        labelText = stringResource(Res.string.settings_api_key_label),
        testTag = testTag,
    )

    Spacer(Modifier.height(8.dp))

    ConnectionStatusIndicator(connectionStatus)

    Spacer(Modifier.height(8.dp))

    val linkColor = MaxColors.Accent
    val copyApiKeyPromptString = stringResource(Res.string.settings_sign_in_copy_api_key_from)
    val annotatedString = remember(apiKeyUrl, apiKeyUrlDisplay, linkColor) {
        buildAnnotatedString {
            append(copyApiKeyPromptString)
            append(" ")
            withLink(LinkAnnotation.Url(url = apiKeyUrl)) {
                withStyle(style = SpanStyle(color = linkColor)) {
                    append(apiKeyUrlDisplay)
                }
            }
        }
    }
    Text(
        annotatedString,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaxColors.Muted,
    )

    Spacer(Modifier.height(16.dp))

    if (connectionStatus == ConnectionStatus.Connected || models.isNotEmpty()) {
        ModelSelection(selectedModel, models, onSelectModel)
    }
}

@Composable
private fun OpenAICompatibleSettings(
    service: Service,
    baseUrl: String,
    onChangeBaseUrl: (String) -> Unit,
    apiKey: String,
    onChangeApiKey: (String) -> Unit,
    selectedModel: SettingsModel?,
    models: ImmutableList<SettingsModel>,
    onSelectModel: (String) -> Unit,
    connectionStatus: ConnectionStatus,
) {
    MaxClearableTextField(
        value = baseUrl,
        onValueChange = onChangeBaseUrl,
        label = {
            Text(
                stringResource(Res.string.settings_base_url_label),
                color = MaxColors.Muted,
            )
        },
        singleLine = true,
    )
    if (baseUrl.isNotBlank()) {
        Text(
            text = "${baseUrl.trimEnd('/')}${service.chatUrl}",
            style = MaterialTheme.typography.bodySmall,
            color = MaxColors.Muted,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp),
        )
    }

    Spacer(Modifier.height(8.dp))

    ApiKeyField(
        apiKey = apiKey,
        onChangeApiKey = onChangeApiKey,
        labelText = stringResource(Res.string.settings_api_key_optional_label),
        singleLine = true,
    )

    Spacer(Modifier.height(8.dp))

    ConnectionStatusIndicator(connectionStatus)

    Spacer(Modifier.height(8.dp))

    val linkColor = MaxColors.Accent
    val setupOllamaText = stringResource(Res.string.settings_openai_compatible_setup_ollama)
    val orOtherServiceText = stringResource(Res.string.settings_openai_compatible_or_other_service)
    val providersText = stringResource(Res.string.settings_openai_compatible_providers)
    val annotatedString = remember(setupOllamaText, orOtherServiceText, providersText, linkColor) {
        buildAnnotatedString {
            append(setupOllamaText)
            append(" ")
            withLink(LinkAnnotation.Url(url = "https://github.com/ollama/ollama")) {
                withStyle(style = SpanStyle(color = linkColor)) {
                    append("github.com/ollama/ollama")
                }
            }
            append(" ")
            append(orOtherServiceText)
            append(" ")
            withLink(LinkAnnotation.Url(url = "https://docs.litellm.ai/docs/providers")) {
                withStyle(style = SpanStyle(color = linkColor)) {
                    append(providersText)
                }
            }
        }
    }
    Text(
        annotatedString,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaxColors.Muted,
    )

    Spacer(Modifier.height(16.dp))

    if (connectionStatus == ConnectionStatus.Connected) {
        ModelSelection(selectedModel, models, onSelectModel)
    }
}

@Composable
private fun LiteRTSettings(
    selectedModel: SettingsModel?,
    downloadedModels: ImmutableList<SettingsModel>,
    availableModels: ImmutableList<LocalModel>,
    totalDeviceMemoryBytes: Long,
    freeSpaceBytes: Long,
    downloadingModelId: String?,
    downloadProgress: Float?,
    downloadError: DownloadError?,
    onSelectModel: (String) -> Unit,
    onDownloadModel: (LocalModel) -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteModel: (String) -> Unit,
    onChangeModelContextTokens: (String, Int) -> Unit,
    modelContextTokens: ImmutableMap<String, Int>,
) {
    val downloadedIds = remember(downloadedModels) { downloadedModels.map { it.id }.toSet() }

    Text(
        text = stringResource(Res.string.litert_on_device_description),
        style = MaterialTheme.typography.bodyMedium,
        color = MaxColors.Muted,
    )

    Spacer(Modifier.height(4.dp))

    Text(
        text = stringResource(Res.string.litert_tool_support),
        style = MaterialTheme.typography.bodySmall,
        color = MaxColors.Muted,
    )

    Spacer(Modifier.height(12.dp))

    availableModels.forEach { model ->
        val isDownloaded = model.id in downloadedIds
        val isSelected = selectedModel?.id == model.id
        val isDownloading = downloadingModelId == model.id
        val steps = (model.maxContextTokens - model.defaultContextTokens) / 1024
        val storedContextTokens = modelContextTokens[model.id] ?: model.defaultContextTokens
        var contextSliderValue by remember(storedContextTokens) {
            mutableStateOf(((storedContextTokens - model.defaultContextTokens) / 1024).toFloat())
        }
        val contextTokens = model.defaultContextTokens + (contextSliderValue.roundToInt() * 1024)
        val estimatedMemoryMb = estimateGpuMemoryMb(model, contextTokens)
        val performance = calculateDevicePerformance(totalDeviceMemoryBytes, estimatedMemoryMb)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(MaxRadii.Field),
            color = MaxColors.Background,
            border = BorderStroke(1.dp, if (isSelected) MaxColors.Accent else MaxColors.Outline),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isDownloaded) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectModel(model.id) },
                            modifier = Modifier.size(20.dp),
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaxColors.Accent,
                                unselectedColor = MaxColors.Muted,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (model.isRecommended) {
                                "${model.displayName} (${stringResource(Res.string.litert_recommended)})"
                            } else {
                                model.displayName
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaxColors.Text,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatFileSize(model.sizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaxColors.Muted,
                            )
                            Spacer(Modifier.width(8.dp))
                            DevicePerformanceLabel(performance)
                        }
                    }
                    if (isDownloaded) {
                        IconButton(
                            onClick = { onDeleteModel(model.id) },
                            modifier = Modifier.handCursor(),
                        ) {
                            Icon(
                                imageVector = MaxOutlineIcons.Trash,
                                contentDescription = "Delete model",
                                tint = MaxColors.Muted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else if (!isDownloading) {
                        TextButton(
                            shape = CircleShape,
                            onClick = { onDownloadModel(model) },
                            modifier = Modifier.handCursor(),
                            enabled = downloadingModelId == null,
                        ) {
                            Text(stringResource(Res.string.litert_download), color = MaxColors.Accent)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.litert_context_size, "${contextTokens / 1024}K"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaxColors.Muted,
                )
                MaxSlider(
                    value = contextSliderValue,
                    onValueChange = { contextSliderValue = it },
                    onValueChangeFinished = {
                        onChangeModelContextTokens(model.id, contextTokens)
                    },
                    valueRange = 0f..steps.toFloat(),
                    steps = steps - 1,
                )
                if (isDownloading && downloadProgress != null) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaxColors.Accent,
                        trackColor = MaxColors.Outline,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${(downloadProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaxColors.Muted,
                        )
                        TextButton(
                            shape = CircleShape,
                            onClick = onCancelDownload,
                            modifier = Modifier.handCursor(),
                        ) {
                            Text(
                                text = stringResource(Res.string.litert_cancel),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaxColors.Muted,
                            )
                        }
                    }
                }
            }
        }
    }

    if (downloadError != null) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                when (downloadError) {
                    DownloadError.NOT_ENOUGH_DISK_SPACE -> Res.string.litert_error_not_enough_disk_space
                    DownloadError.NETWORK_ERROR -> Res.string.litert_error_network
                    DownloadError.DOWNLOAD_INCOMPLETE -> Res.string.litert_error_download_incomplete
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaxColors.Error,
        )
    }

    Spacer(Modifier.height(8.dp))

    Text(
        text = stringResource(Res.string.litert_free_space, formatFileSize(freeSpaceBytes)),
        style = MaterialTheme.typography.bodySmall,
        color = MaxColors.Muted,
    )
}

@Composable
private fun DevicePerformanceLabel(performance: DevicePerformance) {
    when (performance) {
        DevicePerformance.GOOD -> Text(
            text = stringResource(Res.string.litert_performance_good),
            style = MaterialTheme.typography.labelSmall,
            color = MaxColors.Ok,
        )

        DevicePerformance.OK -> Text(
            text = stringResource(Res.string.litert_performance_ok),
            style = MaterialTheme.typography.labelSmall,
            color = MaxColors.Warning,
        )

        DevicePerformance.POOR -> Text(
            text = stringResource(Res.string.litert_performance_poor),
            style = MaterialTheme.typography.labelSmall,
            color = MaxColors.Error,
        )
    }
}

@Composable
private fun ConnectionStatusIndicator(status: ConnectionStatus) {
    when (status) {
        ConnectionStatus.Unknown -> return

        ConnectionStatus.Checking -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaxColors.Warning,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.settings_status_checking),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Warning,
                )
            }
        }

        ConnectionStatus.Connected -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaxStatusDot(
                    color = MaxColors.Ok,
                    contentDescription = stringResource(Res.string.settings_status_connected),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.settings_status_connected),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Ok,
                )
            }
        }

        ConnectionStatus.ErrorQuotaExhausted -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaxStatusDot(
                    color = MaxColors.Warning,
                    contentDescription = stringResource(Res.string.settings_status_error_quota_exhausted),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.settings_status_error_quota_exhausted),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Warning,
                )
            }
        }

        ConnectionStatus.ErrorInvalidKey,
        ConnectionStatus.ErrorRateLimited,
        ConnectionStatus.ErrorConnectionFailed,
        ConnectionStatus.Error,
        -> {
            val errorMessage = when (status) {
                ConnectionStatus.ErrorInvalidKey -> stringResource(Res.string.settings_status_error_invalid_key)
                ConnectionStatus.ErrorRateLimited -> stringResource(Res.string.settings_status_error_rate_limited)
                ConnectionStatus.ErrorConnectionFailed -> stringResource(Res.string.settings_status_error_connection_failed)
                else -> stringResource(Res.string.settings_status_error)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaxStatusDot(
                    color = MaxColors.Error,
                    contentDescription = errorMessage,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Error,
                )
            }
        }
    }
}

@Composable
private fun ApiKeyField(
    apiKey: String,
    onChangeApiKey: (String) -> Unit,
    labelText: String,
    testTag: String? = null,
    singleLine: Boolean = false,
) {
    MaxClearableTextField(
        modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
        value = apiKey,
        onValueChange = onChangeApiKey,
        label = {
            Text(
                labelText,
                color = MaxColors.Muted,
            )
        },
        singleLine = singleLine,
    )
}
