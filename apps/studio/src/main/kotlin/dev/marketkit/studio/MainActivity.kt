package dev.marketkit.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Studio { dark ->
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
            }
        }
    }
}

private enum class PreviewMode { Light, Dark }

@Composable
private fun Studio(updateSystemBars: @Composable (Boolean) -> Unit = {}) {
    var brand by rememberSaveable { mutableStateOf(MarketKitBrand.Bloom) }
    var modeOverride by rememberSaveable { mutableStateOf<PreviewMode?>(null) }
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

@Composable
private fun ComponentSampler(brand: MarketKitBrand, mode: PreviewMode) {
    var input by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val spacing = MarketKitTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            "Component preview",
            style = MarketKitTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        MkCard(outlined = true, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text("${brand.name} · ${mode.name}", style = MarketKitTheme.typography.headlineMedium)
                MkBadge(result?.let { "Applied: $it" } ?: "Ready to preview", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                MkTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        showError = false
                    },
                    label = "Preview label",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                    error = if (showError) "Enter a preview label." else null,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    MkButton(
                        text = "Apply label",
                        onClick = {
                            val label = input.trim()
                            showError = label.isEmpty()
                            if (!showError) result = label
                        },
                        size = MkButtonSize.Small,
                        leadingIcon = { MkIcon(MkGlyph.Check, Modifier.sizeIn(maxWidth = MarketKitTheme.sizing.smallIcon, maxHeight = MarketKitTheme.sizing.smallIcon)) },
                    )
                    MkButton(
                        text = "Reset",
                        onClick = {
                            input = ""
                            result = null
                            showError = false
                        },
                        variant = MkButtonVariant.Secondary,
                        size = MkButtonSize.Small,
                    )
                }
            }
        }
        MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text("Button states", style = MarketKitTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    MkButton(
                        text = "Try loading",
                        onClick = {
                            loading = true
                            scope.launch {
                                try {
                                    delay(1_200)
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        variant = MkButtonVariant.Tertiary,
                        size = MkButtonSize.Small,
                        loading = loading,
                    )
                    MkButton("Unavailable", {}, size = MkButtonSize.Small, enabled = false)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudioPreview() = Studio()
