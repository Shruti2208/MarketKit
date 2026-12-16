package dev.marketkit.store

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.core.content.edit

internal enum class Appearance { System, Light, Dark }
internal enum class HomeSection { Home, Explore, Saved }
internal enum class HomeSheet { Brands, Basket, Preferences }

internal data class StoreState(
    val brand: MarketKitBrand,
    val appearance: Appearance,
    val baskets: Map<MarketKitBrand, Map<String, Int>> = emptyMap(),
    val saved: Set<String> = emptySet(),
    val query: String = "",
    val category: String? = null,
    val section: HomeSection = HomeSection.Home,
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
        state.update { it.copy(brand = brand, category = null, query = "", section = HomeSection.Home, sheet = null) }
    }

    fun selectAppearance(appearance: Appearance) {
        preferences.edit { putString("appearance", appearance.name) }
        state.update { it.copy(appearance = appearance, sheet = null) }
    }

    fun selectSection(section: HomeSection) {
        state.update { it.copy(section = section, query = "", category = null) }
    }

    fun selectCategory(category: String) {
        state.update { it.copy(category = category, section = HomeSection.Explore, query = "") }
    }

    fun search(query: String) {
        state.update { it.copy(query = query, category = null, section = HomeSection.Explore) }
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
