package dev.marketkit.studio.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class ComponentCatalogueTest {
    @Test
    fun searchMatchesNamesAndUseCasesIgnoringCaseAndWhitespace() {
        assertEquals(listOf(CatalogueComponent.MkQuantityStepper), searchComponents("  Basket   COUNT ", null))
        assertEquals(listOf(CatalogueComponent.MkFilterChip), searchComponents("mkfilterchip", null))
        assertEquals(emptyList<CatalogueComponent>(), searchComponents("impossible query", null))
    }

    @Test
    fun categoryAndQueryCombine() {
        assertEquals(CatalogueComponent.entries, searchComponents("", null))
        assertEquals(
            listOf(CatalogueComponent.MkCard, CatalogueComponent.MkBadge, CatalogueComponent.MkIcon),
            searchComponents("", ComponentCategory.Content),
        )
        assertEquals(emptyList<CatalogueComponent>(), searchComponents("basket count", ComponentCategory.Actions))
    }
}
