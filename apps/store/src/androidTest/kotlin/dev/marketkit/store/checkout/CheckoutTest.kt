package dev.marketkit.store.checkout

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.store.MainActivity
import dev.marketkit.store.testing.clearSessionBaskets
import java.io.File
import java.util.Locale
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CheckoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun validatesDetailsAndPlacesADemoOrderForOnlyTheActiveBrand() {
        chooseBrand("Mono")
        addFromHome("Essential cotton tee")
        chooseBrand("Bloom")
        addFromHome("Organic avocados")
        openCheckout(1)

        compose.onNodeWithText("Place demo order").performClick()
        compose.onNodeWithText("Check your details").assertExists()
        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your full name.")).assertExists()

        enter("Full name", "Alex Taylor")
        enter("Email address", "alex@example.test")
        enter("Street address", "10 Sample Street")
        enter("Town or city", "London")
        enter("Postcode", "SW1A 1AA")
        compose.onNode(hasText("Postcode") and hasSetTextAction()).performImeAction()
        compose.onNodeWithText("Express · £6.50").performScrollTo().performClick().assertIsSelected()
        compose.onNode(hasText("Order total") and hasText("£10.00")).assertExists()
        compose.onNodeWithText("1 × Organic avocados").assertExists()
        compose.onNodeWithText("Place demo order").performClick()
        compose.onNodeWithText("Demo order placed").assertExists()
        compose.onNodeWithText("Order reference MK-", substring = true).assertExists()
        compose.onNodeWithText("Express delivery · £10.00").assertExists()
        compose.onNodeWithText("Place demo order").assertDoesNotExist()
        compose.onNodeWithText("Continue shopping").performClick()
        compose.onNodeWithContentDescription("Basket, 0 items").assertExists()
        chooseBrand("Mono")
        compose.onNodeWithContentDescription("Basket, 1 item").assertExists()
    }

    @Test
    fun goingBackKeepsTheBasket() {
        chooseBrand("Volt")
        addFromHome("Wireless headphones")
        openCheckout(1)
        enter("Full name", "Alex Taylor")
        compose.onNodeWithContentDescription("Back from checkout").performClick()
        compose.onNodeWithText("Your basket").assertExists()
        compose.onNodeWithContentDescription("Quantity for Wireless headphones: 1").assertExists()
        compose.onNodeWithText("Checkout").performClick()
        compose.onNode(hasText("Full name") and hasSetTextAction()).assertExists()
        compose.onNodeWithText("Alex Taylor").assertDoesNotExist()
    }

    @Test
    fun checkoutFollowsAllThreeBrandsInBothAppearances() {
        try {
            for ((brand, product) in listOf("Bloom" to "Organic avocados", "Mono" to "Essential cotton tee", "Volt" to "Wireless headphones")) {
                chooseBrand(brand)
                addFromHome(product)
                for (appearance in listOf("Light", "Dark")) {
                    chooseAppearance(appearance)
                    openCheckout(1)
                    compose.onNodeWithText("Simulated payment").assertExists()
                    captureIfRequested(brand, appearance)
                    compose.onNodeWithContentDescription("Back from checkout").performClick()
                    compose.onNodeWithContentDescription("Back from basket").performClick()
                }
            }
        } finally {
            returnFrom("Back from checkout")
            returnFrom("Back from basket")
            chooseAppearance("System")
        }
    }

    private fun enter(label: String, value: String) {
        compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextInput(value)
    }

    private fun chooseBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun chooseAppearance(mode: String) {
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText(mode).performClick()
    }

    private fun addFromHome(product: String) {
        compose.onNodeWithContentDescription("Add $product to basket").performScrollTo().performClick()
    }

    private fun openCheckout(count: Int) {
        val label = if (count == 1) "Basket, 1 item" else "Basket, $count items"
        compose.onNodeWithContentDescription(label).performScrollTo().performClick()
        compose.onNode(hasText("Checkout") and hasClickAction()).performClick()
    }

    private fun returnFrom(label: String) {
        if (compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithContentDescription(label).performClick()
        }
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureCheckout") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "checkout-screenshots")
        directory.mkdirs()
        val automation = instrumentation.uiAutomation
        automation.waitForIdle(700, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            File(directory, "$brand-$appearance.png".lowercase(Locale.ROOT)).outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
