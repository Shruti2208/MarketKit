package dev.marketkit.studio.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MarketKitDesignSystem
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.PreviewMode
import dev.marketkit.studio.catalogue.ComponentCatalogueScreen
import dev.marketkit.tokens.MarketKitBrand

internal enum class StudioDestination { Sampler, Catalogue }

@Composable
internal fun StudioScreen(
    initialBrand: MarketKitBrand = MarketKitBrand.Bloom,
    initialMode: PreviewMode? = null,
    initialDestination: StudioDestination = StudioDestination.Sampler,
    updateSystemBars: @Composable (Boolean) -> Unit = {},
) {
    var brand by rememberSaveable { mutableStateOf(initialBrand) }
    var modeOverride by rememberSaveable { mutableStateOf(initialMode) }
    var destination by rememberSaveable { mutableStateOf(initialDestination) }
    val destinationState = rememberSaveableStateHolder()
    val systemDark = isSystemInDarkTheme()
    val selectedMode = modeOverride ?: if (systemDark) PreviewMode.Dark else PreviewMode.Light
    val dark = selectedMode == PreviewMode.Dark

    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = destination == StudioDestination.Catalogue) { destination = StudioDestination.Sampler }
    }
    updateSystemBars(dark)
    MarketKitTheme(brand, dark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MarketKitTheme.colors.background,
            contentColor = MarketKitTheme.colors.text,
        ) {
            Box(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                destinationState.SaveableStateProvider(destination.name) {
                    when (destination) {
                        StudioDestination.Sampler -> StudioSamplerHome(
                            brand = brand,
                            mode = selectedMode,
                            selectBrand = { brand = it },
                            selectMode = { modeOverride = it },
                            openCatalogue = { destination = StudioDestination.Catalogue },
                        )
                        StudioDestination.Catalogue -> ComponentCatalogueScreen(
                            brand = brand,
                            mode = selectedMode,
                            selectBrand = { brand = it },
                            selectMode = { modeOverride = it },
                            back = { destination = StudioDestination.Sampler },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSamplerHome(
    brand: MarketKitBrand,
    mode: PreviewMode,
    selectBrand: (MarketKitBrand) -> Unit,
    selectMode: (PreviewMode) -> Unit,
    openCatalogue: () -> Unit,
) {
    val spacing = MarketKitTheme.spacing
    Column(
        modifier = Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth)
            .fillMaxWidth().verticalScroll(rememberScrollState()).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            MkBadge("v${MarketKitDesignSystem.version}", tone = MkBadgeTone.Neutral)
            Text(
                "MarketKit Studio",
                style = MarketKitTheme.typography.displaySmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                "Preview the shared components in each storefront theme.",
                color = MarketKitTheme.colors.muted,
                style = MarketKitTheme.typography.bodyLarge,
            )
        }
        MkButton(
            "Browse components",
            openCatalogue,
            variant = MkButtonVariant.Secondary,
            leadingIcon = { MkIcon(MkGlyph.Grid) },
            trailingIcon = { MkIcon(MkGlyph.Forward) },
        )
        StudioThemeControls(brand, mode, selectBrand, selectMode)
        HorizontalDivider(color = MarketKitTheme.colors.border)
        ComponentSampler(brand, mode)
    }
}
