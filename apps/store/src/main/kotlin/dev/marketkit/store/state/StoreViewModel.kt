package dev.marketkit.store.state

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import dev.marketkit.store.catalogue.CatalogueSort
import dev.marketkit.store.catalogue.CatalogueState
import dev.marketkit.store.data.storefronts
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

    fun show(sheet: StoreSheet?) = state.update { it.copy(sheet = sheet) }

    fun toggleSaved(id: String) {
        state.update { it.copy(saved = if (id in it.saved) it.saved - id else it.saved + id) }
    }

    fun add(id: String) {
        addQuantity(id, 1)
    }

    fun addQuantity(id: String, quantity: Int): Boolean {
        if (quantity <= 0) return false
        while (true) {
            val current = state.value
            val product = storefronts.getValue(current.brand).products.firstOrNull { it.id == id } ?: return false
            val existing = current.basket[id] ?: 0
            if (quantity > product.stock - existing) return false
            val next = current.withBasketQuantity(id, existing + quantity)
            if (state.compareAndSet(current, next)) return true
        }
    }

    fun setBasketQuantity(id: String, quantity: Int) {
        state.update { current ->
            val product = storefronts.getValue(current.brand).products.firstOrNull { it.id == id }
            if (product != null && id in current.basket && quantity in 0..product.stock) {
                current.withBasketQuantity(id, quantity)
            } else {
                current
            }
        }
    }

    private fun StoreState.withBasketQuantity(id: String, quantity: Int): StoreState {
        val updated = if (quantity == 0) basket - id else basket + (id to quantity)
        return copy(baskets = baskets + (brand to updated))
    }
}
