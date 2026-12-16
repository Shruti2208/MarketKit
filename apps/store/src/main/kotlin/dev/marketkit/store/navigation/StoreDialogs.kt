package dev.marketkit.store.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Storefront
import dev.marketkit.store.data.price
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreSheet
import dev.marketkit.store.state.StoreState
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StoreDialog(sheet: StoreSheet, state: StoreState, store: Storefront, actions: StoreActions) {
    val spacing = MarketKitTheme.spacing
    val title = when (sheet) {
        StoreSheet.Brands -> "Choose a storefront"
        StoreSheet.Basket -> "${state.brand.name} basket"
        StoreSheet.Preferences -> "Store preferences"
    }
    AlertDialog(
        onDismissRequest = { actions.show(null) },
        title = { Text(title) },
        shape = MarketKitTheme.shapes.panel,
        confirmButton = { MkButton("Done", { actions.show(null) }, size = MkButtonSize.Small) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                when (sheet) {
                    StoreSheet.Brands -> FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        MarketKitBrand.entries.forEach { brand ->
                            MkButton(
                                brand.name,
                                { actions.selectBrand(brand) },
                                size = MkButtonSize.Small,
                                variant = if (state.brand == brand) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                            )
                        }
                    }
                    StoreSheet.Basket -> {
                        if (state.basket.isEmpty()) Text("Your basket is empty.")
                        var total = 0
                        store.products.forEach { product ->
                            val quantity = state.basket[product.id] ?: 0
                            if (quantity > 0) {
                                val lineTotal = product.pence * quantity
                                total += lineTotal
                                Text("${product.name} × $quantity · ${price(lineTotal)}")
                            }
                        }
                        if (total > 0) Text("Subtotal ${price(total)}", style = MarketKitTheme.typography.titleMedium)
                    }
                    StoreSheet.Preferences -> {
                        Text("Appearance", style = MarketKitTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Appearance.entries.forEach { appearance ->
                                MkButton(
                                    appearance.name,
                                    { actions.selectAppearance(appearance) },
                                    size = MkButtonSize.Small,
                                    variant = if (state.appearance == appearance) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                                )
                            }
                        }
                        MkButton("Switch storefront", { actions.show(StoreSheet.Brands) }, variant = MkButtonVariant.Secondary)
                    }
                }
            }
        },
    )
}
