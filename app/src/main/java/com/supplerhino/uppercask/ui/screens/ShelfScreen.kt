package com.supplerhino.uppercask.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.uppercask.data.AppData
import com.supplerhino.uppercask.data.ShelfStats
import com.supplerhino.uppercask.data.WhiskeyLog
import com.supplerhino.uppercask.data.WhiskeyType
import com.supplerhino.uppercask.data.colourLabel
import com.supplerhino.uppercask.data.formatAbvShort
import com.supplerhino.uppercask.data.formatAgeShort
import com.supplerhino.uppercask.data.formatMoney
import com.supplerhino.uppercask.data.formatScore
import com.supplerhino.uppercask.data.shelfStats
import com.supplerhino.uppercask.ui.components.BrandMark
import com.supplerhino.uppercask.ui.components.EmptyState
import com.supplerhino.uppercask.ui.components.LedgerPanel
import com.supplerhino.uppercask.ui.components.LogCtaButton
import com.supplerhino.uppercask.ui.components.MiniIconButton
import com.supplerhino.uppercask.ui.components.PosterTitle
import com.supplerhino.uppercask.ui.components.RatingSeal
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.ScoreSeal
import com.supplerhino.uppercask.ui.components.SectionLabel
import com.supplerhino.uppercask.ui.components.UpperCaskChip
import com.supplerhino.uppercask.ui.components.UpperCaskTextField
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.whiskyColourAt
import com.supplerhino.uppercask.ui.theme.Alegreya
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.GrandHotel
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import java.util.Locale

@Composable
fun ShelfScreen(
    data: AppData,
    onLogWhiskey: () -> Unit,
    onOpenLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    val locale = LocalLocale.current.platformLocale
    var query by rememberSaveable { mutableStateOf("") }
    var filterKey by rememberSaveable { mutableStateOf("ALL") }

    val stats = remember(data) { data.shelfStats() }
    val filtered = remember(data.logs, query, filterKey, locale) {
        val needle = query.trim().lowercase(locale)
        data.logs
            .filter { log ->
                when (filterKey) {
                    "ALL" -> true
                    "FAVOURITES" -> log.isFavorite
                    else -> log.type.name == filterKey
                }
            }
            .filter { log ->
                needle.isEmpty() ||
                    log.name.lowercase(locale).contains(needle) ||
                    log.brand.lowercase(locale).contains(needle) ||
                    log.country.lowercase(locale).contains(needle) ||
                    log.region.lowercase(locale).contains(needle) ||
                    log.caskTypes.any { it.lowercase(locale).contains(needle) } ||
                    log.noseTags.any { it.lowercase(locale).contains(needle) } ||
                    log.flavourTags.any { it.lowercase(locale).contains(needle) } ||
                    log.notes.lowercase(locale).contains(needle)
            }
            .sortedByDescending { it.createdAt }
    }

    val meta = if (stats.logCount == 0) {
        "No logs yet"
    } else {
        buildList {
            add(plural(stats.logCount, "log").uppercase(LocalLocale.current.platformLocale))
            add(
                if (stats.countryCount == 1) "1 COUNTRY" else "${stats.countryCount} COUNTRIES",
            )
            add(plural(stats.favouriteCount, "favourite").uppercase(LocalLocale.current.platformLocale))
        }.joinToString("  ·  ")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "header") {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(modifier = Modifier.weight(1f))
                    LogCtaButton(onClick = onLogWhiskey)
                }
                Spacer(Modifier.height(26.dp))
                PosterTitle(
                    title = "The Shelf",
                    overline = "A private register of pours",
                    meta = meta,
                )
            }
        }

        item(key = "masthead") {
            ShelfMasthead(stats = stats)
        }

        if (data.logs.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = "The shelf is waiting",
                    body = "Log a bottle from home or a dram from the bar. Write down what you found in the glass.",
                    actionLabel = "Log your first whiskey",
                    actionIcon = Icons.Rounded.Add,
                    onAction = onLogWhiskey,
                )
            }
        } else {
            item(key = "search") {
                UpperCaskTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "",
                    accessibilityLabel = "Search your shelf",
                    placeholder = "Search the ledger…",
                    leadingIcon = Icons.Rounded.Search,
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            MiniIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                onClick = { query = "" },
                            )
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(key = "filters") {
                FilterRow(selectedKey = filterKey, stats = stats, onSelect = { filterKey = it })
            }

            if (filtered.isEmpty()) {
                item(key = "no-results") {
                    LedgerPanel(modifier = Modifier.fillMaxWidth(), shadow = false) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SectionLabel(text = "Nothing matches", color = c.wax)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Try another word or clear the filters.",
                                style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                                color = c.inkMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                            TextButton(
                                onClick = {
                                    query = ""
                                    filterKey = "ALL"
                                },
                            ) {
                                Text(
                                    text = "CLEAR ALL",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                    color = c.wax,
                                )
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { log ->
                    LogCard(
                        log = log,
                        currency = data.settings.currency,
                        onClick = { onOpenLog(log.id) },
                    )
                }
            }
        }

        item(key = "footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = c.woodAccent,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "LOCAL ONLY · NOTHING LEAVES THIS PHONE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AlegreyaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 1.5.sp,
                    ),
                    color = c.onWood,
                )
            }
        }
    }
}

/**
 * Label-style cabinet masthead: large Didone count on the left, a round brass average
 * seal on the right and a three-cell ledger strip underneath, all on one parchment label.
 */
