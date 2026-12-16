package dev.marketkit.store.state

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.marketkit.store.basket.BasketRepository
import dev.marketkit.store.catalogue.CatalogueSort
import dev.marketkit.store.catalogue.CatalogueState
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal class StoreViewModel(
    application: Application,
    private val basketRepository: BasketRepository,
) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("marketkit-store", Application.MODE_PRIVATE)
    private val state = MutableStateFlow(
        StoreState(
            brand = MarketKitBrand.entries.firstOrNull { it.name == preferences.getString("brand", null) }
                ?: MarketKitBrand.Bloom,
            appearance = Appearance.entries.firstOrNull { it.name == preferences.getString("appearance", null) }
                ?: Appearance.System,
        ),
    )
    val ui = combine(state, basketRepository.baskets) { store, baskets ->
        store.copy(baskets = baskets)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, state.value.copy(baskets = basketRepository.baskets.value))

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

    fun addQuantity(id: String, quantity: Int): Boolean =
        basketRepository.add(state.value.brand, id, quantity)

    fun setBasketQuantity(id: String, quantity: Int) {
        basketRepository.setQuantity(state.value.brand, id, quantity)
    }
}
