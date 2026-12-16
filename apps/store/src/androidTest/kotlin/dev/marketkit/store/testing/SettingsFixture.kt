package dev.marketkit.store.testing

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

internal fun ComposeTestRule.openStoreSettings() {
    onNode(hasText("Settings") and hasClickAction()).performClick()
}

internal fun ComposeTestRule.chooseStoreAppearance(mode: String) {
    openStoreSettings()
    onNodeWithText(mode).performScrollTo().performClick().assertIsSelected()
    onNodeWithContentDescription("Back from settings").performClick()
}
