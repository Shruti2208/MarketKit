package dev.marketkit.lint

import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

class MaterialButtonDetectorTest {
    @Test
    fun reportsMaterialButtonsIncludingAliasesAndQualifiedCalls() {
        lint()
            .allowMissingSdk()
            .issues(MaterialComponentDetector.BUTTON)
            .files(
                material3Button,
                kotlin("package androidx.compose.material\nfun Button(onClick: () -> Unit) = Unit")
                    .to("src/androidx/compose/material/Button.kt"),
                kotlin(
                    """
                    package dev.marketkit.store
                    import androidx.compose.material.Button
                    import androidx.compose.material3.Button as MaterialButton

                    fun Example() {
                        Button(onClick = {})
                        MaterialButton(onClick = {})
                        androidx.compose.material3.Button(onClick = {})
                    }
                    """.trimIndent(),
                ).to("src/dev/marketkit/store/Example.kt"),
            )
            .run()
            .expectWarningCount(3)
            .expectContains("Use MkButton from dev.marketkit.components for Store buttons. [StoreMaterialButton]")
    }

    @Test
    fun allowsSharedAndUnrelatedButtons() {
        lint()
            .allowMissingSdk()
            .issues(MaterialComponentDetector.BUTTON)
            .files(
                kotlin("package dev.marketkit.components\nfun MkButton(onClick: () -> Unit) = Unit")
                    .to("src/dev/marketkit/components/MkButton.kt"),
                kotlin(
                    """
                    package dev.marketkit.store
                    import dev.marketkit.components.MkButton

                    fun Button() = Unit

                    fun Example() {
                        Button()
                        MkButton(onClick = {})
                    }
                    """.trimIndent(),
                ).to("src/dev/marketkit/store/Example.kt"),
            )
            .run()
            .expectClean()
    }

    private val material3Button = kotlin("package androidx.compose.material3\nfun Button(onClick: () -> Unit) = Unit")
        .to("src/androidx/compose/material3/Button.kt")
}
