package dev.marketkit.studio.catalogue

import dev.marketkit.components.MkGlyph

internal enum class ComponentCategory { Actions, Inputs, Content }

internal enum class CatalogueComponent(
    val category: ComponentCategory,
    val glyph: MkGlyph,
    val description: String,
    val usage: String,
    val parameters: String,
    keywords: String,
) {
    MkButton(
        ComponentCategory.Actions,
        MkGlyph.Forward,
        "Text buttons for primary, secondary and tertiary actions.",
        "Use a short verb that says what happens next. Set loading when an action is already in progress.",
        "text, onClick, modifier, variant, size, enabled, loading, loadingDescription, leadingIcon, trailingIcon",
        "submit save disabled loading CTA",
    ),
    MkIconButton(
        ComponentCategory.Actions,
        MkGlyph.Heart,
        "A compact action with a labelled touch target.",
        "Describe what the action does in label, such as Save item.",
        "glyph, label, onClick, modifier, enabled",
        "favourite toolbar action",
    ),
    MkTextField(
        ComponentCategory.Inputs,
        MkGlyph.Info,
        "A labelled text input with inline error support.",
        "Keep the value in the calling screen and use error to explain how to fix invalid input.",
        "value, onValueChange, label, modifier, error, enabled, singleLine, keyboardOptions, leadingIcon",
        "form email validation editable",
    ),
    MkFilterChip(
        ComponentCategory.Inputs,
        MkGlyph.Filter,
        "A compact, selectable filter.",
        "Use a short label for the filter and keep its selection in the calling screen.",
        "label, selected, onClick, modifier",
        "pill selection category refine",
    ),
    MkQuantityStepper(
        ComponentCategory.Inputs,
        MkGlyph.Plus,
        "Increment or decrement a number within a range.",
        "Set a range that matches the allowed quantities and use item-specific labels in a list.",
        "value, onValueChange, modifier, range, enabled, decreaseLabel, increaseLabel, quantityLabel",
        "number increment decrement count basket quantity",
    ),
    MkSearchEntry(
        ComponentCategory.Actions,
        MkGlyph.Search,
        "A labelled shortcut into a dedicated search screen.",
        "Open the search destination from onClick. Use MkTextField on the destination to edit the query.",
        "label, onClick, modifier",
        "search query affordance",
    ),
    MkCard(
        ComponentCategory.Content,
        MkGlyph.Grid,
        "A themed surface that groups related content.",
        "Use onClick when the whole card performs one action. The content slot supports any layout.",
        "modifier, tone, outlined, onClick, content",
        "container panel tile surface grouping",
    ),
    MkBadge(
        ComponentCategory.Content,
        MkGlyph.Check,
        "A short label for status or a count.",
        "Use text to communicate the status so the colour reinforces the meaning.",
        "text, modifier, tone",
        "label status success error neutral accent",
    ),
    MkIcon(
        ComponentCategory.Content,
        MkGlyph.Info,
        "A themed MarketKit glyph.",
        "Supply a description for a meaningful standalone icon. Leave it empty when adjacent text explains the icon.",
        "glyph, modifier, description, tint",
        "decorative graphic symbol",
    ),
    ;

    private val searchText = "$name ${category.name} $description $keywords"

    fun matches(words: List<String>): Boolean = words.all { searchText.contains(it, ignoreCase = true) }
}

private val WordBoundary = Regex("\\s+")

internal fun searchComponents(query: String, category: ComponentCategory?): List<CatalogueComponent> {
    val words = query.trim().split(WordBoundary).filter(String::isNotEmpty)
    return CatalogueComponent.entries.filter { component ->
        (category == null || component.category == category) && component.matches(words)
    }
}
