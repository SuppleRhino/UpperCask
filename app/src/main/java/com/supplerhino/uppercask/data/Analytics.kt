package com.supplerhino.uppercask.data

data class ShelfStats(
    val logCount: Int,
    val favouriteCount: Int,
    val averageRating: Double?,
    val totalSpent: Double,
    val pricedLogCount: Int,
    val bottlePriceCount: Int,
    val drinkPriceCount: Int,
    val countryCount: Int,
    val regionCount: Int,
    val caskCount: Int,
    val typeCounts: List<Pair<WhiskeyType, Int>>,
    val flavourCounts: List<Pair<String, Int>>,
    val ratingBands: List<Pair<String, Int>>,
    val topPours: List<WhiskeyLog>,
)

fun AppData.shelfStats(): ShelfStats {
    val priced = logs.filter { it.priceAmount != null }
    val countries = logs.map { it.country.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
    val regions = logs.map { it.region.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
    val casks = logs.flatMap { it.caskTypes }.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()

    val types = logs
        .groupingBy { it.type }
        .eachCount()
        .toList()
        .sortedWith(compareByDescending<Pair<WhiskeyType, Int>> { it.second }.thenBy { it.first.ordinal })

    val flavours = countTags(logs.flatMap { it.flavourTags })

    val bands = RATING_BANDS.mapIndexed { index, label ->
        label to logs.count { ratingBandIndex(it.rating) == index }
    }

    val topPours = logs.sortedWith(
        compareByDescending<WhiskeyLog> { it.rating }
            .thenBy { it.name.lowercase() }
            .thenBy { it.brand.lowercase() },
    )

    return ShelfStats(
        logCount = logs.size,
        favouriteCount = logs.count { it.isFavorite },
        averageRating = logs.averageRating(),
        totalSpent = priced.sumOf { it.priceAmount ?: 0.0 },
        pricedLogCount = priced.size,
        bottlePriceCount = priced.count { it.priceMode == PriceMode.PER_BOTTLE },
        drinkPriceCount = priced.count { it.priceMode == PriceMode.PER_DRINK },
        countryCount = countries.size,
        regionCount = regions.size,
        caskCount = casks.size,
        typeCounts = types,
        flavourCounts = flavours,
        ratingBands = bands,
        topPours = topPours,
    )
}

private fun countTags(tags: List<String>): List<Pair<String, Int>> =
    tags.map { it.trim() }
        .filter { it.isNotEmpty() }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
