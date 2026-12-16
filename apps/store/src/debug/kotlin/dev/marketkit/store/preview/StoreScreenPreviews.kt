package dev.marketkit.store.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.catalogue.CatalogueActions
import dev.marketkit.store.catalogue.ProductCatalogue
import dev.marketkit.store.home.StoreHome
import dev.marketkit.store.navigation.StoreFrame
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState
import dev.marketkit.tokens.MarketKitBrand

@Preview(name = "Store Home", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun StoreHomePreview(@PreviewParameter(StorePreviewThemes::class) theme: StoreState) {
    MarketKitTheme(theme.brand, darkTheme = theme.appearance == Appearance.Dark) {
        StoreFrame(theme, StoreDestination.Home, PreviewStoreActions) { StoreHome(theme, PreviewStoreActions) }
    }
}

internal class StorePreviewThemes : PreviewParameterProvider<StoreState> {
    override val values = MarketKitBrand.entries.asSequence().flatMap { brand ->
        sequenceOf(Appearance.Light, Appearance.Dark).map { appearance -> StoreState(brand, appearance) }
    }

    override fun getDisplayName(index: Int): String =
        values.elementAt(index).let { "${it.brand.name} · ${it.appearance.name}" }
}

internal val PreviewStoreActions = StoreActions(
    openSearch = {},
    selectSection = {},
    selectCategory = {},
    selectBrand = {},
    selectAppearance = {},
    show = {},
    openProduct = {},
    openBasket = {},
    toggleSaved = {},
    add = {},
)

@Preview(name = "Product Catalogue", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun CataloguePreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, StoreDestination.Explore, PreviewStoreActions) {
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
    openProduct = {},
    toggleSaved = {},
    add = {},
)
