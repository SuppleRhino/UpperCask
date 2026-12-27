package com.supplerhino.uppercask.data

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

fun formatDate(epochMillis: Long, pattern: String = "d MMM yyyy"): String {
    val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
    return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(formatter)
}

fun formatExportedAt(iso: String): String = runCatching {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.getDefault())
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(formatter)
}.getOrDefault(iso)

fun formatAbv(abv: Double?): String {
    if (abv == null) return "—"
    return if (abs(abv - abv.toInt()) < 0.0001) {
        "${abv.toInt()}% ABV"
    } else {
        String.format(Locale.US, "%.1f%% ABV", abv)
    }
}

fun formatAbvShort(abv: Double?): String {
    if (abv == null) return ""
    return if (abs(abv - abv.toInt()) < 0.0001) {
        "${abv.toInt()}%"
    } else {
        String.format(Locale.US, "%.1f%%", abv)
    }
}

fun formatAge(ageYears: Int?): String = when {
    ageYears == null -> "NAS"
    ageYears == 0 -> "NAS"
    ageYears == 1 -> "1 year"
    else -> "$ageYears years"
}

fun formatAgeShort(ageYears: Int?): String = if (ageYears == null || ageYears <= 0) "" else "$ageYears yr"


fun formatMoney(amount: Double, currencyCode: String): String = try {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    formatter.currency = Currency.getInstance(currencyCode)
    formatter.maximumFractionDigits = if (currencyCode == "JPY") 0 else 2
    formatter.minimumFractionDigits = if (currencyCode == "JPY") 0 else 2
    formatter.format(amount)
} catch (_: Exception) {
    String.format(Locale.US, "%s %.2f", currencyCode, amount)
}

/** Larger totals drop the cents so they stay readable inside compact stat cards. */
fun formatMoneyCompact(amount: Double, currencyCode: String): String = try {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    formatter.currency = Currency.getInstance(currencyCode)
    val whole = amount >= 10_000.0 || currencyCode == "JPY"
    formatter.maximumFractionDigits = if (whole) 0 else 2
    formatter.minimumFractionDigits = if (whole) 0 else 2
    formatter.format(amount)
} catch (_: Exception) {
    String.format(Locale.US, "%s %.0f", currencyCode, amount)
}

fun formatScore(value: Double?): String =
    if (value == null) "—" else String.format(Locale.US, "%.1f", value)

fun formatDecimal(value: Double?): String {
    if (value == null) return ""
    return if (abs(value - value.toInt()) < 0.0001) value.toInt().toString() else value.toString()
}
