package com.supplerhino.uppercask.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Liquor
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.supplerhino.uppercask.data.WhiskeyLog
import com.supplerhino.uppercask.data.colourLabel
import com.supplerhino.uppercask.data.formatAbv
import com.supplerhino.uppercask.data.formatAge
import com.supplerhino.uppercask.data.formatDate
import com.supplerhino.uppercask.data.formatMoney
import com.supplerhino.uppercask.data.formatScore
import com.supplerhino.uppercask.data.legsLabel
import com.supplerhino.uppercask.ui.components.ColourCompareDialog
import com.supplerhino.uppercask.ui.components.ColourSwatch
import com.supplerhino.uppercask.ui.components.ConfirmDialog
import com.supplerhino.uppercask.ui.components.EmptyState
import com.supplerhino.uppercask.ui.components.LedgerPanel
import com.supplerhino.uppercask.ui.components.PhotoViewerDialog
import com.supplerhino.uppercask.ui.components.RatingBar
import com.supplerhino.uppercask.ui.components.UpperCaskTopBar
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.SquareIconButton
import com.supplerhino.uppercask.ui.components.TagStamp
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.SectionLabel
import com.supplerhino.uppercask.ui.theme.Alegreya
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette

@Composable
fun LogDetailScreen(
    logId: String,
    data: AppData,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetColour: (String, Int) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    val locale = LocalLocale.current.platformLocale
    val log = data.logs.firstOrNull { it.id == logId }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var showCompare by remember { mutableStateOf(false) }
    var showPhoto by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        UpperCaskTopBar(
            title = "Whiskey log",
            onBack = onBack,
            actions = {
                if (log != null) {
                    SquareIconButton(
                        icon = if (log.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (log.isFavorite) "Remove from favourites" else "Add to favourites",
                        onClick = { onToggleFavorite(log.id) },
                        background = if (log.isFavorite) c.wax else c.panel,
                        tint = if (log.isFavorite) c.onWax else c.ink,
                    )
                    SquareIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Edit log",
                        onClick = { onEdit(log.id) },
                        background = c.brass,
                        tint = c.onBrass,
                    )
                }
            },
        )

        if (log == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Rounded.Liquor,
                    title = "Log not found",
                    body = "It may have been deleted. Head back to the shelf.",
                    actionLabel = "Back to the shelf",
                    onAction = onBack,
                )
            }
        } else {
            val hasPhoto = !log.labelPhoto.isNullOrBlank()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item(key = "hero") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(132.dp)
                                .height(170.dp)
                                .then(
                                    if (hasPhoto) Modifier.clickable { showPhoto = true } else Modifier,
                                ),
                        ) {
                            WhiskeyImage(
                                photoName = log.labelPhoto,
                                type = log.type,
                                modifier = Modifier.fillMaxSize(),
                                iconSize = 52.dp,
                                maxSizePx = 1200,
                                contentDescription = "Label photo of ${log.name}",
                            )
                            if (hasPhoto) {
                                Surface(
                                    onClick = { showPhoto = true },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .size(40.dp),
                                    shape = RectangleShape,
                                    color = c.ink,
                                    contentColor = c.canvas,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.ZoomIn,
                                            contentDescription = "View label photo full screen",
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.type.label.uppercase(locale),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = c.woodAccent,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = log.name,
                                style = MaterialTheme.typography.headlineLarge,
                                color = c.onWood,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = log.brand,
                                style = MaterialTheme.typography.titleMedium,
                                color = c.onWood,
                            )
                            val place = listOf(log.region, log.country)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                            if (place.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = place,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onWood,
                                )
                            }
                            if (log.isFavorite) {
                                Spacer(Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = c.woodAccent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "FAVOURITE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = c.woodAccent,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "glass") {
                    GlassPanel(log = log, onCompareColour = { showCompare = true })
                }

                if (log.notes.isNotBlank()) {
                    item(key = "notes") {
                        LedgerPanel(modifier = Modifier.fillMaxWidth(), shadow = false) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SectionLabel("Notes")
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = log.notes,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = Alegreya,
                                        fontSize = 17.sp,
                                        lineHeight = 26.sp,
                                    ),
                                    color = c.ink,
                                )
                            }
                        }
                    }
                }

                item(key = "facts") {
                    FactsPanel(log = log, currency = data.settings.currency)
                }

                item(key = "delete") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = { confirmDelete = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = c.woodAccent,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "DELETE THIS LOG",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AlegreyaSans,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = c.woodAccent,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPhoto && log?.labelPhoto != null) {
        PhotoViewerDialog(
            photoName = log.labelPhoto,
            onDismiss = { showPhoto = false },
        )
    }

    if (showCompare && log != null) {
        ColourCompareDialog(
            initialColour = log.colour ?: 40,
            onDismiss = { showCompare = false },
            onSave = { newColour ->
                onSetColour(log.id, newColour)
                showCompare = false
            },
        )
    }

    if (confirmDelete && log != null) {
        ConfirmDialog(
            title = "Delete this log?",
            message = "${log.name}, its notes and its label photo will be removed from this device. This can't be undone.",
            confirmLabel = "Delete log",
            destructive = true,
            onConfirm = {
                confirmDelete = false
                onDelete(log.id)
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlassPanel(
    log: WhiskeyLog,
    onCompareColour: () -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatScore(log.rating),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 64.sp,
                        lineHeight = 62.sp,
                        letterSpacing = (-1.5).sp,
                    ),
                    color = c.ink,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "/ 10",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.inkMuted,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            RatingBar(rating = log.rating, fillColor = c.wax)

            Spacer(Modifier.height(20.dp))
            Rule(color = c.ink)
            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                // Colour: an unset value is shown honestly as "Not recorded" and can
                // be added from the same full-screen compare tool used in the form.
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    val colour = log.colour
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (colour != null) {
                            ColourSwatch(colour = colour, modifier = Modifier.size(38.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(c.canvas)
                                    .border(2.dp, c.ink),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.inkMuted,
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            SectionLabel("Colour")
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = colour?.let { colourLabel(it) } ?: "Not recorded",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (colour == null) c.inkMuted else c.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        onClick = onCompareColour,
                        shape = RectangleShape,
                        color = c.brass,
                        contentColor = c.onBrass,
                        border = BorderStroke(2.dp, c.ink),
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (colour == null) "ADD COLOUR" else "COMPARE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AlegreyaSans,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(c.ink),
                )
                // Legs
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    val legs = log.legs
                    SectionLabel("Legs")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = legs?.let { legsLabel(it) } ?: "Not recorded",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (legs == null) c.inkMuted else c.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(c.canvas)
                            .border(2.dp, c.ink)
                            .padding(2.dp),
                    ) {
                        if (legs != null && legs > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((legs / 100f).coerceIn(0.02f, 1f))
                                    .fillMaxHeight()
                                    .background(c.brass),
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = legs?.let { "${it.toString().padStart(2, '0')} / 100" } ?: "—",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = c.inkMuted,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Rule(color = c.ink)
            Spacer(Modifier.height(14.dp))

            SectionLabel("Nose")
            Spacer(Modifier.height(8.dp))
            if (log.noseTags.isEmpty()) {
                Text(
                    text = "Not recorded",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted,
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    log.noseTags.forEach { tag -> TagStamp(text = tag) }
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionLabel("Flavour")
            Spacer(Modifier.height(8.dp))
            if (log.flavourTags.isEmpty()) {
                Text(
                    text = "Not recorded",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted,
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    log.flavourTags.forEach { tag ->
                        TagStamp(text = tag, background = c.brass, contentColor = c.onBrass)
                    }
                }
            }
        }
    }
}

private data class Fact(val label: String, val value: String)

@Composable
private fun FactsPanel(log: WhiskeyLog, currency: String) {
    val c = LocalUpperCaskPalette.current
    val locale = LocalLocale.current.platformLocale
    val facts = remember(log, currency, locale) {
        buildList {
            add(Fact("TYPE", log.type.label))
            add(Fact("AGE", if (log.ageYears == null || log.ageYears == 0) "NAS" else formatAge(log.ageYears)))
            log.abv?.let { add(Fact("ABV", formatAbv(it))) }
            if (log.caskTypes.isNotEmpty()) add(Fact("CASK", log.caskTypes.joinToString(", ")))
            if (log.country.isNotBlank()) add(Fact("COUNTRY", log.country))
            if (log.region.isNotBlank()) add(Fact("REGION", log.region))
            log.priceAmount?.let { add(Fact("PRICE", "${formatMoney(it, currency)} ${log.priceMode.shortLabel}")) }
            add(Fact("LOGGED", formatDate(log.createdAt).uppercase(locale)))
        }
    }

    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "THE WHISKEY",
                style = MaterialTheme.typography.headlineSmall,
                color = c.ink,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            )
            facts.forEach { fact ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(c.ink),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = fact.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = c.inkMuted,
                        modifier = Modifier
                            .width(88.dp)
                            .padding(top = 2.dp),
                    )
                    Text(
                        text = fact.value,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                        ),
                        color = c.ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
