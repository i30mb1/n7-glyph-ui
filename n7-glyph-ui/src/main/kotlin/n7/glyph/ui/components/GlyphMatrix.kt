package n7.glyph.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.ceil
import kotlin.math.max
import n7.glyph.ui.matrix.Cell
import n7.glyph.ui.matrix.GlyphMatrixSpec
import n7.glyph.ui.theme.N7Colors

/**
 * The Phone (3) Glyph Matrix: 25x25 LEDs in the device's round outline, unlit cells visible.
 *
 * Cheap enough to redraw every frame of a running toy: the glass and the unlit LEDs are drawn once per size into a
 * picture, then each frame draws only the lit LEDs over it, with colours from a ready ramp, in a layer of its own.
 *
 * @param cells lit LEDs; level 0..1 runs from an unlit LED to full white.
 * @param signal cells drawn in [N7Colors.Signal]. Icons and brand art only: the real LEDs are white.
 * @param lens draw the dark glass disc and rim behind the LEDs.
 * @param glow soft halo around lit LEDs.
 */
@Composable
public fun GlyphMatrix(
    cells: List<Cell>,
    modifier: Modifier = Modifier,
    signal: List<Cell> = emptyList(),
    lens: Boolean = true,
    glow: Boolean = true,
    contentDescription: String? = null,
) {
    // Read only while drawing: a new frame redraws the lit LEDs and builds nothing again.
    val lit = rememberUpdatedState(remember(cells) { levels(cells) })
    val red = remember(signal) { BooleanArray(N).also { a -> signal.forEach { c -> indexOf(c)?.let { a[it] = true } } } }
    val draw: CacheDrawScope.() -> DrawResult = remember(red, lens, glow) {
        {
            val span = if (lens) 28.2f else 25f
            val unit = size.minDimension / span
            val pad = if (lens) 1.6f * unit else 0f
            val origin = Offset((size.width - size.minDimension) / 2f + pad, (size.height - size.minDimension) / 2f + pad)
            fun center(x: Int, y: Int) = origin + Offset((x + 0.5f) * unit, (y + 0.5f) * unit)
            val r = 0.38f * unit

            // the glass and every LED unlit, once for this size
            val back = ImageBitmap(max(1, ceil(size.width).toInt()), max(1, ceil(size.height).toInt()))
            CanvasDrawScope().draw(this, layoutDirection, Canvas(back), Size(back.width.toFloat(), back.height.toFloat())) {
                if (lens) {
                    val c = origin + Offset(12.5f * unit, 12.5f * unit)
                    drawCircle(N7Colors.Lens, radius = 13.85f * unit, center = c)
                    drawCircle(N7Colors.LensRim, radius = 13.85f * unit, center = c, style = Stroke(width = 0.22f * unit))
                }
                for (y in 0 until GlyphMatrixSpec.SIZE) for (x in GlyphMatrixSpec.rowRange(y)) drawCircle(N7Colors.LedOff, r, center(x, y))
            }

            onDrawBehind {
                drawImage(back)
                val levels = lit.value
                for (y in 0 until GlyphMatrixSpec.SIZE) {
                    for (x in GlyphMatrixSpec.rowRange(y)) {
                        val i = y * GlyphMatrixSpec.SIZE + x
                        val p = center(x, y)
                        if (red[i]) {
                            drawCircle(N7Colors.Signal, r, p)
                            continue
                        }
                        val level = levels[i]
                        if (level < 0f) continue
                        if (glow) drawCircle(N7Colors.LedOn.copy(alpha = 0.22f * level), r * 2.1f, p)
                        // From an unlit LED to full white, straight with the level: a dim LED next to a bright one
                        // must look as different here as it does on the phone.
                        drawCircle(LED_RAMP[(level.coerceIn(0f, 1f) * RAMP_STEPS + 0.5f).toInt()], r, p)
                    }
                }
            }
        }
    }
    val semantics = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    // its own layer: a new frame re-records the matrix alone, not the whole screen around it
    Spacer(modifier.then(semantics).graphicsLayer().drawWithCache(draw))
}

private const val N = GlyphMatrixSpec.SIZE * GlyphMatrixSpec.SIZE

/** Steps from an unlit LED to full white; the eye cannot tell two neighbouring ones apart. */
private const val RAMP_STEPS = 255

/** [lerp] in Oklab is far too slow for 625 LEDs a frame, so the colours are worked out once. */
private val LED_RAMP: Array<Color> = Array(RAMP_STEPS + 1) { lerp(N7Colors.LedOff, N7Colors.LedOn, it / RAMP_STEPS.toFloat()) }

private fun indexOf(c: Cell): Int? =
    if (c.x in 0 until GlyphMatrixSpec.SIZE && c.y in 0 until GlyphMatrixSpec.SIZE) c.y * GlyphMatrixSpec.SIZE + c.x else null

/** Level by index y * SIZE + x, -1 where nothing is lit; of two cells on one LED the later wins. */
private fun levels(cells: List<Cell>): FloatArray {
    val a = FloatArray(N) { -1f }
    for (c in cells) indexOf(c)?.let { a[it] = c.level }
    return a
}
