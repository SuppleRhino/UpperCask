package com.supplerhino.uppercask.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LogRulesTest {

    @Test
    fun ratingsSnapToOneDecimalAndClamp() {
        assertEquals(8.7, snapToTenth(8.73), 0.0)
        assertEquals(8.8, snapToTenth(8.76), 0.0)
        assertEquals(0.0, snapToTenth(-3.0), 0.0)
        assertEquals(10.0, snapToTenth(12.0), 0.0)
        assertEquals(0.1, snapToTenth(0.1), 0.0)
        assertEquals(9.9, snapToTenth(9.9), 0.0)
    }

    @Test
    fun colourLabelsCoverTheWholeScale() {
        assertEquals("Clear", colourLabel(0))
        assertEquals("Clear", colourLabel(8))
        assertEquals("Pale straw", colourLabel(9))
        assertEquals("Gold", colourLabel(30))
        assertEquals("Amber", colourLabel(55))
        assertEquals("Deep amber", colourLabel(70))
        assertEquals("Copper", colourLabel(85))
        assertEquals("Mahogany", colourLabel(100))
        assertEquals("Mahogany", colourLabel(140))
    }

    @Test
    fun legsLabelsCoverTheWholeScale() {
        assertEquals("Thin & quick", legsLabel(0))
        assertEquals("Light", legsLabel(30))
        assertEquals("Medium", legsLabel(50))
        assertEquals("Slow & clingy", legsLabel(70))
        assertEquals("Thick & slow", legsLabel(100))
    }

    @Test
    fun ratingBandsBucketBoundaries() {
        assertEquals(0, ratingBandIndex(0.1))
        assertEquals(0, ratingBandIndex(3.9))
        assertEquals(1, ratingBandIndex(4.0))
        assertEquals(1, ratingBandIndex(5.9))
        assertEquals(2, ratingBandIndex(6.0))
        assertEquals(2, ratingBandIndex(7.4))
        assertEquals(3, ratingBandIndex(7.5))
        assertEquals(3, ratingBandIndex(8.9))
        assertEquals(4, ratingBandIndex(9.0))
        assertEquals(4, ratingBandIndex(10.0))
    }

    @Test
    fun averageRatingIsNullWhenEmpty() {
        assertEquals(null, emptyList<WhiskeyLog>().averageRating())
        val logs = listOf(
            WhiskeyLog(id = "a", brand = "A", name = "One", rating = 8.0),
            WhiskeyLog(id = "b", brand = "B", name = "Two", rating = 9.0),
        )
        assertEquals(8.5, logs.averageRating()!!, 0.0)
    }

    @Test
    fun customTagsExcludeSuggestedOnes() {
        val selected = listOf("Vanilla", "Brine", "Cedar", "Amburana", "Smoke")
        assertEquals(listOf("Amburana"), customTags(selected, SUGGESTED_NOSE_TAGS))
        assertEquals(listOf("Cedar", "Amburana"), customTags(selected, SUGGESTED_FLAVOUR_TAGS))
    }
}
