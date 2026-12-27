package com.supplerhino.uppercask.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.uppercask.data.AppData
import com.supplerhino.uppercask.data.ShelfStats
import com.supplerhino.uppercask.data.WhiskeyLog
import com.supplerhino.uppercask.data.formatMoneyCompact
import com.supplerhino.uppercask.data.formatScore
import com.supplerhino.uppercask.data.shelfStats
import com.supplerhino.uppercask.ui.components.BrandMark
import com.supplerhino.uppercask.ui.components.EmptyState
import com.supplerhino.uppercask.ui.components.LedgerBar
import com.supplerhino.uppercask.ui.components.LedgerPanel
import com.supplerhino.uppercask.ui.components.LogCtaButton
import com.supplerhino.uppercask.ui.components.PosterTitle
import com.supplerhino.uppercask.ui.components.RatingBadge
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.typePalette
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import java.util.Locale

@Composable
fun InsightsScreen(
    data: AppData,
    onLogWhiskey: () -> Unit,
    onOpenLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    val stats = remember(data) { data.shelfStats() }
    val meta = if (stats.logCount == 0) {
        "No data yet"
    } else {
        val logs = if (stats.logCount == 1) "1 LOG" else "${stats.logCount} LOGS"
        val countries = if (stats.countryCount == 1) "1 COUNTRY" else "${stats.countryCount} COUNTRIES"
        "$logs · AVG ${formatScore(stats.averageRating)} · $countries"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "header") {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(modifier = Modifier.weight(1f))
                    LogCtaButton(onClick = onLogWhiskey)
                }
                Spacer(Modifier.height(28.dp))
                PosterTitle(title = "Insights", meta = meta)
            }
        }

        if (stats.logCount == 0) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Rounded.Insights,
                    title = "No data yet",
                    body = "Log a whiskey with a rating and a few flavour tags. Your patterns show up here.",
                    actionLabel = "Log a whiskey",
                    actionIcon = Icons.Rounded.Add,
                    onAction = onLogWhiskey,
                )
            }
        } else {
            item(key = "stats") { StatsBoard(stats, data.settings.currency) }
            item(key = "top") { TopPoursPanel(stats.topPours, onOpenLog) }
            item(key = "scoring") { ScoringPanel(stats) }
            item(key = "flavours") { FlavourPanel(stats) }
            item(key = "styles") { StylesPanel(stats) }
        }
    }
}

@Composable
private fun StatsBoard(stats: ShelfStats, currency: String) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                BoardCell(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    label = "LOGS",
                    value = stats.logCount.toString(),
                    caption = "${stats.favouriteCount} favourite${if (stats.favouriteCount == 1) "" else "s"}",
                    background = c.sun,
                    contentColor = c.onSun,
                )
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(c.ink))
                BoardCell(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    label = "AVG RATING",
                    value = formatScore(stats.averageRating),
                    caption = "out of 10",
                    background = c.teal,
                    contentColor = c.onTeal,
                )
            }
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(c.ink))
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                BoardCell(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    label = "TOTAL SPENT",
                    value = if (stats.pricedLogCount > 0) formatMoneyCompact(stats.totalSpent, currency) else "—",
                    caption = if (stats.pricedLogCount > 0) {
                        "${stats.bottlePriceCount} bottle${if (stats.bottlePriceCount == 1) "" else "s"} · ${stats.drinkPriceCount} dram${if (stats.drinkPriceCount == 1) "" else "s"}"
                    } else {
                        "No prices logged"
                    },
                    background = c.panel,
                    contentColor = c.ink,
                )
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(c.ink))
                BoardCell(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    label = "COUNTRIES",
                    value = stats.countryCount.toString(),
                    caption = "${stats.regionCount} region${if (stats.regionCount == 1) "" else "s"} · ${stats.caskCount} cask${if (stats.caskCount == 1) "" else "s"}",
                    background = c.rust,
                    contentColor = c.onRust,
                )
            }
        }
    }
}

