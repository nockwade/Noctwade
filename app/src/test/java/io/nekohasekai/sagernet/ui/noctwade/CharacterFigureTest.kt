package io.nekohasekai.sagernet.ui.noctwade

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterFigureTest {
    private val w = 100
    private val h = 240

    private class Mask(val w: Int, val h: Int) {
        val solid = BooleanArray(w * h)

        fun rect(x0: Int, y0: Int, x1: Int, y1: Int) {
            for (y in y0 until y1) for (x in x0 until x1) if (x in 0 until w && y in 0 until h) solid[y * w + x] = true
        }

        fun disc(cx: Int, cy: Int, r: Int) {
            for (y in cy - r..cy + r) for (x in cx - r..cx + r)
                if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r && x in 0 until w && y in 0 until h) solid[y * w + x] = true
        }
    }

    /** A head at [headX] (top at row 16), a body and two legs down to the bottom. */
    private fun person(headX: Int = 50) =
        Mask(w, h).apply {
            disc(headX, 30, 14)
            rect(headX - 6, 40, headX + 6, 50)
            rect(38, 48, 62, 200)
            rect(40, 200, 48, 240)
            rect(52, 200, 60, 240)
        }

    private fun figure(m: Mask) = CharacterFigure.of(m.solid, m.w, m.h)

    @Test
    fun findsTheHeadAndTheFeet() {
        val f = figure(person())
        assertEquals(16 / 240f, f.headTop, 2 / 240f)
        assertEquals(1f, f.feet, 0f)
        assertEquals(.5f, f.headX, .03f)
    }

    @Test
    fun aHaloAboveTheHeadDoesNotCount() {
        val f = figure(person().apply { rect(35, 4, 65, 9) })
        assertEquals(16 / 240f, f.headTop, 2 / 240f)
    }

    @Test
    fun aWeaponRaisedBesideHerDoesNotCount() {
        val f = figure(person().apply {
            rect(62, 100, 84, 105) // the arm
            rect(80, 0, 85, 150) // the weapon, up past the head
        })
        assertEquals(16 / 240f, f.headTop, 2 / 240f)
        assertEquals(.5f, f.headX, .04f)
    }

    @Test
    fun aHeadTiltedToTheSideIsFollowed() {
        val f = figure(person(headX = 42))
        assertEquals(.42f, f.headX, .04f)
        assertEquals(16 / 240f, f.headTop, 2 / 240f)
    }

    @Test
    fun emptyMarginsAreLeftOut() {
        val m = Mask(w, 300).apply {
            disc(50, 90, 14)
            rect(44, 100, 56, 110)
            rect(38, 108, 62, 250)
        }
        val f = CharacterFigure.of(m.solid, m.w, m.h)
        assertEquals(76 / 300f, f.headTop, 2 / 300f)
        assertEquals(250 / 300f, f.feet, 1 / 300f)
        assertTrue(f.span < .6f)
    }

    @Test
    fun nothingOpaqueMeansTheWholePicture() {
        assertEquals(CharacterFigure.WHOLE, CharacterFigure.of(BooleanArray(w * h), w, h))
    }
}
