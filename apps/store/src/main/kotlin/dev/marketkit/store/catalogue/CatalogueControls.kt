package dev.marketkit.store.catalogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkFilterChip
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.Storefront

@Composable
internal fun CatalogueCategories(store: Storefront, selected: String?, select: (String?) -> Unit) {
    val spacing = MarketKitTheme.spacing
    val categories = listOf(null) + store.categories.map(Product::category)
    LazyRow(
        contentPadding = PaddingValues(horizontal = spacing.md),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        items(categories, key = { it ?: "all-categories" }) { category ->
            MkFilterChip(
                label = category ?: "All",
                selected = selected == category,
                onClick = { select(category) },
            )
        }
    }
}

@Composable
internal fun CatalogueResultHeader(count: Int, state: CatalogueState, select: (CatalogueSort) -> Unit) {
    val colors = MarketKitTheme.colors
    var sortOpen by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
            Text(if (count == 1) "1 product" else "$count products", style = MarketKitTheme.typography.bodyMedium)
            if (state.savedOnly) Text("Saved only", style = MarketKitTheme.typography.bodySmall, color = colors.muted)
        }
        Box(Modifier.weight(1.4f), contentAlignment = Alignment.CenterEnd) {
            MkButton(
                "Sort: ${state.sort.label}",
                { sortOpen = true },
                variant = MkButtonVariant.Tertiary,
                size = MkButtonSize.Small,
                trailingIcon = { MkIcon(MkGlyph.Chevron) },
            )
            DropdownMenu(
                expanded = sortOpen,
                onDismissRequest = { sortOpen = false },
                containerColor = colors.surface,
                shape = MarketKitTheme.shapes.control,
            ) {
                CatalogueSort.entries.forEach { sort ->
                    DropdownMenuItem(
                        text = { Text(sort.label) },
                        onClick = {
                            sortOpen = false
                            select(sort)
                        },
                        trailingIcon = if (sort == state.sort) {
                            { MkIcon(MkGlyph.Check, description = "Selected") }
                        } else null,
                    )
                }
            }
        }
    }
}

@Composable
internal fun EmptyCatalogue(reset: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    MkCard(Modifier.fillMaxWidth(), tone = MkCardTone.Subtle) {
        Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text("No products found", style = MarketKitTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text("Try another search or clear your filters.", color = MarketKitTheme.colors.muted)
            MkButton("Clear filters", reset, size = MkButtonSize.Small, variant = MkButtonVariant.Secondary)
        }
    }
}

@Composable
internal fun CatalogueFilterDialog(savedOnly: Boolean, select: (Boolean) -> Unit, dismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Filter products") },
        shape = MarketKitTheme.shapes.panel,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.xs)) {
                listOf(false to "All products", true to "Saved only").forEach { (value, label) ->
                    MkButton(
                        label,
                        {
                            select(value)
                            dismiss()
                        },
                        size = MkButtonSize.Small,
                        variant = if (value == savedOnly) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                    )
                }
            }
        },
        confirmButton = { MkButton("Done", dismiss, size = MkButtonSize.Small, variant = MkButtonVariant.Tertiary) },
    )
}
