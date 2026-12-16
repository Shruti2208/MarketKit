package dev.marketkit.store.navigation

import androidx.compose.foundation.layout.Arrangement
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
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreState
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StorefrontDialog(state: StoreState, actions: StoreActions) {
    val spacing = MarketKitTheme.spacing
    AlertDialog(
        onDismissRequest = { actions.show(null) },
        title = { Text("Choose a storefront") },
        shape = MarketKitTheme.shapes.panel,
        confirmButton = { MkButton("Done", { actions.show(null) }, size = MkButtonSize.Small) },
        text = {
            FlowRow(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                MarketKitBrand.entries.forEach { brand ->
                    MkButton(
                        brand.name,
                        { actions.selectBrand(brand) },
                        size = MkButtonSize.Small,
                        variant = if (state.brand == brand) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                    )
                }
            }
        },
    )
}
