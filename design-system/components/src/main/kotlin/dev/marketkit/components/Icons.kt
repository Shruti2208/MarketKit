package dev.marketkit.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import dev.marketkit.foundation.MarketKitTheme

enum class MkGlyph(internal val data: String, internal val directional: Boolean = false) {
    Home("M3,10 L12,3 L21,10 V20 H15 V14 H9 V20 H3 Z"),
    Grid("M3,3 H10 V10 H3 Z M14,3 H21 V10 H14 Z M3,14 H10 V21 H3 Z M14,14 H21 V21 H14 Z"),
    Bag("M4,9 H20 L18.5,21 H5.5 Z M8,10 V7 A4,4 0 0,1 16,7 V10"),
    Settings("M10,3 H14 L14.5,6 L17,7 L19.5,6 L21,9 L19,11 V13 L21,15 L19.5,18 L17,17 L14.5,18 L14,21 H10 L9.5,18 L7,17 L4.5,18 L3,15 L5,13 V11 L3,9 L4.5,6 L7,7 L9.5,6 Z M15,12 A3,3 0 1,1 9,12 A3,3 0 1,1 15,12"),
    Profile("M4,21 V19 A8,8 0 0,1 20,19 V21 M16,7 A4,4 0 1,1 8,7 A4,4 0 1,1 16,7"),
    Search("M16,10 A6,6 0 1,1 4,10 A6,6 0 1,1 16,10 M15,15 L21,21"),
    Back("M20,12 H4 M11,5 L4,12 L11,19", true),
    Forward("M4,12 H20 M13,5 L20,12 L13,19", true),
    Chevron("M6,9 L12,15 L18,9"),
    Plus("M5,12 H19 M12,5 V19"),
    Minus("M5,12 H19"),
    Heart("M12,20 L4,12 A4.5,4.5 0 0,1 11,6 L12,7 L13,6 A4.5,4.5 0 0,1 20,12 Z"),
    HeartFilled("M12,20 L4,12 A4.5,4.5 0 0,1 11,6 L12,7 L13,6 A4.5,4.5 0 0,1 20,12 Z"),
    Delivery("M2,5 H15 V17 H2 Z M15,9 H19 L22,13 V17 H15 M8,18 A2,2 0 1,1 4,18 A2,2 0 1,1 8,18 M20,18 A2,2 0 1,1 16,18 A2,2 0 1,1 20,18"),
    Close("M6,6 L18,18 M18,6 L6,18"),
    Check("M4,12 L9,17 L20,6"),
    Sort("M4,7 H20 M8,12 H16 M11,17 H13"),
    Filter("M3,6 H10 M14,6 H21 M10,4 V8 M14,4 V8 M3,12 H15 M19,12 H21 M15,10 V14 M19,10 V14 M3,18 H7 M11,18 H21 M7,16 V20 M11,16 V20"),
    Share("M7,12 L17,6 M7,12 L17,18 M8,12 A3,3 0 1,1 2,12 A3,3 0 1,1 8,12 M22,5 A3,3 0 1,1 16,5 A3,3 0 1,1 22,5 M22,19 A3,3 0 1,1 16,19 A3,3 0 1,1 22,19"),
    More("M12,4 A1,1 0 1,1 12,6 A1,1 0 1,1 12,4 M12,11 A1,1 0 1,1 12,13 A1,1 0 1,1 12,11 M12,18 A1,1 0 1,1 12,20 A1,1 0 1,1 12,18"),
    Info("M21,12 A9,9 0 1,1 3,12 A9,9 0 1,1 21,12 M12,11 V16 M12,8 V8.1"),
    Lock("M5,10 H19 V21 H5 Z M8,10 V7 A4,4 0 0,1 16,7 V10 M12,14 V17"),
}

/** Draws a MarketKit glyph. Provide [description] when the graphic itself is meaningful. */
@Composable
fun MkIcon(glyph: MkGlyph, modifier: Modifier = Modifier, description: String? = null, tint: Color = LocalContentColor.current) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.data).toPath() }
    val mirror = glyph.directional && LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(
        modifier.size(MarketKitTheme.sizing.icon).then(
            if (description == null) Modifier else Modifier.semantics { contentDescription = description },
        ),
    ) {
        val horizontal = size.width / 24f
        scale(scaleX = horizontal, scaleY = size.height / 24f, pivot = Offset.Zero) {
            val drawGlyph: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
                if (glyph == MkGlyph.HeartFilled) drawPath(path, tint)
                drawPath(path, tint, style = Stroke(width = 1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            if (mirror) translate(left = 24f) { scale(-1f, 1f, Offset.Zero, drawGlyph) }
            else drawGlyph()
        }
    }
}

/** Provides a minimum-target icon action with a caller-supplied, localisable [label]. */
@Composable
fun MkIconButton(
    glyph: MkGlyph,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(MarketKitTheme.sizing.touchTarget).semantics { contentDescription = label },
        enabled = enabled,
    ) { MkIcon(glyph) }
}
