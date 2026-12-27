package com.supplerhino.uppercask.data

import kotlinx.serialization.Serializable
import java.util.UUID

const val CURRENT_SCHEMA_VERSION = 2

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class WhiskeyType(val label: String) {
    SINGLE_MALT("Single Malt"),
    BLEND("Blend"),
    BOURBON("Bourbon"),
    RYE("Rye"),
    OTHER("Other"),
}

@Serializable
enum class PriceMode(val label: String, val shortLabel: String) {
    PER_BOTTLE("Per bottle", "per bottle"),
    PER_DRINK("Per drink", "per drink"),
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

/**
 * One complete log entry: what the bottle is (label, identity, origin, cask, price)
 * and how it tasted in the glass (colour, legs, nose, flavour, rating, notes).
 */
@Serializable
data class WhiskeyLog(
    val id: String = newId(),
    val labelPhoto: String? = null,
    val brand: String = "",
    val name: String = "",
    val ageYears: Int? = null,
    val type: WhiskeyType = WhiskeyType.SINGLE_MALT,
    val country: String = "",
    val region: String = "",
    val priceAmount: Double? = null,
    val priceMode: PriceMode = PriceMode.PER_BOTTLE,
    /** 0 = clear, 100 = dark mahogany. Null means "not recorded in the glass". */
    val colour: Int? = null,
    /** 0 = thin and quick, 100 = thick and slow. Null means "not recorded". */
    val legs: Int? = null,
    val noseTags: List<String> = emptyList(),
    val flavourTags: List<String> = emptyList(),
    /** 0.0 to 10.0, stored in tenths. */
    val rating: Double = 0.0,
    val abv: Double? = null,
    val caskTypes: List<String> = emptyList(),
    val notes: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class UserSettings(
    val tasterName: String = "",
    val currency: String = "USD",
    val theme: ThemeMode = ThemeMode.LIGHT,
)

@Serializable
data class AppData(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val logs: List<WhiskeyLog> = emptyList(),
    val settings: UserSettings = UserSettings(),
)

data class TagGroup(
    val title: String,
    val tags: List<String>,
)

/** Suggested aromas for the nose. Tap-to-select, with optional custom additions. */
val NOSE_GROUPS: List<TagGroup> = listOf(
    TagGroup("Sweet & Grain", listOf("Vanilla", "Caramel", "Honey", "Malt", "Biscuit", "Cereal")),
    TagGroup("Fruit & Floral", listOf("Citrus", "Orchard Fruit", "Dried Fruit", "Berry", "Stone Fruit", "Floral")),
    TagGroup("Spice & Wood", listOf("Cinnamon", "Clove", "Nutmeg", "Pepper", "Oak", "Cedar")),
    TagGroup("Smoke & Earth", listOf("Peat", "Smoke", "Brine", "Ash", "Leather", "Tobacco")),
)

/** Suggested flavours for the palate. Tap-to-select, with optional custom additions. */
val FLAVOUR_GROUPS: List<TagGroup> = listOf(
    TagGroup("Sweet", listOf("Vanilla", "Caramel", "Toffee", "Honey", "Chocolate", "Butterscotch")),
    TagGroup("Fruit", listOf("Citrus", "Orchard Fruit", "Dried Fruit", "Berry", "Tropical Fruit")),
    TagGroup("Spice", listOf("Cinnamon", "Clove", "Pepper", "Nutmeg", "Ginger", "Baking Spice")),
    TagGroup("Oak & Earth", listOf("Oak", "Toast", "Leather", "Tobacco", "Coffee")),
    TagGroup("Smoke & Sea", listOf("Peat", "Smoke", "Brine", "Ash", "Medicinal")),
    TagGroup("Texture & Grain", listOf("Oily", "Creamy", "Malt", "Biscuit", "Nutty", "Floral")),
)

val SUGGESTED_NOSE_TAGS: Set<String> = NOSE_GROUPS.flatMap { it.tags }.toSet()
val SUGGESTED_FLAVOUR_TAGS: Set<String> = FLAVOUR_GROUPS.flatMap { it.tags }.toSet()

/** Common cask types. Anything else is stored as free text alongside these. */
val CASK_OPTIONS: List<String> = listOf(
    "Bourbon",
    "Oak",
    "Sherry",
    "Port",
    "Rum",
    "Wine",
    "Cognac",
    "Virgin Oak",
    "Peated",
    "Mizunara",
)

val SUPPORTED_CURRENCIES: List<Pair<String, String>> = listOf(
    "USD" to "US Dollar",
    "GBP" to "British Pound",
    "EUR" to "Euro",
    "CAD" to "Canadian Dollar",
    "AUD" to "Australian Dollar",
    "NZD" to "New Zealand Dollar",
    "JPY" to "Japanese Yen",
    "CHF" to "Swiss Franc",
    "ZAR" to "South African Rand",
    "INR" to "Indian Rupee",
    "SGD" to "Singapore Dollar",
    "SEK" to "Swedish Krona",
    "NOK" to "Norwegian Krone",
    "DKK" to "Danish Krone",
    "PLN" to "Polish Zloty",
    "MXN" to "Mexican Peso",
    "BRL" to "Brazilian Real",
)

fun currencyName(code: String): String =
    SUPPORTED_CURRENCIES.firstOrNull { it.first == code }?.second ?: code
