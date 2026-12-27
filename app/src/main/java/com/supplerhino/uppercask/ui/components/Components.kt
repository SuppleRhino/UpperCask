package com.supplerhino.uppercask.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Liquor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.supplerhino.uppercask.R
import com.supplerhino.uppercask.data.PhotoStore
import com.supplerhino.uppercask.data.WhiskeyType
import com.supplerhino.uppercask.data.formatScore
import com.supplerhino.uppercask.ui.theme.Archivo
import com.supplerhino.uppercask.ui.theme.ArchivoBlack
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import java.util.Locale

// -----------------------------------------------------------------------------
// Rules and surfaces: sharp rectangles, 2dp ink borders, hard offset shadows
// -----------------------------------------------------------------------------

@Composable
fun Rule(
    modifier: Modifier = Modifier,
    color: Color = LocalUpperCaskPalette.current.ink,
    thickness: Dp = 2.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(color),
    )
}

/**
 * The basic building block of UpperCask: a square-cornered panel with a 2dp ink border
 * and an optional hard shadow, like a printed flash card laid on the page.
 */
@Composable
fun LedgerPanel(
    modifier: Modifier = Modifier,
    background: Color = LocalUpperCaskPalette.current.panel,
    shadow: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    val offset = if (shadow) 5.dp else 0.dp
    Box(
        modifier = modifier.padding(end = offset, bottom = offset),
    ) {
        if (shadow) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(offset, offset)
                    .background(c.shadow),
            )
        }
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                color = background,
                border = BorderStroke(2.dp, c.ink),
                content = content,
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                color = background,
                border = BorderStroke(2.dp, c.ink),
                content = content,
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Brand and headings
// -----------------------------------------------------------------------------

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true,
) {
    val c = LocalUpperCaskPalette.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_mark),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
        )
        if (showWordmark) {
            Text(
                text = "UPPERCASK",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = ArchivoBlack,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.4.sp,
                    fontSize = 21.sp,
                ),
                color = c.ink,
            )
        }
    }
}

/**
 * Big poster title for the three top-level screens. The optional meta line is real
 * data (counts), not a decorative eyebrow.
 */
@Composable
fun PosterTitle(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    Column(modifier = modifier) {
        Text(
            text = title.uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.displayMedium,
            color = c.ink,
        )
        if (!meta.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = meta.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.labelSmall,
                color = c.inkMuted,
            )
        }
    }
}

@Composable
fun UpperCaskTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalUpperCaskPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SquareIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.headlineSmall,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions,
            )
        }
        Rule()
    }
}

@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color? = null,
    tint: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = RectangleShape,
        color = background ?: c.panel,
        contentColor = tint ?: c.ink,
        border = BorderStroke(2.dp, c.ink),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun MiniIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = LocalUpperCaskPalette.current.ink,
    tint: Color = LocalUpperCaskPalette.current.canvas,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Buttons
// -----------------------------------------------------------------------------

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val c = LocalUpperCaskPalette.current
    val lift = if (enabled) 4.dp else 0.dp
    Box(modifier = modifier.height(52.dp).padding(end = lift, bottom = lift)) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(lift, lift)
                    .background(c.shadow),
            )
        }
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
            color = if (enabled) c.rust else c.panel,
            contentColor = if (enabled) c.onRust else c.inkMuted,
            border = BorderStroke(2.dp, if (enabled) c.ink else c.inkMuted),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val c = LocalUpperCaskPalette.current
    val lift = if (enabled) 4.dp else 0.dp
    Box(modifier = modifier.height(52.dp).padding(end = lift, bottom = lift)) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(lift, lift)
                    .background(c.shadow),
            )
        }
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
            color = c.panel,
            contentColor = if (enabled) c.ink else c.inkMuted.copy(alpha = 0.6f),
            border = BorderStroke(2.dp, if (enabled) c.ink else c.inkMuted.copy(alpha = 0.6f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Compact 48dp-high "Log" action used beside the brand mark on top-level screens. */
@Composable
fun LogCtaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Box(modifier = modifier.height(48.dp).padding(end = 3.dp, bottom = 3.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(3.dp, 3.dp)
                .background(c.shadow),
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxHeight(),
            shape = RectangleShape,
            color = c.rust,
            contentColor = c.onRust,
            border = BorderStroke(2.dp, c.ink),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "LOG",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Selectable chips and data stamps
// -----------------------------------------------------------------------------

/** Square-cornered selectable option. Selected options flip to solid ink. */
@Composable
fun UpperCaskChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val c = LocalUpperCaskPalette.current
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RectangleShape,
        color = if (selected) c.ink else c.panel,
        contentColor = if (selected) c.canvas else c.ink,
        border = BorderStroke(2.dp, c.ink),
    ) {
        Text(
            text = text,
            style = if (compact) {
                MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, letterSpacing = 0.sp)
            } else {
                MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp)
            },
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (compact) 9.dp else 13.dp,
                vertical = if (compact) 6.dp else 8.dp,
            ),
        )
    }
}

