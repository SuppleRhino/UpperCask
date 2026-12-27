package com.supplerhino.uppercask.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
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
import com.supplerhino.uppercask.ui.components.RatingSeal
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.ScoreSeal
import com.supplerhino.uppercask.ui.components.SectionLabel
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.typePalette
import com.supplerhino.uppercask.ui.theme.Alegreya
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import java.util.Locale

@Composable
fun InsightsScreen(
    data: AppData,
    onLogWhiskey: () -> Unit,
    onOpenLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = remember(data) { data.shelfStats() }
    val meta = if (stats.logCount == 0) {
        "No data yet"
    } else {
        val logs = if (stats.logCount == 1) "1 LOG" else "${stats.logCount} LOGS"
        val countries = if (stats.countryCount == 1) "1 COUNTRY" else "${stats.countryCount} COUNTRIES"
        "$logs  ·  AVG ${formatScore(stats.averageRating)}  ·  $countries"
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
                Spacer(Modifier.height(26.dp))
                PosterTitle(
                    title = "Insights",
                    overline = "The ledger in numbers",
                    meta = meta,
                )
            }
        }

        if (stats.logCount == 0) {
            item(key = "empty") {
                EmptyState(
                    title = "No data yet",
                    body = "Log a whiskey with a rating and a few flavour tags. Your patterns will appear here.",
                    actionLabel = "Log a whiskey",
                    actionIcon = Icons.Rounded.Add,
                    onAction = onLogWhiskey,
                )
            }
        } else {
            item(key = "stats") { StatsMasthead(stats, data.settings.currency) }
            item(key = "top") { TopPoursPanel(stats.topPours, onOpenLog) }
            item(key = "scoring") { ScoringPanel(stats) }
            item(key = "flavours") { FlavourPanel(stats) }
            item(key = "styles") { StylesPanel(stats) }
        }
    }
}

/**
 * Ledger cover for Insights: total logs and average-score seal on top, a spending strip
 * beneath — the same label grammar as the shelf masthead.
 */
@Composable
private fun StatsMasthead(stats: ShelfStats, currency: String) {
    val c = LocalUpperCaskPalette.current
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
                            fontSize = 84.sp,
                            lineHeight = 82.sp,
                            letterSpacing = (-1.8).sp,
                        ),
                        color = c.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${plural(stats.favouriteCount, "favourite")} · ${plural(stats.countryCount, "country")} explored",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = Alegreya,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp,
                        ),
                        color = c.inkMuted,
                    )
                }
                ScoreSeal(rating = stats.averageRating, label = "Avg rating", size = 136.dp)
            }
            Rule(color = c.brass.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 18.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatCell(
                    modifier = Modifier.weight(1.35f),
                    label = "Total spent",
                    value = if (stats.pricedLogCount > 0) formatMoneyCompact(stats.totalSpent, currency) else "—",
                )
                StatDivider()
                StatCell(
                    modifier = Modifier.weight(1f),
                    label = "Bottle prices",
                    value = stats.bottlePriceCount.toString(),
                )
                StatDivider()
                StatCell(
                    modifier = Modifier.weight(1f),
                    label = "Bar pours",
                    value = stats.drinkPriceCount.toString(),
                )
            }
        }
    }
}

@Composable
private fun StatDivider() {
    val c = LocalUpperCaskPalette.current
    Box(modifier = Modifier.width(1.dp).height(36.dp).background(c.brass.copy(alpha = 0.6f)))
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        SectionLabel(text = label, color = c.inkMuted)
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = Alegreya,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                lineHeight = 27.sp,
            ),
            color = c.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Panel masthead: a Didone title over a brass hairline. */
@Composable
private fun PanelHeader(title: String) {
    val c = LocalUpperCaskPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = c.ink,
        )
        Spacer(Modifier.height(10.dp))
        Rule(color = c.brass.copy(alpha = 0.65f))
    }
}

@Composable
private fun TopPoursPanel(
    topPours: List<WhiskeyLog>,
    onOpenLog: (String) -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeader(title = "Top pours")
            topPours.take(3).forEachIndexed { index, log ->
                if (index > 0) {
                    Rule(color = c.brass.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 16.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onOpenLog(log.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = Alegreya,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = c.wax,
                        modifier = Modifier.width(32.dp),
                    )
                    Box(
                        modifier = Modifier
                            .background(c.canvas, RoundedCornerShape(3.dp))
                            .border(1.dp, c.brass, RoundedCornerShape(3.dp))
                            .padding(3.dp),
                    ) {
                        WhiskeyImage(
                            photoName = log.labelPhoto,
                            type = log.type,
                            modifier = Modifier.width(42.dp).height(52.dp),
                            iconSize = 20.dp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = Alegreya,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                            ),
                            color = c.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = listOf(log.brand, log.type.label)
                                .filter { it.isNotBlank() }
                                .joinToString(" · ")
                                .uppercase(LocalLocale.current.platformLocale),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AlegreyaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 7.5.sp,
                                letterSpacing = 1.0.sp,
                                lineHeight = 11.sp,
                            ),
                            color = c.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    RatingSeal(rating = log.rating, size = 46.dp)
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
            PanelHeader(title = "How you score")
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
                        fillColor = c.wax,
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
            PanelHeader(title = "Flavour map")
            if (topFlavours.isEmpty()) {
                Text(
                    text = "No flavour tags yet. Add a few when you log a whiskey.",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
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
                            fillColor = c.green,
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
            PanelHeader(title = "Styles & origins")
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
            Rule(color = c.brass.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                val parts = buildList {
                    if (stats.countryCount > 0) add(plural(stats.countryCount, "country"))
                    if (stats.regionCount > 0) add(plural(stats.regionCount, "region"))
                    if (stats.caskCount > 0) add(plural(stats.caskCount, "cask type"))
                }
                if (parts.isNotEmpty()) {
                    Text(
                        text = parts.joinToString("  ·  ").uppercase(LocalLocale.current.platformLocale),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.3.sp,
                            lineHeight = 14.sp,
                        ),
                        color = c.ink,
                    )
                }
                if (stats.pricedLogCount > 0) {
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "${plural(stats.bottlePriceCount, "bottle price").uppercase(LocalLocale.current.platformLocale)}  ·  ${plural(stats.drinkPriceCount, "bar pour").uppercase(LocalLocale.current.platformLocale)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.sp,
                            lineHeight = 14.sp,
                        ),
                        color = c.inkMuted,
                    )
                }
            }
        }
    }
}

private fun plural(count: Int, noun: String): String = "$count $noun${if (count == 1) "" else "s"}"
