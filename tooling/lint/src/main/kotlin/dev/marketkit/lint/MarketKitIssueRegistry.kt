package dev.marketkit.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

class MarketKitIssueRegistry : IssueRegistry() {
    override val api = CURRENT_API
    override val minApi = CURRENT_API
    override val issues = listOf(
        MaterialComponentDetector.BUTTON,
        MaterialComponentDetector.OUTLINED_TEXT_FIELD,
    )
    override val vendor = Vendor(
        vendorName = "MarketKit",
        identifier = "dev.marketkit",
        feedbackUrl = "https://github.com/Shruti2208/MarketKit/issues",
    )
}
