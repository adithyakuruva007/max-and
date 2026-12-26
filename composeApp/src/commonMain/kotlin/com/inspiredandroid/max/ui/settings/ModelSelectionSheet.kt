package com.inspiredandroid.max.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.formatContextWindow
import com.inspiredandroid.max.formatReleaseDate
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxOutlinedTextField
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.components.MaxSearchField
import com.inspiredandroid.max.ui.components.VerticalScrollbarForGrid
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.model_sort_context
import max.composeapp.generated.resources.model_sort_date
import max.composeapp.generated.resources.model_sort_score
import max.composeapp.generated.resources.settings_model_label
import max.composeapp.generated.resources.settings_model_search
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModelSelection(
    currentSelectedModel: SettingsModel?,
    models: ImmutableList<SettingsModel>,
    onClick: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    if (models.isNotEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
        ) {
            MaxOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = currentSelectedModel?.let { it.displayName ?: it.id } ?: "",
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        stringResource(Res.string.settings_model_label),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                },
                trailingIcon = {
                    Icon(
                        modifier = Modifier.handCursor(),
                        imageVector = MaxOutlineIcons.ChevronDown,
                        contentDescription = null,
                        tint = MaxColors.Text,
                    )
                },
            )
            // Transparent overlay to capture clicks reliably on all platforms
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .handCursor()
                    .clickable { expanded = true },
            )
        }
        if (expanded) {
            ModalBottomSheet(
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                containerColor = MaxColors.Card,
                contentColor = MaxColors.Text,
                tonalElevation = 0.dp,
                onDismissRequest = {
                    expanded = false
                },
            ) {
                var searchQuery by remember { mutableStateOf("") }
                val filteredModels = if (searchQuery.isBlank()) {
                    models
                } else {
                    models.filter {
                        it.id.contains(searchQuery, ignoreCase = true) ||
                            it.subtitle.contains(searchQuery, ignoreCase = true) ||
                            it.displayName?.contains(searchQuery, ignoreCase = true) == true
                    }
                }
                if (models.size > 6) {
                    MaxSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(Res.string.settings_model_search),
                    )
                }
                var sortOption by remember { mutableStateOf(ModelSortOption.Score) }
                val sortedModels = remember(filteredModels, sortOption, searchQuery) {
                    val base = filteredModels.sortedWith(sortOption.comparator)
                    if (searchQuery.isBlank()) {
                        base
                    } else {
                        base.sortedBy { model ->
                            val name = model.displayName ?: model.id
                            when {
                                name.contains(searchQuery, ignoreCase = true) -> 0
                                model.subtitle.contains(searchQuery, ignoreCase = true) -> 1
                                else -> 2
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ModelSortOption.entries.forEach { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { sortOption = option },
                            label = { Text(stringResource(option.labelRes)) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaxColors.Background,
                                labelColor = MaxColors.Muted,
                                selectedContainerColor = MaxColors.Text,
                                selectedLabelColor = MaxColors.Background,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sortOption == option,
                                borderColor = MaxColors.Outline,
                                selectedBorderColor = MaxColors.Text,
                            ),
                            modifier = Modifier.handCursor(),
                        )
                    }
                }
                val gridState = rememberLazyGridState()
                LaunchedEffect(sortOption) {
                    gridState.scrollToItem(0)
                }
                Box(modifier = Modifier.navigationBarsPadding()) {
                    LazyVerticalGrid(
                        GridCells.Adaptive(300.dp),
                        state = gridState,
                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(sortedModels, key = { it.id }) { model ->
                            ModelCard(
                                model = model,
                                isSelected = currentSelectedModel?.id == model.id,
                                onClick = {
                                    onClick(model.id)
                                    expanded = false
                                },
                            )
                        }
                    }
                    VerticalScrollbarForGrid(
                        gridState = gridState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

private enum class ModelSortOption(
    val labelRes: StringResource,
    val comparator: Comparator<SettingsModel>,
) {
    Date(Res.string.model_sort_date, compareByDescending<SettingsModel> { it.releaseDate }.thenBy { it.id }),
    Score(Res.string.model_sort_score, compareByDescending<SettingsModel> { it.arenaScore }.thenBy { it.id }),
    Ctx(Res.string.model_sort_context, compareByDescending<SettingsModel> { it.contextWindow }.thenBy { it.id }),
}

@Composable
private fun ModelCard(model: SettingsModel, isSelected: Boolean, onClick: () -> Unit) {
    val displayName = model.displayName?.takeIf { it.isNotBlank() && it != model.id }
    val title = displayName ?: model.id
    val secondary = if (displayName == null && model.subtitle.isNotBlank()) model.subtitle else null
    val contextText = model.contextWindow?.let { formatContextWindow(it) }
    val releaseText = model.releaseDate?.let { formatReleaseDate(it) }
    val detailText = listOfNotNull(releaseText, model.parameterCount, contextText)
        .joinToString("  ·  ").ifEmpty { null }

    val primaryColor = if (isSelected) MaxColors.Accent else MaxColors.Text
    val secondaryColor = MaxColors.Muted
    Card(
        modifier = Modifier
            .handCursor()
            .clip(RoundedCornerShape(MaxRadii.Field))
            .clickable { onClick() },
        shape = RoundedCornerShape(MaxRadii.Field),
        border = BorderStroke(1.dp, if (isSelected) MaxColors.Accent else MaxColors.Outline),
        colors = CardDefaults.cardColors(
            containerColor = MaxColors.Background,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = primaryColor,
                    modifier = Modifier.weight(1f),
                )
                model.arenaScore?.let { score ->
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.labelSmall,
                        color = arenaScoreColor(score),
                    )
                }
            }
            secondary?.let {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryColor,
                )
            }
            detailText?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryColor,
                )
            }
        }
    }
}

private fun arenaScoreColor(score: Int): Color = when {
    score >= 1350 -> MaxColors.Ok
    score >= 1250 -> MaxColors.Accent
    else -> MaxColors.Warning
}
