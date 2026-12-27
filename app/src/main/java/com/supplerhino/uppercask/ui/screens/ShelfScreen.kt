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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Liquor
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
import androidx.compose.ui.platform.LocalLocale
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
import com.supplerhino.uppercask.ui.components.RatingBadge
import com.supplerhino.uppercask.ui.components.UpperCaskChip
import com.supplerhino.uppercask.ui.components.UpperCaskTextField
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.whiskyColourAt
import com.supplerhino.uppercask.ui.theme.Archivo
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette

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
            add("${stats.logCount} log${if (stats.logCount == 1) "" else "s"}")
            add("${stats.countryCount} countr${if (stats.countryCount == 1) "y" else "ies"}")
            if (stats.favouriteCount > 0) add("${stats.favouriteCount} favourite${if (stats.favouriteCount == 1) "" else "s"}")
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
                Spacer(Modifier.height(28.dp))
                PosterTitle(title = "The shelf", meta = meta)
            }
        }

        item(key = "masthead") {
            ShelfMasthead(stats = stats)
        }

        if (data.logs.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Rounded.Liquor,
                    title = "Shelf's empty",
                    body = "Log a bottle from home or a dram from the bar. It takes about a minute.",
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
                    placeholder = "Search brand, whiskey, flavour…",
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
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "NOTHING MATCHES",
                                style = MaterialTheme.typography.titleLarge,
                                color = c.ink,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Try another word or clear the filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.inkMuted,
                            )
                            TextButton(
                                onClick = {
                                    query = ""
                                    filterKey = "ALL"
                                },
                            ) {
                                Text(
                                    text = "CLEAR ALL",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = Archivo,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                    ),
                                    color = c.rust,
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
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = c.inkMuted,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "LOCAL ONLY · NOTHING LEAVES THIS PHONE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = c.inkMuted,
                )
            }
        }
    }
}

/**
 * A mid-century print-block masthead: big count on golden sun, average rating on teal,
 * and a strip of three paper cells underneath. It is also the empty-state picture, so
 * the layout does not jump when the first whiskey is logged.
 */
@Composable
private fun ShelfMasthead(stats: ShelfStats) {
    val c = LocalUpperCaskPalette.current
    val topRating = stats.topPours.firstOrNull()?.rating
    LedgerPanel(
        modifier = Modifier.fillMaxWidth(),
        background = c.sun,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().height(146.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "WHISKEYS LOGGED",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSun,
                    )
                    Text(
                        text = stats.logCount.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 84.sp,
                            lineHeight = 82.sp,
                            letterSpacing = (-2.5).sp,
                        ),
                        color = c.onSun,
                    )
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(c.ink),
                )
                Column(
                    modifier = Modifier
                        .width(122.dp)
                        .fillMaxHeight()
                        .background(c.teal)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = "AVG SCORE",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onTeal.copy(alpha = 0.78f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatScore(stats.averageRating),
                        style = MaterialTheme.typography.displaySmall,
                        color = c.onTeal,
                    )
                    Text(
                        text = "/ 10",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onTeal.copy(alpha = 0.78f),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(c.ink),
            )
            Row(modifier = Modifier.fillMaxWidth().height(62.dp)) {
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "FAVOURITES",
                    value = stats.favouriteCount.toString(),
                )
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(c.ink))
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "COUNTRIES",
                    value = stats.countryCount.toString(),
                )
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(c.ink))
                MastheadCell(
                    modifier = Modifier.weight(1f),
                    label = "BEST POUR",
                    value = formatScore(topRating),
                )
            }
        }
    }
}

@Composable
private fun MastheadCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(c.panel)
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.3.sp),
            color = c.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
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

@Composable
private fun LogCard(
    log: WhiskeyLog,
    currency: String,
    onClick: () -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            WhiskeyImage(
                photoName = log.labelPhoto,
                type = log.type,
                modifier = Modifier
                    .width(86.dp)
                    .height(110.dp),
                iconSize = 34.dp,
                contentDescription = "Label photo of ${log.name}",
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = log.name,
                        style = MaterialTheme.typography.titleLarge,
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
                            tint = c.rust,
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(17.dp),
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
                Spacer(Modifier.height(8.dp))
                // Two deliberate mono lines instead of one long wrapping metadata line.
                val facts = listOfNotNull(
                    log.type.label.uppercase(LocalLocale.current.platformLocale),
                    formatAgeShort(log.ageYears).takeIf { it.isNotBlank() }?.uppercase(LocalLocale.current.platformLocale),
                    formatAbvShort(log.abv).takeIf { it.isNotBlank() }?.uppercase(LocalLocale.current.platformLocale),
                ).joinToString("  ·  ")
                Text(
                    text = facts,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, lineHeight = 16.sp),
                    color = c.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                log.priceAmount?.let { price ->
                    Text(
                        text = "${formatMoney(price, currency)} ${log.priceMode.shortLabel}".uppercase(LocalLocale.current.platformLocale),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, lineHeight = 16.sp),
                        color = c.inkMuted,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingBadge(rating = log.rating)
                    Spacer(Modifier.weight(1f))
                    val colour = log.colour
                    if (colour != null) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .background(whiskyColourAt(colour))
                                .border(1.5.dp, c.ink),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = colourLabel(colour),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = c.inkMuted,
                        )
                    }
                }
            }
        }
    }
}
