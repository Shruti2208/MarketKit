package dev.marketkit.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.MarketKitBrand

internal enum class PreviewMode { Light, Dark }

@Composable
internal fun StudioScreen(
    initialBrand: MarketKitBrand = MarketKitBrand.Bloom,
    initialMode: PreviewMode? = null,
    updateSystemBars: @Composable (Boolean) -> Unit = {},
) {
    var brand by rememberSaveable { mutableStateOf(initialBrand) }
    var modeOverride by rememberSaveable { mutableStateOf(initialMode) }
    val systemDark = isSystemInDarkTheme()

    val selectedMode = modeOverride ?: if (systemDark) PreviewMode.Dark else PreviewMode.Light
    val dark = selectedMode == PreviewMode.Dark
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
                val spacing = MarketKitTheme.spacing
                Column(
                    modifier = Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth)
                        .fillMaxWidth().verticalScroll(rememberScrollState()).padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.lg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        MkBadge("v${BuildConfig.VERSION_NAME}", tone = MkBadgeTone.Neutral)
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
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                        PreviewChoices("Brand", MarketKitBrand.entries, brand, { it.name }) { brand = it }
                        PreviewChoices("Appearance", PreviewMode.entries, selectedMode, { it.name }) {
                            modeOverride = it
                        }
                    }
                    HorizontalDivider(color = MarketKitTheme.colors.border)
                    ComponentSampler(brand, selectedMode)
                }
            }
        }
    }
}

@Composable
private fun <T> PreviewChoices(label: String, options: List<T>, current: T, name: (T) -> String, onSelect: (T) -> Unit) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(label, style = MarketKitTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            options.forEach { option ->
                val selected = option == current
                val shape = MarketKitTheme.shapes.control
                Surface(
                    shape = shape,
                    border = if (selected) null else BorderStroke(MarketKitTheme.sizing.stroke, colors.controlOutline),
                    color = if (selected) colors.action else colors.surface,
                    contentColor = if (selected) colors.onAction else colors.text,
                ) {
                    Box(
                        Modifier.selectable(selected, role = Role.RadioButton, onClick = { onSelect(option) })
                            .sizeIn(minWidth = MarketKitTheme.sizing.touchTarget, minHeight = MarketKitTheme.sizing.touchTarget)
                            .padding(horizontal = spacing.md, vertical = spacing.xs),
                        contentAlignment = Alignment.Center,
                    ) { Text(name(option), style = MarketKitTheme.typography.labelLarge) }
                }
            }
        }
    }
}

@Preview(name = "Studio", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun StudioPreview(@PreviewParameter(StudioPreviewThemes::class) theme: StudioPreviewTheme) {
    StudioScreen(initialBrand = theme.brand, initialMode = theme.mode)
}

internal data class StudioPreviewTheme(val brand: MarketKitBrand, val mode: PreviewMode)

internal class StudioPreviewThemes : PreviewParameterProvider<StudioPreviewTheme> {
    override val values = MarketKitBrand.entries.asSequence().flatMap { brand ->
        PreviewMode.entries.asSequence().map { mode -> StudioPreviewTheme(brand, mode) }
    }

    override fun getDisplayName(index: Int): String =
        values.elementAt(index).let { "${it.brand.name} · ${it.mode.name}" }
}