/** Non-interactive ledger stamp for recorded tags (nose, flavour, cask). */
@Composable
fun TagStamp(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    contentColor: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = modifier
            .background(background)
            .border(1.5.dp, contentColor ?: c.ink)
            .padding(horizontal = 7.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, letterSpacing = 0.2.sp),
            color = contentColor ?: c.ink,
            maxLines = 1,
        )
    }
}

// -----------------------------------------------------------------------------
// Text fields: flat bordered ledger inputs
// -----------------------------------------------------------------------------

/**
 * Flat, hard-bordered text field used across UpperCask.
 *
 * The value-based BasicTextField overload is used deliberately: every form in the app
 * keeps its draft in saveable string state and applies its own input filters. The
 * TextFieldState API would duplicate that state inside each field; when the forms move
 * to holder-based state this is the single place to migrate.
 */
@Suppress("DEPRECATION")
@Composable
fun UpperCaskTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    /** Screen-reader name when the visible label is blank (for example a search box). */
    accessibilityLabel: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    val announcedLabel = accessibilityLabel ?: label
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    // Focus and error states change both colour and border weight, so the cue does not
    // rely on colour alone. Labels sit outside the field, so they are exposed as its
    // accessible name and errors as its error text.
    val borderColor = when {
        isError -> c.rust
        focused -> c.ink
        else -> c.inkMuted
    }
    val borderWidth = if (isError || focused) 3.dp else 2.dp
    Column(modifier = modifier.alpha(if (enabled) 1f else 0.6f)) {
        if (label.isNotBlank()) {
            Text(
                text = label.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) c.rust else c.ink,
                modifier = Modifier.padding(bottom = 5.dp),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = c.ink,
                fontFamily = Archivo,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            maxLines = maxLines,
            cursorBrush = SolidColor(c.rust),
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    if (announcedLabel.isNotBlank()) contentDescription = announcedLabel
                    if (isError && !supportingText.isNullOrBlank()) error(supportingText)
                },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (singleLine) 48.dp else 0.dp)
                        .background(c.panel)
                        .border(borderWidth, borderColor)
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (singleLine) 8.dp else 12.dp,
                        ),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = c.ink,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(9.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = Archivo,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = c.inkMuted,
                                maxLines = if (singleLine) 1 else 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        CompositionLocalProvider(LocalContentColor provides c.ink) {
                            innerTextField()
                        }
                    }
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(8.dp))
                        CompositionLocalProvider(LocalContentColor provides c.ink) {
                            trailingIcon()
                        }
                    }
                }
            },
        )
        if (!supportingText.isNullOrBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = if (isError) c.rust else c.inkMuted,
            )
        }
    }
}

fun numericKeyboard(allowDecimal: Boolean = false): KeyboardOptions =
    KeyboardOptions(keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number)

/**
 * Shared Material slider wired to the modern SliderState API. Parent state stays the
 * source of truth: the effect below syncs external changes (for example restoring a
 * form draft) while dragging updates the parent through onValueChange.
 */
