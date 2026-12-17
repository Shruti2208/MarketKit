package dev.marketkit.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

internal class MaterialComponentDetector : Detector(), SourceCodeScanner {
    override fun getApplicableMethodNames() = replacements.keys.toList()

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val origin = method.containingClass?.qualifiedName?.substringBeforeLast('.')
        if (origin != "androidx.compose.material" && origin != "androidx.compose.material3") return

        // Use the resolved method name so aliases still point to the right shared component.
        val replacement = replacements[method.name] ?: return
        context.report(
            replacement.issue,
            node,
            context.getNameLocation(node),
            replacement.message,
        )
    }

    private data class Replacement(val issue: Issue, val message: String)

    companion object {
        val BUTTON = storeIssue(
            id = "StoreMaterialButton",
            summary = "Use MkButton for Store buttons",
            explanation = "The Store uses MkButton so buttons follow the active brand’s colours, " +
                "shapes and sizing. Use the shared dev.marketkit.components.MkButton API.",
        )

        val OUTLINED_TEXT_FIELD = storeIssue(
            id = "StoreMaterialOutlinedTextField",
            summary = "Use MkTextField for Store inputs",
            explanation = "The Store uses MkTextField for outlined inputs so colours, shapes, labels " +
                "and error messages are consistent. Use the shared dev.marketkit.components.MkTextField API.",
        )

        private val replacements = mapOf(
            "Button" to Replacement(BUTTON, "Use MkButton from dev.marketkit.components for Store buttons."),
            "OutlinedTextField" to Replacement(
                OUTLINED_TEXT_FIELD,
                "Use MkTextField from dev.marketkit.components for Store inputs.",
            ),
        )

        private fun storeIssue(id: String, summary: String, explanation: String) = Issue.create(
            id = id,
            briefDescription = summary,
            explanation = explanation,
            category = Category.CORRECTNESS,
            priority = 5,
            severity = Severity.WARNING,
            implementation = Implementation(MaterialComponentDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
