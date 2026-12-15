package n7.glyph.ui.support

import n7.glyph.ui.matrix.GlyphMatrixSpec
import n7.glyph.ui.toy.ToyEngine

/** The purchase as a toy sees it, see [Supporter.state]. */
public interface SupporterState {
    /** The player bought Supporter. */
    public val owned: Boolean
}

/**
 * The toy as it is. Until 0.6.0 it opened with a cup of coffee and sparkles for supporters (removed, owner 15.12.2026); kept
 * so that the apps that wrap their toy still build.
 */
@Deprecated("The cup and the sparkles are gone: use the toy itself.", ReplaceWith("toy"))
public class SupporterToy(toy: ToyEngine, @Suppress("UNUSED_PARAMETER") state: SupporterState) : ToyEngine by toy

/** An opening of no length, for the same reason as [SupporterToy]. */
@Deprecated("The cup and the sparkles are gone: start the toy at once.")
public class SupporterIntro(@Suppress("UNUSED_PARAMETER") state: SupporterState) {
    public val durationMs: Long = 0L

    public fun frame(@Suppress("UNUSED_PARAMETER") timeMs: Long, under: IntArray = IntArray(GlyphMatrixSpec.SIZE * GlyphMatrixSpec.SIZE)): IntArray = under.copyOf()
}
