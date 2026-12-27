package com.supplerhino.uppercask.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnalyticsTest {

    private val ardbeg = WhiskeyLog(
        id = "ardbeg",
        brand = "Ardbeg",
        name = "Ardbeg 10",
        type = WhiskeyType.SINGLE_MALT,
        country = "Scotland",
        region = "Islay",
        priceAmount = 55.0,
        priceMode = PriceMode.PER_BOTTLE,
        rating = 8.7,
        colour = 55,
        legs = 60,
        noseTags = listOf("Peat", "Brine"),
        flavourTags = listOf("Peat", "Smoke"),
        caskTypes = listOf("Bourbon", "Sherry"),
        isFavorite = true,
    )
    private val buffalo = WhiskeyLog(
        id = "buffalo",
        brand = "Buffalo Trace",
        name = "Buffalo Trace",
        type = WhiskeyType.BOURBON,
        country = "USA",
        region = "Kentucky",
        priceAmount = 12.5,
        priceMode = PriceMode.PER_DRINK,
        rating = 7.4,
        colour = 75,
        legs = 45,
        noseTags = listOf("Vanilla", "Oak"),
        flavourTags = listOf("Caramel", "Vanilla"),
        caskTypes = listOf("Oak"),
    )
    private val redbreast = WhiskeyLog(
        id = "redbreast",
        brand = "Redbreast",
        name = "Redbreast 12",
        type = WhiskeyType.SINGLE_MALT,
        country = "Ireland",
        region = "",
        priceAmount = null,
        priceMode = PriceMode.PER_BOTTLE,
        rating = 8.7,
        colour = 80,
        legs = 70,
        noseTags = listOf("Honey"),
        flavourTags = listOf("Honey", "Dried Fruit"),
        caskTypes = listOf("Bourbon", "Sherry", "Port"),
        isFavorite = true,
    )

    private val data = AppData(logs = listOf(ardbeg, buffalo, redbreast))

    @Test
    fun statsCountLogsFavouritesAndAverages() {
        val stats = data.shelfStats()
        assertEquals(3, stats.logCount)
        assertEquals(2, stats.favouriteCount)
        assertEquals((8.7 + 7.4 + 8.7) / 3.0, stats.averageRating!!, 0.0001)
    }

    @Test
    fun spendingSeparatesBottlePricesFromBarPours() {
        val stats = data.shelfStats()
        assertEquals(67.5, stats.totalSpent, 0.0)
        assertEquals(2, stats.pricedLogCount)
        assertEquals(1, stats.bottlePriceCount)
        assertEquals(1, stats.drinkPriceCount)
    }

    @Test
    fun originsCasksAndTypesAreCounted() {
        val stats = data.shelfStats()
        assertEquals(3, stats.countryCount)
        assertEquals(2, stats.regionCount)
        assertEquals(4, stats.caskCount) // bourbon, sherry, oak, port
        assertEquals(
            listOf(WhiskeyType.SINGLE_MALT to 2, WhiskeyType.BOURBON to 1),
            stats.typeCounts,
        )
    }

    @Test
    fun topPoursSortByRatingThenName() {
        val top = data.shelfStats().topPours
        assertEquals(listOf("Ardbeg 10", "Redbreast 12", "Buffalo Trace"), top.map { it.name })
    }

    @Test
    fun flavourCountsSortByFrequencyThenName() {
        val stats = data.shelfStats()
        assertEquals(
            listOf("Caramel" to 1, "Dried Fruit" to 1, "Honey" to 1, "Peat" to 1, "Smoke" to 1, "Vanilla" to 1),
            stats.flavourCounts,
        )
    }

    @Test
    fun ratingBandsAreCounted() {
        val stats = data.shelfStats()
        assertEquals(
            listOf("Under 4" to 0, "4–5.9" to 0, "6–7.4" to 1, "7.5–8.9" to 2, "9–10" to 0),
            stats.ratingBands,
        )
    }

    @Test
    fun emptyLibraryHasSafeDefaults() {
        val stats = AppData().shelfStats()
        assertEquals(0, stats.logCount)
        assertEquals(0, stats.favouriteCount)
        assertNull(stats.averageRating)
        assertEquals(0.0, stats.totalSpent, 0.0)
        assertEquals(0, stats.countryCount)
        assertEquals(emptyList<WhiskeyLog>(), stats.topPours)
        assertEquals(5, stats.ratingBands.size)
    }

    @Test
    fun formattingHelpersBehaveSensibly() {
        assertEquals("46% ABV", formatAbv(46.0))
        assertEquals("46.5% ABV", formatAbv(46.5))
        assertEquals("—", formatAbv(null))
        assertEquals("NAS", formatAge(null))
        assertEquals("12 years", formatAge(12))
        assertEquals("8.7", formatScore(8.7))
        assertEquals("—", formatScore(null))
        assertEquals("43", formatDecimal(43.0))
        assertEquals("43.5", formatDecimal(43.5))
    }
}