@Composable
fun LedgerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    accentColor: Color? = null,
    inactiveColor: Color? = null,
    contentDescription: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    val state = rememberSliderState(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        steps = steps,
        trackRange = valueRange,
    )
    LaunchedEffect(value, valueRange) {
        val target = value.coerceIn(valueRange.start, valueRange.endInclusive)
        if (state.value != target) state.value = target
    }
    val sliderModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }
    Slider(
        state = state,
        onValueChange = { onValueChange(it.coerceIn(valueRange.start, valueRange.endInclusive)) },
        modifier = sliderModifier,
        enabled = enabled,
        colors = SliderDefaults.colors(
            thumbColor = accentColor ?: c.rust,
            activeTrackColor = accentColor ?: c.rust,
            inactiveTrackColor = inactiveColor ?: c.ink.copy(alpha = 0.18f),
        ),
    )
}

/** Square Bauhaus toggle switch: solid ink when on, outlined paper when off. */
@Composable
fun LedgerToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Favourite",
) {
    val c = LocalUpperCaskPalette.current
    Surface(
        selected = checked,
        onClick = { onCheckedChange(!checked) },
        modifier = modifier
            .size(width = 64.dp, height = 48.dp)
            .semantics {
                this.contentDescription = contentDescription
                stateDescription = if (checked) "On" else "Off"
                role = Role.Switch
            },
        shape = RectangleShape,
        color = if (checked) c.ink else c.panel,
        border = BorderStroke(2.dp, c.ink),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(if (checked) c.sun else c.ink),
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Ratings and data bars
// -----------------------------------------------------------------------------

/** Compact "8.7 / 10" stamp with a solid ink number block. */
@Composable
fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
    suffix: String = " / 10",
) {
    val c = LocalUpperCaskPalette.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .background(c.ink)
                .padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
            Text(
                text = formatScore(rating),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = c.canvas,
            )
        }
        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = c.inkMuted,
            )
        }
    }
}

/** Square-ended progress bar. */
@Composable
fun RatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxValue: Double = 10.0,
    fillColor: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    val fraction = (rating / maxValue).toFloat().coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .background(c.panel)
            .border(2.dp, c.ink)
            .padding(2.dp),
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(fillColor ?: c.rust),
            )
        }
    }
}

/** Labelled horizontal data bar for insights screens. */
@Composable
fun LedgerBar(
    label: String,
    valueText: String,
    fraction: Float,
    modifier: Modifier = Modifier,
    labelWidth: Dp = 98.dp,
    fillColor: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = Archivo, fontWeight = FontWeight.Medium),
            color = c.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(labelWidth),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .background(c.canvas)
                .border(2.dp, c.ink)
                .padding(2.dp),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(fillColor ?: c.sun),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall,
            color = c.ink,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp),
        )
    }
}

// -----------------------------------------------------------------------------
// Flat geometric artwork, label photos and viewers
// -----------------------------------------------------------------------------

data class TypePalette(
    val background: Color,
    val accent: Color,
    val glyph: Color,
)

@Composable
fun typePalette(type: WhiskeyType): TypePalette {
    val c = LocalUpperCaskPalette.current
    return when (type) {
        WhiskeyType.SINGLE_MALT -> TypePalette(c.teal, c.sun, c.onTeal)
        WhiskeyType.BLEND -> TypePalette(c.sun, c.rust, c.onSun)
        WhiskeyType.BOURBON -> TypePalette(c.rust, c.sun, c.onRust)
        WhiskeyType.RYE -> TypePalette(c.olive, c.sun, c.onOlive)
        WhiskeyType.OTHER -> TypePalette(c.ink, c.sun, c.canvas)
    }
}