@Composable
private fun ShelfMasthead(stats: ShelfStats) {
    val c = LocalUpperCaskPalette.current
    val bestPour = stats.topPours.firstOrNull()?.rating
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 18.dp, top = 20.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(text = "Whiskeys logged", color = c.wax)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stats.logCount.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = Alegreya,
                            fontWeight = FontWeight.Bold,
                            fontSize = 88.sp,
                            lineHeight = 84.sp,
                            letterSpacing = (-1.8).sp,
                        ),
                        color = c.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "collected & remembered",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = Alegreya,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp,
                        ),
                        color = c.inkMuted,
                    )
                }
                ScoreSeal(rating = stats.averageRating, label = "Avg score", size = 136.dp)
            }
            Rule(
                color = c.brass.copy(alpha = 0.65f),
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "Favourites",
                    value = stats.favouriteCount.toString(),
                )
                MastheadDivider()
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "Countries",
                    value = stats.countryCount.toString(),
                )
                MastheadDivider()
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "Best pour",
                    value = formatScore(bestPour),
                )
            }
        }
    }
}

@Composable
private fun MastheadDivider() {
    val c = LocalUpperCaskPalette.current
    Box(modifier = Modifier.width(1.dp).height(36.dp).background(c.brass.copy(alpha = 0.6f)))
}

@Composable
private fun MastheadCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        SectionLabel(text = label, color = c.inkMuted)
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = Alegreya,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 27.sp,
            ),
            color = c.ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun FilterRow(
    selectedKey: String,
    stats: ShelfStats,
    onSelect: (String) -> Unit,
) {
    val typeCounts = stats.typeCounts.toMap()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        UpperCaskChip(
            text = "All ${stats.logCount}",
            selected = selectedKey == "ALL",
            onClick = { onSelect("ALL") },
        )
        UpperCaskChip(
            text = if (stats.favouriteCount > 0) "Favourites ${stats.favouriteCount}" else "Favourites",
            selected = selectedKey == "FAVOURITES",
            onClick = { onSelect("FAVOURITES") },
        )
        WhiskeyType.entries.forEach { type ->
            val count = typeCounts[type] ?: 0
            if (count > 0) {
                UpperCaskChip(
                    text = "${type.label} $count",
                    selected = selectedKey == type.name,
                    onClick = { onSelect(type.name) },
                )
            }
        }
    }
}

/**
 * Bottle card built like a miniature back label: a matted label photograph on the left,
 * Didone bottle name, small-caps facts, an italic note or flavour line and a rating seal.
 */
@Composable
private fun LogCard(
    log: WhiskeyLog,
    currency: String,
    onClick: () -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Matted label frame
            Box(
                modifier = Modifier
                    .background(c.canvas, RoundedCornerShape(3.dp))
                    .border(1.dp, c.brass, RoundedCornerShape(3.dp))
                    .padding(4.dp),
            ) {
                WhiskeyImage(
                    photoName = log.labelPhoto,
                    type = log.type,
                    modifier = Modifier.width(88.dp).height(112.dp),
                    iconSize = 34.dp,
                    contentDescription = "Label photo of ${log.name}",
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = log.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = Alegreya,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            lineHeight = 26.sp,
                        ),
                        color = c.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (log.isFavorite) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Favourite",
                            tint = c.wax,
                            modifier = Modifier.padding(top = 3.dp).size(17.dp),
                        )
                    }
                }
                val place = listOf(log.region, log.country).filter { it.isNotBlank() }.joinToString(", ")
                val subtitle = listOf(log.brand, place).filter { it.isNotBlank() }.joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(7.dp))
                val facts = listOfNotNull(
                    log.type.label,
                    formatAgeShort(log.ageYears).takeIf { it.isNotBlank() },
                    formatAbvShort(log.abv).takeIf { it.isNotBlank() },
                ).joinToString("  ·  ").uppercase(LocalLocale.current.platformLocale)
                Text(
                    text = facts,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AlegreyaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 1.1.sp,
                        lineHeight = 12.sp,
                    ),
                    color = c.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                log.priceAmount?.let { price ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatMoney(price, currency)} ${log.priceMode.shortLabel}".uppercase(LocalLocale.current.platformLocale),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.sp,
                        ),
                        color = c.inkMuted,
                    )
                }
                val quote = italicLinesFor(log)
                if (quote.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = quote,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GrandHotel,
                            fontWeight = FontWeight.Normal,
                            fontSize = 17.sp,
                            lineHeight = 20.sp,
                        ),
                        color = c.wax,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val colour = log.colour
                    if (colour != null) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .background(whiskyColourAt(colour), RoundedCornerShape(2.dp))
                                .border(1.dp, c.ink, RoundedCornerShape(2.dp)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = colourLabel(colour),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = c.inkMuted,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    RatingSeal(rating = log.rating, size = 50.dp)
                }
            }
        }
    }
}

/** A short italic quote for the card: the taster's own note, or the first flavour tags. */
private fun italicLinesFor(log: WhiskeyLog): String {
    if (log.notes.isNotBlank()) {
        val firstLine = log.notes.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        return "“${firstLine.take(96)}${if (firstLine.length > 96) "…" else ""}”"
    }
    val tags = (log.flavourTags.ifEmpty { log.noseTags }).take(3)
    if (tags.isEmpty()) return ""
    return "“${tags.joinToString(", ")}.”"
}

private fun plural(count: Int, noun: String): String = "$count $noun${if (count == 1) "" else "s"}"
