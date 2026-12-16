package dev.marketkit.store

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StoreHome(state: StoreState, actions: StoreHomeActions) {
    val store = storefronts.getValue(state.brand)
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    val scroll = rememberScrollState()
    LaunchedEffect(state.brand, state.section, state.category) { scroll.scrollTo(0) }
    Surface(color = colors.background, contentColor = colors.text) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxWidth()
                        .verticalScroll(scroll)
                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    StoreHeader(state, store, actions)
                    MkTextField(
                        value = state.query,
                        onValueChange = actions.search,
                        label = store.searchLabel,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        leadingIcon = { MkIcon(MkGlyph.Search) },
                    )
                    if (state.section == HomeSection.Home) {
                        Promotion(store) { actions.selectSection(HomeSection.Explore) }
                    }
                    if (state.section != HomeSection.Saved) {
                        Categories(store, state.category, actions)
                    }
                    val products = store.matching(
                        state.query,
                        state.category,
                        state.saved.takeIf { state.section == HomeSection.Saved },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        val title = when (state.section) {
                            HomeSection.Home -> store.featured
                            HomeSection.Explore -> state.category ?: "Explore products"
                            HomeSection.Saved -> "Saved products"
                        }
                        StoreHomeHeading(title)
                        if (products.isEmpty()) {
                            val message = if (state.section == HomeSection.Saved) "Save a product to find it here." else "No products match your search."
                            MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
                                Text(message, Modifier.padding(spacing.md), color = colors.muted)
                            }
                        } else {
                            ProductGrid(products, state, actions)
                        }
                    }
                }
            }
            StoreNavigation(state.section, actions)
        }
        state.sheet?.let { StoreDialog(it, state, store, actions) }
    }
}

@Composable
internal fun StoreHomeHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MarketKitTheme.typography.titleLarge)
}

@Preview(name = "Store Home", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun StoreHomePreview(@PreviewParameter(StorePreviewThemes::class) theme: StoreState) {
    MarketKitTheme(theme.brand, darkTheme = theme.appearance == Appearance.Dark) {
        StoreHome(theme, PreviewHomeActions)
    }
}

internal class StorePreviewThemes : PreviewParameterProvider<StoreState> {
    override val values = MarketKitBrand.entries.asSequence().flatMap { brand ->
        sequenceOf(Appearance.Light, Appearance.Dark).map { appearance -> StoreState(brand, appearance) }
    }

    override fun getDisplayName(index: Int): String =
        values.elementAt(index).let { "${it.brand.name} · ${it.appearance.name}" }
}

private val PreviewHomeActions = StoreHomeActions(
    search = {},
    selectSection = {},
    selectCategory = {},
    selectBrand = {},
    selectAppearance = {},
    show = {},
    toggleSaved = {},
    add = {},
)