@Composable
fun WhiskeyArtwork(
    type: WhiskeyType,
    modifier: Modifier = Modifier,
    iconSize: Dp = 38.dp,
) {
    val palette = typePalette(type)
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = modifier
            .background(palette.background)
            .border(2.dp, c.ink),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
            drawCircle(
                color = palette.accent,
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.86f, size.height * 0.20f),
            )
            drawRect(
                color = palette.accent,
                topLeft = Offset(0f, size.height * 0.78f),
                size = Size(size.width * 0.40f, size.height * 0.22f),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Liquor,
            contentDescription = null,
            tint = palette.glyph,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun rememberPhotoBitmap(photoName: String?, maxSizePx: Int = 1000): ImageBitmap? {
    val context = LocalContext.current
    val store = remember(context) { PhotoStore(context) }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photoName, maxSizePx) {
        value = if (photoName.isNullOrBlank()) null else store.loadImageBitmap(photoName, maxSizePx)
    }
    return bitmap
}

/**
 * Shows the user's label photo when there is one, falling back to flat geometric
 * artwork in the whiskey type's colours.
 */
@Composable
fun WhiskeyImage(
    photoName: String?,
    type: WhiskeyType,
    modifier: Modifier = Modifier,
    iconSize: Dp = 38.dp,
    maxSizePx: Int = 1000,
    contentDescription: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    if (photoName.isNullOrBlank()) {
        WhiskeyArtwork(type = type, modifier = modifier, iconSize = iconSize)
        return
    }
    val bitmap = rememberPhotoBitmap(photoName, maxSizePx)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RectangleShape)
                .border(2.dp, c.ink),
        )
    } else {
        WhiskeyArtwork(type = type, modifier = modifier, iconSize = iconSize)
    }
}

/** Full-screen viewer for reading a label photo. */
@Composable
fun PhotoViewerDialog(
    photoName: String,
    onDismiss: () -> Unit,
) {
    val bitmap = rememberPhotoBitmap(photoName, 1600)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF11100D)),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Label photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                )
            }
            Surface(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(42.dp),
                shape = RectangleShape,
                color = Color(0xFF11100D),
                contentColor = Color(0xFFFFF9EC),
                border = BorderStroke(2.dp, Color(0xFFFFF9EC)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close photo",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Geometric tile, empty states and dialogs
// -----------------------------------------------------------------------------

@Composable
fun GeometricTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    background: Color = LocalUpperCaskPalette.current.sun,
    accent: Color = LocalUpperCaskPalette.current.rust,
    secondary: Color = LocalUpperCaskPalette.current.teal,
    iconTint: Color = LocalUpperCaskPalette.current.ink,
    iconSize: Dp = 44.dp,
) {
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = modifier
            .size(108.dp)
            .padding(end = 5.dp, bottom = 5.dp),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(5.dp, 5.dp)
                .background(c.shadow),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .border(2.dp, c.ink),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                drawCircle(
                    color = accent,
                    radius = size.minDimension * 0.30f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                )
                drawRect(
                    color = secondary,
                    topLeft = Offset(0f, size.height * 0.76f),
                    size = Size(size.width * 0.42f, size.height * 0.24f),
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = LocalUpperCaskPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GeometricTile(icon = icon)
        Spacer(Modifier.height(24.dp))
        Text(
            text = title.uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.headlineMedium,
            color = c.ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = c.inkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(22.dp))
            PrimaryButton(
                text = actionLabel,
                onClick = onAction,
                icon = actionIcon ?: Icons.Rounded.Liquor,
                modifier = Modifier.fillMaxWidth(0.86f),
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    dismissLabel: String = "Cancel",
) {
    val c = LocalUpperCaskPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.panel,
        titleContentColor = c.ink,
        textContentColor = c.inkMuted,
        shape = RectangleShape,
        title = { Text(text = title.uppercase(LocalLocale.current.platformLocale), style = MaterialTheme.typography.headlineSmall) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel.uppercase(LocalLocale.current.platformLocale),
                    color = if (destructive) c.rust else c.ink,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissLabel.uppercase(LocalLocale.current.platformLocale),
                    color = c.inkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                )
            }
        },
    )
}

/** Small monospaced section caption. Use sparingly: only where a label adds meaning. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val c = LocalUpperCaskPalette.current
    Text(
        text = text.uppercase(LocalLocale.current.platformLocale),
        style = MaterialTheme.typography.labelSmall,
        color = c.inkMuted,
        modifier = modifier,
    )
}


