package dev.marketkit.store.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.marketkit.store.basket.BasketRepository
import dev.marketkit.store.basket.BasketScreen
import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.catalogue.CatalogueActions
import dev.marketkit.store.catalogue.ProductCatalogue
import dev.marketkit.store.checkout.CheckoutScreen
import dev.marketkit.store.checkout.CheckoutViewModel
import dev.marketkit.store.data.price
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.details.ProductDetails
import dev.marketkit.store.details.ProductDetailsActions
import dev.marketkit.store.details.ProductUnavailable
import dev.marketkit.store.home.StoreHome
import dev.marketkit.store.order.DemoReceipt
import dev.marketkit.store.order.OrderConfirmation
import dev.marketkit.store.settings.StoreSettings
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState
import dev.marketkit.store.state.StoreViewModel

private const val ProductId = "productId"
private const val DetailsRoute = "product/{$ProductId}"
private const val BasketRoute = "basket"
private const val CheckoutRoute = "checkout"
private const val ConfirmationRoute = "order-confirmation"
private const val SettingsRoute = "settings"
private const val ReceiptKey = "demoReceipt"

@Composable
internal fun StoreApp(state: StoreState, model: StoreViewModel, baskets: BasketRepository) {
    val context = LocalContext.current
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val currentSection = StoreDestination.entries.firstOrNull { it.name == route } ?: StoreDestination.Home
    val openProduct: (String) -> Unit = remember(nav) { { id ->
        nav.navigate("product/${Uri.encode(id)}") { launchSingleTop = true }
    } }
    val openBasket: () -> Unit = remember(nav) {
        { nav.navigate(BasketRoute) { launchSingleTop = true } }
    }
    val actions = remember(model, nav, openProduct, openBasket) {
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
            show = model::show,
            openProduct = openProduct,
            openBasket = openBasket,
            openSettings = { nav.navigate(SettingsRoute) { launchSingleTop = true } },
            toggleSaved = model::toggleSaved,
            add = model::add,
        )
    }
    val catalogueActions = remember(model, nav, openProduct) {
        CatalogueActions(
            back = { nav.popBackStack() },
            search = model::setCatalogueQuery,
            showSearch = model::showCatalogueSearch,
            selectCategory = model::setCatalogueCategory,
            selectSort = model::setCatalogueSort,
            showSavedOnly = model::setSavedOnly,
            resetFilters = model::clearCatalogueFilters,
            openProduct = openProduct,
            toggleSaved = model::toggleSaved,
            add = model::add,
        )
    }
    val currentState by rememberUpdatedState(state)
    val showNavigation = route == null || StoreDestination.entries.any { it.name == route }
    StoreFrame(state, currentSection, actions, showNavigation = showNavigation) {
        NavHost(nav, startDestination = StoreDestination.Home.name) {
            composable(StoreDestination.Home.name) { StoreHome(currentState, actions) }
            composable(StoreDestination.Saved.name) { StoreHome(currentState, actions, savedOnly = true) }
            composable(StoreDestination.Explore.name) {
                ProductCatalogue(currentState.brand, currentState.catalogue, currentState.saved, catalogueActions, currentState.basket)
            }
            composable(SettingsRoute) {
                StoreSettings(
                    brand = currentState.brand,
                    appearance = currentState.appearance,
                    back = { nav.popBackStack() },
                    selectBrand = model::selectBrand,
                    selectAppearance = model::selectAppearance,
                )
            }
            composable(BasketRoute) {
                val products = storefronts.getValue(currentState.brand).products
                BasketScreen(
                    quote = quoteBasket(products, currentState.basket),
                    back = { nav.popBackStack() },
                    setQuantity = model::setBasketQuantity,
                    openCheckout = { nav.navigate(CheckoutRoute) { launchSingleTop = true } },
                )
            }
            composable(CheckoutRoute) { checkoutEntry ->
                val checkout: CheckoutViewModel = viewModel(viewModelStoreOwner = checkoutEntry) {
                    CheckoutViewModel(currentState.brand, baskets)
                }
                val checkoutState by checkout.ui.collectAsStateWithLifecycle()
                CheckoutScreen(
                    state = checkoutState,
                    back = { nav.popBackStack() },
                    edit = checkout::edit,
                    selectDelivery = checkout::selectDelivery,
                    placeDemoOrder = {
                        checkout.placeDemoOrder(checkoutState)?.let { receipt ->
                            nav.navigate(ConfirmationRoute) {
                                popUpTo(nav.graph.findStartDestination().id)
                                launchSingleTop = true
                            }
                            nav.currentBackStackEntry?.savedStateHandle?.set(ReceiptKey, receipt)
                        }
                    },
                )
            }
            composable(ConfirmationRoute) { confirmationEntry ->
                val receipt by confirmationEntry.savedStateHandle
                    .getStateFlow<DemoReceipt?>(ReceiptKey, null).collectAsStateWithLifecycle()
                OrderConfirmation(receipt, continueShopping = { actions.selectSection(StoreDestination.Home) })
            }
            composable(DetailsRoute, arguments = listOf(navArgument(ProductId) { type = NavType.StringType })) { destination ->
                val id = destination.arguments?.getString(ProductId)
                val products = storefronts.getValue(currentState.brand).products
                val product = products.firstOrNull { it.id == id }
                if (product == null) {
                    ProductUnavailable { nav.popBackStack() }
                } else {
                    ProductDetails(
                        product = product,
                        saved = product.id in currentState.saved,
                        basketQuantity = currentState.basket[product.id] ?: 0,
                        actions = ProductDetailsActions(
                            back = { nav.popBackStack() },
                            toggleSaved = { model.toggleSaved(product.id) },
                            share = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${product.name} · ${price(product.pence)} on ${currentState.brand.name}")
                                }
                                context.startActivity(Intent.createChooser(share, "Share product"))
                            },
                            add = { count -> model.addQuantity(product.id, count) },
                            viewBasket = openBasket,
                        ),
                    )
                }
            }
        }
    }
}
