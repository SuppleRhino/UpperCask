package com.supplerhino.uppercask.data

import kotlin.math.roundToInt

/** Snaps a 0-10 rating to one decimal place. */
fun snapToTenth(value: Double): Double =
    ((value.coerceIn(0.0, 10.0) * 10.0).roundToInt() / 10.0).coerceIn(0.0, 10.0)

fun List<WhiskeyLog>.averageRating(): Double? =
    if (isEmpty()) null else sumOf { it.rating } / size.toDouble()

fun colourLabel(value: Int): String = when (value.coerceIn(0, 100)) {
    in 0..8 -> "Clear"
    in 9..24 -> "Pale straw"
    in 25..44 -> "Gold"
    in 45..63 -> "Amber"
    in 64..79 -> "Deep amber"
    in 80..91 -> "Copper"
    else -> "Mahogany"
}

fun legsLabel(value: Int): String = when (value.coerceIn(0, 100)) {
    in 0..20 -> "Thin & quick"
    in 21..40 -> "Light"
    in 41..60 -> "Medium"
    in 61..80 -> "Slow & clingy"
    else -> "Thick & slow"
}

val RATING_BANDS: List<String> = listOf(
    "Under 4",
    "4–5.9",
    "6–7.4",
    "7.5–8.9",
    "9–10",
)

fun ratingBandIndex(rating: Double): Int = when {
    rating < 4.0 -> 0
    rating < 6.0 -> 1
    rating < 7.5 -> 2
    rating < 9.0 -> 3
    else -> 4
}

/** Tags the taster typed themselves rather than picking from the suggestions. */
fun customTags(selected: Collection<String>, suggested: Set<String>): List<String> =
    selected.filterNot { it in suggested }
