package io.nekohasekai.sagernet.ui.noctwade

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Where the figure is in a character sprite, as fractions of the sprite: the top of her head, her feet, and the
 * middle of her head across. Pack sprites differ a lot: a halo or a raised weapon above the head, a big tool beside
 * her, empty margins. Sizing by these numbers instead of the picture's box makes every character about the same
 * height on screen, and lets Home keep her face clear of the connect button.
 *
 * Found from the alpha only: starting at the chest on the body's axis, the opaque silhouette is followed upwards
 * near that axis until it ends; things above the head (a halo, a raised sword, a floating pet) are separated from
 * it by a gap or lie to the side, so they are not counted.
 */
internal data class CharacterFigure(val headX: Float, val headTop: Float, val feet: Float) {
    /** Head to feet, as a fraction of the sprite's height. */
    val span: Float
        get() = (feet - headTop).coerceIn(.3f, 1f)

    companion object {
        val WHOLE = CharacterFigure(.5f, 0f, 1f)

        private const val ROWS = 240
        private const val SOLID = 110

        fun of(sprite: Bitmap): CharacterFigure {
            if (sprite.width <= 0 || sprite.height <= 0) return WHOLE
            val h = ROWS
            val w = max(1, (sprite.width * ROWS.toFloat() / sprite.height).roundToInt())
            val small = if (sprite.width == w && sprite.height == h) sprite else Bitmap.createScaledBitmap(sprite, w, h, true)
            val pixels = IntArray(w * h)
            small.getPixels(pixels, 0, w, 0, 0, w, h)
            if (small !== sprite) small.recycle()
            return of(BooleanArray(w * h) { (pixels[it] ushr 24) > SOLID }, w, h)
        }

        /** [solid] is a [w] x [h] mask of opaque pixels, row by row. */
        fun of(solid: BooleanArray, w: Int, h: Int): CharacterFigure {
            fun at(x: Int, y: Int) = solid[y * w + x]
            var top = -1
            var bottom = -1
            for (y in 0 until h) {
                var any = false
                for (x in 0 until w) if (at(x, y)) {
                    any = true
                    break
                }
                if (any) {
                    if (top < 0) top = y
                    bottom = y
                }
            }
            if (top < 0) return WHOLE
            val tall = bottom - top + 1
            // The body's axis: the median column of the opaque pixels between the chest and the knees.
            val counts = IntArray(w)
            var total = 0
            for (y in top + (tall * .30f).toInt() until min(h, top + (tall * .62f).toInt())) for (x in 0 until w)
                if (at(x, y)) {
                    counts[x]++
                    total++
                }
            if (total == 0) return CharacterFigure(.5f, top / h.toFloat(), (bottom + 1) / h.toFloat())
            var axis = 0
            var seen = 0
            while (axis < w - 1 && seen + counts[axis] < total / 2) {
                seen += counts[axis]
                axis++
            }
            // Start on the chest, on the run of pixels that crosses the axis.
            var y = top + (tall * .32f).toInt()
            val reach = tall * .05f
            val start = runs(solid, w, y).filter { it.first <= axis + reach && it.second >= axis - reach }
            if (start.isEmpty()) return CharacterFigure(axis / w.toFloat(), top / h.toFloat(), (bottom + 1) / h.toFloat())
            var lo = start.minOf { it.first }.toFloat()
            var hi = start.maxOf { it.second }.toFloat()
            val narrowest = max(2f, tall * .02f)
            val halfHead = tall * .14f
            var head = y
            var headCentre = (lo + hi) / 2f
            while (y > top) {
                y--
                val next = runs(solid, w, y).filter { it.second > lo && it.first < hi && it.second - it.first >= narrowest }
                if (next.isEmpty()) break
                // Follow only the part near the middle, so arms and weapons do not lead the climb away.
                val centre = (lo + hi) / 2f
                val best = next.minBy { abs((it.first + it.second) / 2f - centre) }
                val nlo = max(best.first.toFloat(), centre - halfHead)
                val nhi = min(best.second.toFloat(), centre + halfHead)
                if (nhi - nlo < narrowest) break
                lo = nlo
                hi = nhi
                head = y
                headCentre = (lo + hi) / 2f
            }
            // Across: the middle of the head a little below its top (the very top can be a single tuft of hair).
            val faceRow = min(bottom, head + (tall * .05f).toInt())
            val face = runs(solid, w, faceRow).filter { it.second > headCentre - halfHead && it.first < headCentre + halfHead }
            val headX = face.minByOrNull { abs((it.first + it.second) / 2f - headCentre) }?.let { (it.first + it.second) / 2f } ?: headCentre
            return CharacterFigure(headX / w, head / h.toFloat(), (bottom + 1) / h.toFloat())
        }

        /** The opaque runs of row [y] as (first, end-exclusive) pairs. */
        private fun runs(solid: BooleanArray, w: Int, y: Int): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            var x = 0
            val base = y * w
            while (x < w) {
                if (!solid[base + x]) {
                    x++
                    continue
                }
                val first = x
                while (x < w && solid[base + x]) x++
                out += first to x
            }
            return out
        }
    }
}
