package dev.marketkit.store.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.marketkit.store.catalogue.CatalogueActions
import dev.marketkit.store.catalogue.ProductCatalogue
import dev.marketkit.store.home.StoreHome
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState
import dev.marketkit.store.state.StoreViewModel

@Composable
internal fun StoreApp(state: StoreState, model: StoreViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val currentSection = StoreDestination.entries.firstOrNull { it.name == entry?.destination?.route } ?: StoreDestination.Home
    val actions = remember(model, nav) {
        fun navigate(section: StoreDestination) {
            nav.navigate(section.name) {
                popUpTo(nav.graph.findStartDestination().id)
                launchSingleTop = true
            }
        }
        StoreActions(
            openSearch = {
                model.openCatalogue(search = true)
                navigate(StoreDestination.Explore)
            },
            selectSection = { section ->
                if (section == StoreDestination.Explore) model.openCatalogue()
                navigate(section)
            },
            selectCategory = { category ->
                model.openCatalogue(category)
                navigate(StoreDestination.Explore)
            },
            selectBrand = { brand ->
                model.selectBrand(brand)
                navigate(StoreDestination.Home)
            },
            selectAppearance = model::selectAppearance,
            show = model::show,
            toggleSaved = model::toggleSaved,
            add = model::add,
        )
    }
    val catalogueActions = remember(model, nav) {
        CatalogueActions(
            back = { nav.popBackStack() },
            search = model::setCatalogueQuery,
            showSearch = model::showCatalogueSearch,
            selectCategory = model::setCatalogueCategory,
            selectSort = model::setCatalogueSort,
            showSavedOnly = model::setSavedOnly,
            resetFilters = model::clearCatalogueFilters,
            toggleSaved = model::toggleSaved,
            add = model::add,
        )
    }
    val currentState by rememberUpdatedState(state)
    StoreFrame(state, currentSection, actions) {
        NavHost(nav, startDestination = StoreDestination.Home.name) {
            composable(StoreDestination.Home.name) { StoreHome(currentState, actions) }
            composable(StoreDestination.Saved.name) { StoreHome(currentState, actions, savedOnly = true) }
            composable(StoreDestination.Explore.name) {
                ProductCatalogue(currentState.brand, currentState.catalogue, currentState.saved, catalogueActions)
            }
        }
    }
}
