package dev.marketkit.store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.marketkit.foundation.MarketKitTheme

/** Launchable app target for verifying the Store integration before its Home milestone. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarketKitTheme {
                Surface(color = MarketKitTheme.colors.background, contentColor = MarketKitTheme.colors.text) {
                    Box(
                        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(MarketKitTheme.spacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("MarketKit Store", style = MarketKitTheme.typography.displaySmall)
                    }
                }
            }
        }
    }
}
