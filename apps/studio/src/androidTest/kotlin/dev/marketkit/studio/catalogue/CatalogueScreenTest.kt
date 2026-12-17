package dev.marketkit.studio.catalogue

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.studio.MainActivity
import java.io.File
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogueScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchAndFiltersFindAComponentWithAWorkingDemo() {
        openCatalogue()
        compose.onNodeWithText("9 components").assertExists()
        val search = compose.onNode(hasText("Search components") and hasSetTextAction())
        search.performTextInput("basket count")
        search.performImeAction()
        compose.onNodeWithText("1 component").assertExists()
        compose.onNodeWithText("MkQuantityStepper").performClick()
        compose.onNodeWithContentDescription("Decrease quantity").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Increase quantity").performClick()
        compose.onNodeWithContentDescription("Quantity: 2").assertExists()
        compose.onNodeWithText("API parameters").assertExists()
        compose.onNodeWithText("Actions").performClick().assertIsSelected()
        compose.onNodeWithText("No matching components").assertExists()
        compose.onNodeWithText("Reset filters").performClick()
        compose.onNodeWithText("9 components").assertExists()
    }

    @Test
    fun returningToSamplerKeepsItsExistingState() {
        compose.onNode(hasText("Preview label") and hasSetTextAction()).performScrollTo().performTextInput("Sample")
        compose.onNode(hasText("Preview label") and hasSetTextAction()).performImeAction()
        compose.onNodeWithText("Apply label").performScrollTo().performClick()
        compose.onNodeWithText("Applied: Sample").assertExists()
        openCatalogue()
        compose.onNodeWithContentDescription("Back from component catalogue").performClick()
        compose.onNodeWithText("Applied: Sample").assertExists()
    }

    @Test
    fun catalogueAppliesAllBrandAndAppearanceCombinations() {
        openCatalogue()
        for (brand in listOf("Bloom", "Mono", "Volt")) {
            for (mode in listOf("Light", "Dark")) {
                compose.onNodeWithContentDescription("Catalogue theme").performClick()
                compose.onNodeWithText(brand).performScrollTo().performClick().assertIsSelected()
                compose.onNodeWithText(mode).performScrollTo().performClick().assertIsSelected()
                compose.onNodeWithText("Done").performClick()
                compose.onNodeWithText("$brand · $mode").assertExists()
                compose.onNodeWithText("MkButton").assertExists()
                captureIfRequested(brand, mode)
            }
        }
    }

    private fun openCatalogue() {
        compose.onNodeWithText("Browse components").performScrollTo().performClick()
        compose.onNodeWithText("Component catalogue").assertExists()
    }

    private fun captureIfRequested(brand: String, mode: String) {
        if (InstrumentationRegistry.getArguments().getString("captureComponentCatalogue") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val folder = File(instrumentation.targetContext.filesDir, "component-catalogue-screenshots")
        folder.mkdirs()
        val automation = instrumentation.uiAutomation
        automation.waitForIdle(700, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            File(folder, "$brand-$mode.png".lowercase(Locale.ROOT)).outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