@Composable
private fun BoardCell(
    label: String,
    value: String,
    caption: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(background)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
            ),
            color = contentColor.copy(alpha = 0.78f),
            maxLines = 1,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 29.sp,
                lineHeight = 31.sp,
                letterSpacing = (-0.6).sp,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = contentColor.copy(alpha = 0.82f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Shared heading strip for insight panels. */
@Composable
private fun PanelHeader(title: String) {
    val c = LocalUpperCaskPalette.current
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = c.ink,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    )
    Rule(color = c.ink)
}

@Composable
private fun TopPoursPanel(
    topPours: List<WhiskeyLog>,
    onOpenLog: (String) -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeader(title = "TOP POURS")
            topPours.take(3).forEachIndexed { index, log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLog(log.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = c.rust,
                        modifier = Modifier.width(34.dp),
                    )
                    WhiskeyImage(
                        photoName = log.labelPhoto,
                        type = log.type,
                        modifier = Modifier
                            .width(42.dp)
                            .height(52.dp),
                        iconSize = 20.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = listOf(log.brand, log.type.label.uppercase(LocalLocale.current.platformLocale))
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = c.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    RatingBadge(rating = log.rating)
                }
                if (index < minOf(topPours.size, 3) - 1) {
                    Rule(thickness = 1.5.dp)
                }
            }
        }
    }
}

@Composable
private fun ScoringPanel(stats: ShelfStats) {
    val c = LocalUpperCaskPalette.current
    val total = stats.logCount.coerceAtLeast(1)
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeader(title = "HOW YOU SCORE")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                stats.ratingBands.forEach { (label, count) ->
                    LedgerBar(
                        label = label,
                        valueText = count.toString(),
                        fraction = count.toFloat() / total,
                        labelWidth = 84.dp,
                        fillColor = c.rust,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlavourPanel(stats: ShelfStats) {
    val c = LocalUpperCaskPalette.current
    val topFlavours = stats.flavourCounts.take(8)
    val maxCount = topFlavours.firstOrNull()?.second ?: 1
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeader(title = "FLAVOUR MAP")
            if (topFlavours.isEmpty()) {
                Text(
                    text = "No flavour tags yet. Add a few when you log a whiskey.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    topFlavours.forEach { (tag, count) ->
                        LedgerBar(
                            label = tag,
                            valueText = count.toString(),
                            fraction = count.toFloat() / maxCount,
                            labelWidth = 108.dp,
                            fillColor = c.sun,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StylesPanel(stats: ShelfStats) {
    val c = LocalUpperCaskPalette.current
    val total = stats.logCount.coerceAtLeast(1)
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeader(title = "STYLES & ORIGINS")
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                stats.typeCounts.forEach { (type, count) ->
                    LedgerBar(
                        label = type.label,
                        valueText = count.toString(),
                        fraction = count.toFloat() / total,
                        labelWidth = 92.dp,
                        fillColor = typePalette(type).background,
                    )
                }
            }
            Rule(thickness = 1.5.dp)
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                val parts = buildList {
                    if (stats.countryCount > 0) add("${stats.countryCount} countr${if (stats.countryCount == 1) "y" else "ies"}")
                    if (stats.regionCount > 0) add("${stats.regionCount} region${if (stats.regionCount == 1) "" else "s"}")
                    if (stats.caskCount > 0) add("${stats.caskCount} cask type${if (stats.caskCount == 1) "" else "s"}")
                }
                if (parts.isNotEmpty()) {
                    Text(
                        text = parts.joinToString(" · ").uppercase(LocalLocale.current.platformLocale),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, lineHeight = 17.sp),
                        color = c.ink,
                    )
                }
                if (stats.pricedLogCount > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${stats.bottlePriceCount} BOTTLE PRICE${if (stats.bottlePriceCount == 1) "" else "S"} · ${stats.drinkPriceCount} BAR POUR${if (stats.drinkPriceCount == 1) "" else "S"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, lineHeight = 17.sp),
                        color = c.inkMuted,
                    )
                }
            }
        }
    }
}
