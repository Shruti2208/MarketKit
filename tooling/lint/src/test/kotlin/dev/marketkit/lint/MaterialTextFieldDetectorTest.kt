package dev.marketkit.lint

import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

class MaterialTextFieldDetectorTest {
    @Test
    fun reportsMaterialOutlinedFieldsIncludingAliasesAndQualifiedCalls() {
        lint()
            .allowMissingSdk()
            .issues(MaterialComponentDetector.OUTLINED_TEXT_FIELD)
            .files(
                kotlin("package androidx.compose.material\nfun OutlinedTextField(value: String) = Unit")
                    .to("src/androidx/compose/material/TextField.kt"),
                kotlin("package androidx.compose.material3\nfun OutlinedTextField(value: String) = Unit")
                    .to("src/androidx/compose/material3/TextField.kt"),
                kotlin(
                    """
                    package dev.marketkit.store
                    import androidx.compose.material.OutlinedTextField
                    import androidx.compose.material3.OutlinedTextField as MaterialField

                    fun Example() {
                        OutlinedTextField(value = "")
                        MaterialField(value = "")
                        androidx.compose.material3.OutlinedTextField(value = "")
                    }
                    """.trimIndent(),
                ).to("src/dev/marketkit/store/Example.kt"),
            )
            .run()
            .expectWarningCount(3)
            .expectContains("Use MkTextField from dev.marketkit.components for Store inputs. [StoreMaterialOutlinedTextField]")
    }

    @Test
    fun allowsSharedAndUnrelatedFields() {
        lint()
            .allowMissingSdk()
            .issues(MaterialComponentDetector.OUTLINED_TEXT_FIELD)
            .files(
                kotlin("package dev.marketkit.components\nfun MkTextField(value: String) = Unit")
                    .to("src/dev/marketkit/components/MkTextField.kt"),
                kotlin(
                    """
                    package dev.marketkit.store
                    import dev.marketkit.components.MkTextField

                    fun OutlinedTextField() = Unit

                    fun Example() {
                        OutlinedTextField()
                        MkTextField(value = "")
                    }
                    """.trimIndent(),
                ).to("src/dev/marketkit/store/Example.kt"),
            )
            .run()
            .expectClean()
    }
}
