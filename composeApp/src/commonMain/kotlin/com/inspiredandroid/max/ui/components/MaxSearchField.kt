package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons

@Composable
fun MaxSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    clearContentDescription: String? = null,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        shape = RoundedCornerShape(MaxRadii.Card),
        singleLine = true,
        placeholder = { Text(placeholder, color = MaxColors.Muted) },
        leadingIcon = { Icon(MaxOutlineIcons.Search, contentDescription = null, tint = MaxColors.Muted) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.handCursor(),
                ) {
                    Icon(MaxOutlineIcons.Close, contentDescription = clearContentDescription, tint = MaxColors.Muted)
                }
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaxColors.Accent,
            unfocusedBorderColor = MaxColors.Outline,
            disabledBorderColor = MaxColors.Outline.copy(alpha = 0.5f),
            focusedContainerColor = MaxColors.Card,
            unfocusedContainerColor = MaxColors.Card,
            focusedTextColor = MaxColors.Text,
            unfocusedTextColor = MaxColors.Text,
            cursorColor = MaxColors.Accent,
        ),
    )
}
