package dev.marketkit.store

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkFilterChip
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.MarketKitBrand

internal class CatalogueActions(
    val back: () -> Unit,
    val search: (String) -> Unit,
    val showSearch: (Boolean) -> Unit,
    val selectCategory: (String?) -> Unit,
    val selectSort: (CatalogueSort) -> Unit,
    val showSavedOnly: (Boolean) -> Unit,
    val resetFilters: () -> Unit,
    val toggleSaved: (String) -> Unit,
    val add: (String) -> Unit,
)

@Composable
internal fun ProductCatalogue(
    brand: MarketKitBrand,
    state: CatalogueState,
    saved: Set<String>,
    actions: CatalogueActions,
) {
    val store = storefronts.getValue(brand)
    val spacing = MarketKitTheme.spacing
    val products = store.catalogueProducts(state, saved)
    val gridState = rememberLazyGridState()
    val columns = if (LocalDensity.current.fontScale >= 1.6f) 1 else 2
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.query, state.category, state.sort, state.savedOnly) { gridState.scrollToItem(0) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkIconButton(MkGlyph.Back, "Back to Home", actions.back)
                Text(
                    state.category ?: "Catalogue",
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MarketKitTheme.typography.titleLarge,
                )
                MkIconButton(
                    if (state.searchExpanded) MkGlyph.Close else MkGlyph.Search,
                    if (state.searchExpanded) "Close search" else "Search products",
                    { actions.showSearch(!state.searchExpanded) },
                )
                MkIconButton(MkGlyph.Filter, "Filter products", { filtersOpen = true })
            }
            if (state.searchExpanded) {
                val focus = remember { FocusRequester() }
                LaunchedEffect(focus) { focus.requestFocus() }
                MkTextField(
                    state.query,
                    actions.search,
                    store.searchLabel,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md).focusRequester(focus),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    leadingIcon = { MkIcon(MkGlyph.Search) },
                )
            }
            CatalogueCategories(store, state.category, actions.selectCategory)
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item(key = "results-header", span = { GridItemSpan(maxLineSpan) }) {
                    CatalogueResultHeader(products.size, state, actions.selectSort)
                }
                if (products.isEmpty()) {
                    item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                        EmptyCatalogue(actions.resetFilters)
                    }
                } else {
                    items(products, key = Product::id) { product ->
                        StoreProductCard(
                            product = product,
                            saved = product.id in saved,
                            onSave = { actions.toggleSaved(product.id) },
                            add = { actions.add(product.id) },
                            compactAction = true,
                        )
                    }
                }
            }
        }
    }
    if (filtersOpen) CatalogueFilterDialog(state.savedOnly, actions.showSavedOnly) { filtersOpen = false }
}

@Composable
private fun CatalogueCategories(store: Storefront, selected: String?, select: (String?) -> Unit) {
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
private fun CatalogueResultHeader(count: Int, state: CatalogueState, select: (CatalogueSort) -> Unit) {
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
private fun EmptyCatalogue(reset: () -> Unit) {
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
private fun CatalogueFilterDialog(savedOnly: Boolean, select: (Boolean) -> Unit, dismiss: () -> Unit) {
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

@Preview(name = "Product Catalogue", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun CataloguePreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, HomeSection.Explore, PreviewHomeActions) {
            ProductCatalogue(state.brand, state.catalogue, state.saved, PreviewCatalogueActions)
        }
    }
}

private val PreviewCatalogueActions = CatalogueActions(
    back = {},
    search = {},
    showSearch = {},
    selectCategory = {},
    selectSort = {},
    showSavedOnly = {},
    resetFilters = {},
    toggleSaved = {},
    add = {},
)
