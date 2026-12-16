package dev.marketkit.store.catalogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.product.StoreProductCard
import dev.marketkit.tokens.MarketKitBrand

internal class CatalogueActions(
    val back: () -> Unit,
    val search: (String) -> Unit,
    val showSearch: (Boolean) -> Unit,
    val selectCategory: (String?) -> Unit,
    val selectSort: (CatalogueSort) -> Unit,
    val showSavedOnly: (Boolean) -> Unit,
    val resetFilters: () -> Unit,
    val openProduct: (String) -> Unit,
    val toggleSaved: (String) -> Unit,
    val add: (String) -> Unit,
)

@Composable
internal fun ProductCatalogue(
    brand: MarketKitBrand,
    state: CatalogueState,
    saved: Set<String>,
    actions: CatalogueActions,
    basket: Map<String, Int> = emptyMap(),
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
                            onOpen = { actions.openProduct(product.id) },
                            add = { actions.add(product.id) },
                            compactAction = true,
                            canAdd = (basket[product.id] ?: 0) < product.stock,
                        )
                    }
                }
            }
        }
    }
    if (filtersOpen) CatalogueFilterDialog(state.savedOnly, actions.showSavedOnly) { filtersOpen = false }
}
