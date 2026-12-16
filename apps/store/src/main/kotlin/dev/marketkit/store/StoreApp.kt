package dev.marketkit.store

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.marketkit.foundation.MarketKitTheme

@Composable
internal fun StoreApp(state: StoreState, model: StoreViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val currentSection = HomeSection.entries.firstOrNull { it.name == entry?.destination?.route } ?: HomeSection.Home
    val actions = remember(model, nav) {
        fun navigate(section: HomeSection) {
            nav.navigate(section.name) {
                popUpTo(nav.graph.findStartDestination().id)
                launchSingleTop = true
            }
        }
        StoreHomeActions(
            openSearch = {
                model.openCatalogue(search = true)
                navigate(HomeSection.Explore)
            },
            selectSection = { section ->
                if (section == HomeSection.Explore) model.openCatalogue()
                navigate(section)
            },
            selectCategory = { category ->
                model.openCatalogue(category)
                navigate(HomeSection.Explore)
            },
            selectBrand = { brand ->
                model.selectBrand(brand)
                navigate(HomeSection.Home)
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
        NavHost(nav, startDestination = HomeSection.Home.name) {
            composable(HomeSection.Home.name) { StoreHome(currentState, actions) }
            composable(HomeSection.Saved.name) { StoreHome(currentState, actions, savedOnly = true) }
            composable(HomeSection.Explore.name) {
                ProductCatalogue(currentState.brand, currentState.catalogue, currentState.saved, catalogueActions)
            }
        }
    }
}

@Composable
internal fun StoreFrame(
    state: StoreState,
    section: HomeSection,
    actions: StoreHomeActions,
    content: @Composable () -> Unit,
) {
    val colors = MarketKitTheme.colors
    Surface(color = colors.background, contentColor = colors.text) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            StoreNavigation(section, state.basketCount, actions)
        }
        state.sheet?.let { StoreDialog(it, state, storefronts.getValue(state.brand), actions) }
    }
}
