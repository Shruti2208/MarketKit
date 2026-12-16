package dev.marketkit.components

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.marketkit.foundation.MarketKitTheme

/** A selectable filter with selection owned by the caller. */
@Composable
fun MkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MarketKitTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier,
        shape = MarketKitTheme.shapes.control,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = colors.text,
            selectedContainerColor = colors.action,
            selectedLabelColor = colors.onAction,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.controlOutline,
            selectedBorderColor = colors.action,
        ),
    )
}

@Preview
@Composable
private fun SelectedChipPreview() {
    MarketKitTheme { MkFilterChip("All", selected = true, onClick = {}) }
}
