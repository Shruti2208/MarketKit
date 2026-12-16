package dev.marketkit.store.testing

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput

internal fun ComposeTestRule.enterCheckoutField(label: String, value: String) {
    onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextInput(value)
}

internal fun ComposeTestRule.fillSampleCheckout() {
    enterCheckoutField("Full name", "Alex Taylor")
    enterCheckoutField("Email address", "alex@example.test")
    enterCheckoutField("Street address", "10 Sample Street")
    enterCheckoutField("Town or city", "London")
    enterCheckoutField("Postcode", "SW1A 1AA")
    onNode(hasText("Postcode") and hasSetTextAction()).performImeAction()
}
