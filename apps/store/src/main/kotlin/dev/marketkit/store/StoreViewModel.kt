package dev.marketkit.store

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal enum class Appearance { System, Light, Dark }
internal enum class HomeSection { Home, Explore, Saved }
internal enum class HomeSheet { Brands, Basket, Preferences }

internal data class StoreState(
    val brand: MarketKitBrand,
    val appearance: Appearance,
    val baskets: Map<MarketKitBrand, Map<String, Int>> = emptyMap(),
    val saved: Set<String> = emptySet(),
    val catalogue: CatalogueState = CatalogueState(),
    val sheet: HomeSheet? = null,
) {
    val basket: Map<String, Int> get() = baskets[brand].orEmpty()
    val basketCount: Int get() = basket.values.sum()
}

internal class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("marketkit-store", Application.MODE_PRIVATE)
    private val state = MutableStateFlow(
        StoreState(
            brand = MarketKitBrand.entries.firstOrNull { it.name == preferences.getString("brand", null) }
                ?: MarketKitBrand.Bloom,
            appearance = Appearance.entries.firstOrNull { it.name == preferences.getString("appearance", null) }
                ?: Appearance.System,
        ),
    )
    val ui = state.asStateFlow()

    fun selectBrand(brand: MarketKitBrand) {
        preferences.edit { putString("brand", brand.name) }
        state.update { it.copy(brand = brand, catalogue = CatalogueState(), sheet = null) }
    }

    fun selectAppearance(appearance: Appearance) {
        preferences.edit { putString("appearance", appearance.name) }
        state.update { it.copy(appearance = appearance, sheet = null) }
    }

    fun openCatalogue(category: String? = null, search: Boolean = false) {
        state.update { it.copy(catalogue = CatalogueState(category = category, searchExpanded = search)) }
    }

    fun setCatalogueCategory(category: String?) = updateCatalogue { copy(category = category) }

    fun setCatalogueQuery(query: String) = updateCatalogue { copy(query = query) }

    fun setCatalogueSort(sort: CatalogueSort) = updateCatalogue { copy(sort = sort) }

    fun setSavedOnly(savedOnly: Boolean) = updateCatalogue { copy(savedOnly = savedOnly) }

    fun showCatalogueSearch(show: Boolean) = updateCatalogue {
        copy(searchExpanded = show, query = if (show) query else "")
    }

    fun clearCatalogueFilters() = updateCatalogue {
        copy(category = null, query = "", savedOnly = false)
    }

    private fun updateCatalogue(transform: CatalogueState.() -> CatalogueState) {
        state.update { it.copy(catalogue = it.catalogue.transform()) }
    }

    fun show(sheet: HomeSheet?) = state.update { it.copy(sheet = sheet) }

    fun toggleSaved(id: String) {
        state.update { it.copy(saved = if (id in it.saved) it.saved - id else it.saved + id) }
    }

    fun add(id: String) {
        state.update {
            val basket = it.basket + (id to ((it.basket[id] ?: 0) + 1))
            it.copy(baskets = it.baskets + (it.brand to basket))
        }
    }
}
