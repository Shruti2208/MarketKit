package dev.marketkit.store.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreSheet
import dev.marketkit.store.state.StoreState
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StoreDialog(sheet: StoreSheet, state: StoreState, actions: StoreActions) {
    val spacing = MarketKitTheme.spacing
    val title = when (sheet) {
        StoreSheet.Brands -> "Choose a storefront"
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
