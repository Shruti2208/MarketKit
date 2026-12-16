package dev.marketkit.studio.ui

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.studio.MainActivity
import java.io.File
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudioTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun allBrandsAndAppearancesShowTheSharedSampler() {
        for (brand in listOf("Bloom", "Mono", "Volt")) {
            compose.onNodeWithText(brand).performScrollTo().performClick().assertIsSelected()
            for (mode in listOf("Light", "Dark")) {
                compose.onNodeWithText(mode).performScrollTo().performClick().assertIsSelected()
                compose.onNodeWithText("$brand · $mode").performScrollTo().assertIsDisplayed()
                compose.onNodeWithText("Ready to preview").assertExists()
                compose.onNodeWithText("Apply label").assertExists()
                captureIfRequested(brand, mode)
            }
        }
    }

    @Test
    fun formExposesErrorAppliesTheBadgeAndResets() {
        compose.onNodeWithText("Apply label").performScrollTo().performClick()
        compose.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a preview label."),
        ).assertExists()
        val field = compose.onNode(hasSetTextAction()).performScrollTo()
        field.performTextInput("Sample")
        field.performImeAction()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.runOnUiThread {
                val insets = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
                insets?.isVisible(WindowInsetsCompat.Type.ime()) == false
            }
        }
        compose.onNodeWithText("Apply label").performScrollTo().performClick()
        compose.onNodeWithText("Applied: Sample").assertExists()
        compose.onNodeWithText("Unavailable").assertIsNotEnabled()
        compose.onNodeWithText("Reset").performScrollTo().performClick()
        compose.onNodeWithText("Ready to preview").assertExists()
    }

    @Test
    fun loadingButtonIsDisabledAndAnnouncesItsState() {
        val button = compose.onNodeWithText("Try loading").performScrollTo()
        compose.mainClock.autoAdvance = false
        button.performClick()
        compose.mainClock.advanceTimeByFrame()
        button.assertIsNotEnabled()
        button.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
        compose.mainClock.autoAdvance = true
    }

    private fun captureIfRequested(brand: String, mode: String) {
        if (InstrumentationRegistry.getArguments().getString("captureStudio") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "studio-screenshots")
        directory.mkdirs()
        val filename = "$brand-$mode.png".lowercase(Locale.ROOT)
        val screenshot = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        try {
            File(directory, filename).outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
