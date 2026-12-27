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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.text.font.FontStyle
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
import com.supplerhino.uppercask.ui.theme.Alegreya
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.GrandHotel
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import com.supplerhino.uppercask.ui.theme.Rye
import java.util.Locale

// -----------------------------------------------------------------------------
// Shared shapes: ticket-cut buttons and chips, softly rounded label panels
// -----------------------------------------------------------------------------

val ButtonCutShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp)
val ChipCutShape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp)
val StampCutShape = CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp)
val FieldCutShape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp)
val PanelShape = RoundedCornerShape(4.dp)

// -----------------------------------------------------------------------------
// Logo: the UC Cask Seal
// -----------------------------------------------------------------------------

/**
 * UpperCask's mark, drawn as a vector so it stays crisp at every size.
 *
 *  - U: two uprights joined by a rounded bowl — the letter U and a tasting glass.
 *  - C: an open copper arc wrapped around the U like a cask hoop.
 *  - Drop: a single amber drop of whiskey resting in the bowl of the U.
 *
 * The default palette is the Slate seal used in the header and launcher. Pass
 * other colour sets for the wax stamp (see [LedgerToggle]).
 */
@Composable
fun CaskSeal(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    sealColor: Color = Color(0xFF1B3644),
    ringColor: Color = Color(0xFFD8A25C),
    uColor: Color = Color(0xFFF6EBDD),
    cColor: Color = Color(0xFFD8A25C),
    dropColor: Color = Color(0xFFD8A25C),
    contentDescription: String? = "UpperCask cask seal",
) {
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    Canvas(modifier = modifier.size(size).then(semanticsModifier)) {
        val s = this.size.minDimension / 120f
        fun o(x: Float, y: Float) = Offset(x * s, y * s)
        val center = o(60f, 60f)

        drawCircle(color = sealColor, radius = 58f * s, center = center)
        drawCircle(color = ringColor, radius = 53f * s, center = center, style = Stroke(width = 2.4f * s))

        // U — glass bowl
        val u = Path().apply {
            moveTo(38f * s, 31f * s)
            lineTo(38f * s, 64f * s)
            arcTo(Rect(38f * s, 52f * s, 62f * s, 76f * s), 180f, -180f, false)
            lineTo(62f * s, 31f * s)
        }
        drawPath(
            path = u,
            color = uColor,
            style = Stroke(width = 8.5f * s, cap = StrokeCap.Butt, join = StrokeJoin.Round),
        )

        // C — cask hoop arcing over the top, around the left and under the U
        drawArc(
            color = cColor,
            startAngle = -53.13f,
            sweepAngle = -253.74f,
            useCenter = false,
            topLeft = Offset(52f * s, 34f * s),
            size = Size(40f * s, 40f * s),
            style = Stroke(width = 7.5f * s, cap = StrokeCap.Butt),
        )

        // Whiskey drop
        val drop = Path().apply {
            moveTo(46f * s, 55f * s)
            cubicTo(43.5f * s, 59f * s, 41f * s, 62.5f * s, 41f * s, 65.5f * s)
            cubicTo(41f * s, 68.3f * s, 43.2f * s, 70.5f * s, 46f * s, 70.5f * s)
            cubicTo(48.8f * s, 70.5f * s, 51f * s, 68.3f * s, 51f * s, 65.5f * s)
            cubicTo(51f * s, 62.5f * s, 48.5f * s, 59f * s, 46f * s, 55f * s)
            close()
        }
        drawPath(path = drop, color = dropColor)
    }
}

@Composable
fun WaxCaskSeal(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    contentDescription: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    CaskSeal(
        modifier = modifier,
        size = size,
        sealColor = c.wax,
        ringColor = c.brass,
        uColor = c.onWax,
        cColor = c.onWax,
        dropColor = c.brass,
        contentDescription = contentDescription,
    )
}

// -----------------------------------------------------------------------------
// Rules and label panels
// -----------------------------------------------------------------------------

@Composable
fun Rule(
    modifier: Modifier = Modifier,
    color: Color = LocalUpperCaskPalette.current.brass,
    thickness: Dp = 1.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(color),
    )
}

/** Hairline brass rule with a small diamond at its centre, like a label ornament. */
@Composable
fun OrnamentRule(
    modifier: Modifier = Modifier,
    color: Color = LocalUpperCaskPalette.current.brass,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f).height(1.dp).background(color))
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(5.dp)
                .background(color)
                .then(Modifier),
        )
        Box(modifier = Modifier.weight(1f).height(1.dp).background(color))
    }
}

/**
 * Heritage label panel: a softly rounded sheet with an ink border, an inner brass
 * hairline frame, tiny corner ornaments and a hard offset shadow.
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
    val framedContent: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
            // Inner frame sits at a 5dp inset, outside the 14-16dp content padding.
            Canvas(modifier = Modifier.matchParentSize()) {
                // Faint paper fibres so the label stock reads as stock, not flat fill.
                val fibre = c.ink.copy(alpha = 0.035f)
                var fy = 7.dp.toPx()
                var row = 0
                while (fy < size.height) {
                    drawLine(
                        color = fibre,
                        start = Offset(0f, fy),
                        end = Offset(size.width, fy + ((row % 3) - 1) * 0.8f),
                        strokeWidth = 0.7.dp.toPx(),
                    )
                    fy += 5.5.dp.toPx()
                    row++
                }
                // Inner brass rule, inset from the ink border, plus stamped corner pips.
                val inset = 5.dp.toPx()
                val stroke = 1.dp.toPx()
                drawRect(
                    color = c.brass.copy(alpha = 0.62f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    style = Stroke(width = stroke),
                )
                val ornament = 2.2.dp.toPx()
                val points = listOf(
                    Offset(inset, inset),
                    Offset(size.width - inset, inset),
                    Offset(inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset),
                )
                points.forEach { p ->
                    val path = Path().apply {
                        moveTo(p.x, p.y - ornament)
                        lineTo(p.x + ornament, p.y)
                        lineTo(p.x, p.y + ornament)
                        lineTo(p.x - ornament, p.y)
                        close()
                    }
                    drawPath(path, c.brass)
                }
            }
        }
    }
    Box(modifier = modifier.padding(end = offset, bottom = offset)) {
        if (shadow) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(offset, offset)
                    .background(c.shadow, PanelShape),
            )
        }
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = PanelShape,
                color = background,
                border = BorderStroke(1.5.dp, c.ink),
                content = framedContent,
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PanelShape,
                color = background,
                border = BorderStroke(1.5.dp, c.ink),
                content = framedContent,
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Brand, headings and top bar
// -----------------------------------------------------------------------------

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        CaskSeal(size = 44.dp)
        Column {
            Text(
                text = "UPPERCASK",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = Rye,
                    fontWeight = FontWeight.Normal,
                    fontSize = 21.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.5.sp,
                ),
                color = c.onWood,
                maxLines = 1,
            )
            Text(
                text = "WHISKEY LEDGER",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 2.6.sp,
                ),
                color = c.woodAccent,
                maxLines = 1,
            )
        }
    }
}

/**
 * Editorial page title: a small-caps overline, a Didone roman + italic display
 * title, and an optional functional meta line (counts, version).
 */
@Composable
fun PosterTitle(
    title: String,
    modifier: Modifier = Modifier,
    accent: String? = null,
    overline: String? = null,
    meta: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    Column(modifier = modifier) {
        if (!overline.isNullOrBlank()) {
            SectionLabel(text = overline, color = c.woodAccent, modifier = Modifier.padding(bottom = 6.dp))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = c.onWood,
            )
            if (!accent.isNullOrBlank()) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = accent,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = GrandHotel,
                        fontWeight = FontWeight.Normal,
                        fontSize = 40.sp,
                        lineHeight = 44.sp,
                        letterSpacing = 0.sp,
                    ),
                    color = c.woodAccent,
                    modifier = Modifier.padding(bottom = 1.dp),
                )
            }
        }
        if (!meta.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(22.dp).height(1.5.dp).background(c.woodAccent.copy(alpha = 0.7f)))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = meta.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AlegreyaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp,
                        lineHeight = 13.sp,
                    ),
                    color = c.onWood,
                )
            }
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
                .height(68.dp)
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
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 1.9.sp,
                ),
                color = c.onWood,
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
        OrnamentRule(modifier = Modifier.padding(horizontal = 16.dp))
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
        shape = ButtonCutShape,
        color = background ?: c.panel,
        contentColor = tint ?: c.ink,
        border = BorderStroke(1.5.dp, c.brass),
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
    background: Color = LocalUpperCaskPalette.current.wax,
    tint: Color = LocalUpperCaskPalette.current.onWax,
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
                .background(background, StampCutShape),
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
                    .background(c.shadow, ButtonCutShape),
            )
        }
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = ButtonCutShape,
            color = if (enabled) c.wax else c.panel,
            contentColor = if (enabled) c.onWax else c.inkMuted,
            border = BorderStroke(1.dp, if (enabled) c.brass else c.inkMuted.copy(alpha = 0.6f)),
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
                    Spacer(Modifier.width(9.dp))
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
    val lift = if (enabled) 3.dp else 0.dp
    Box(modifier = modifier.height(52.dp).padding(end = lift, bottom = lift)) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(lift, lift)
                    .background(c.shadow, ButtonCutShape),
            )
        }
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = ButtonCutShape,
            color = c.panel,
            contentColor = if (enabled) c.ink else c.inkMuted.copy(alpha = 0.65f),
            border = BorderStroke(1.5.dp, if (enabled) c.inkMuted else c.inkMuted.copy(alpha = 0.5f)),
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
                    Spacer(Modifier.width(9.dp))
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
                .background(c.shadow, ButtonCutShape),
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxHeight(),
            shape = ButtonCutShape,
            color = c.wax,
            contentColor = c.onWax,
            border = BorderStroke(1.dp, c.brass),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    text = "LOG",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, letterSpacing = 1.6.sp),
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Selectable chips and data stamps
// -----------------------------------------------------------------------------

/** Cut-corner letterpress chip. Selected chips are filled with the theme's primary accent. */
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
        shape = ChipCutShape,
        color = if (selected) c.wax else c.panel,
        contentColor = if (selected) c.onWax else c.ink,
        border = BorderStroke(if (selected) 1.dp else 1.5.dp, if (selected) c.brass else c.inkMuted),
    ) {
        Text(
            text = text.uppercase(LocalLocale.current.platformLocale),
            style = if (compact) {
                MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp, letterSpacing = 0.8.sp)
            } else {
                MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, letterSpacing = 1.0.sp)
            },
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (compact) 9.dp else 12.dp,
                vertical = if (compact) 6.dp else 8.dp,
            ),
        )
    }
}

/** Non-interactive letterpress stamp for recorded tags (nose, flavour). */
@Composable
fun TagStamp(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    contentColor: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    val fg = contentColor ?: c.ink
    Box(
        modifier = modifier
            .background(background, StampCutShape)
            .border(1.dp, if (background == Color.Transparent) fg.copy(alpha = 0.7f) else fg.copy(alpha = 0.35f), StampCutShape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(
            text = text.uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AlegreyaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 0.9.sp,
                lineHeight = 11.sp,
            ),
            color = fg,
            maxLines = 1,
        )
    }
}

// -----------------------------------------------------------------------------
// Text fields: label-stock inputs with cut corners
// -----------------------------------------------------------------------------

/**
 * Heritage form field used across UpperCask.
 *
 * The value-based BasicTextField overload is used deliberately: every form keeps its
 * draft in saveable string state and applies its own filters. TextFieldState would
 * duplicate that state inside each field; this wrapper is the single place to migrate.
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
    accessibilityLabel: String? = null,
) {
    val c = LocalUpperCaskPalette.current
    val errorColor = MaterialTheme.colorScheme.error
    val announcedLabel = accessibilityLabel ?: label
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        isError -> errorColor
        focused -> c.wax
        else -> c.inkMuted
    }
    val borderWidth = if (isError || focused) 2.dp else 1.5.dp
    Column(modifier = modifier.alpha(if (enabled) 1f else 0.6f)) {
        if (label.isNotBlank()) {
            Text(
                text = label.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.3.sp,
                    lineHeight = 13.sp,
                ),
                color = if (isError) errorColor else c.inkMuted,
                modifier = Modifier.padding(bottom = 5.dp),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = c.ink,
                fontFamily = AlegreyaSans,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
            ),
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            maxLines = maxLines,
            cursorBrush = SolidColor(c.wax),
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
                        .background(c.panel, FieldCutShape)
                        .border(borderWidth, borderColor, FieldCutShape)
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
                            tint = c.inkMuted,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(9.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AlegreyaSans,
                                    fontSize = 14.5.sp,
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
                color = if (isError) errorColor else c.inkMuted,
            )
        }
    }
}

fun numericKeyboard(allowDecimal: Boolean = false): KeyboardOptions =
    KeyboardOptions(keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number)

/**
 * Shared Material slider wired to the SliderState API. Parent state stays the source
 * of truth; the effect syncs external changes while dragging calls onValueChange.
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
            thumbColor = accentColor ?: c.wax,
            activeTrackColor = accentColor ?: c.wax,
            inactiveTrackColor = inactiveColor ?: c.ink.copy(alpha = 0.18f),
        ),
    )
}

/**
 * Wax-seal favourite toggle: an unsealed ghost stamp when off, a full wax seal with
 * brass UC when on. Exposes Switch semantics and keeps a 52dp target.
 */
@Composable
fun LedgerToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Favourite",
) {
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) }
            .semantics {
                this.contentDescription = contentDescription
                stateDescription = if (checked) "Sealed as favourite" else "Not sealed"
                role = Role.Switch
            },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            WaxCaskSeal(size = 52.dp, contentDescription = null)
        } else {
            CaskSeal(
                size = 52.dp,
                sealColor = c.panel,
                ringColor = c.inkMuted,
                uColor = c.inkMuted,
                cColor = c.inkMuted,
                dropColor = c.inkMuted,
                contentDescription = null,
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Ratings, seals and etched data bars
// -----------------------------------------------------------------------------

/** Round score medallion used on labels and detail pages. */
@Composable
fun ScoreSeal(
    rating: Double?,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    label: String = "RATING",
) {
    val c = LocalUpperCaskPalette.current
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 2.dp.toPx()
            val radius = this.size.minDimension / 2f - stroke
            drawCircle(color = c.panel, radius = radius, center = center)
            drawCircle(color = c.brass, radius = radius, center = center, style = Stroke(width = stroke))
            drawCircle(
                color = c.wax.copy(alpha = 0.55f),
                radius = radius - 5.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 1.4.sp,
                    lineHeight = 11.sp,
                ),
                color = c.wax,
            )
            Text(
                text = formatScore(rating),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Alegreya,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.35f).sp,
                    lineHeight = (size.value * 0.35f).sp,
                    letterSpacing = (-0.5).sp,
                ),
                color = c.ink,
            )
            Text(
                text = "/ 10",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.sp,
                ),
                color = c.inkMuted,
            )
        }
    }
}

/** Compact seal for shelf cards and top-pour rows. */
@Composable
fun RatingSeal(
    rating: Double?,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
) {
    val c = LocalUpperCaskPalette.current
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 1.5.dp.toPx()
            val radius = this.size.minDimension / 2f - stroke
            drawCircle(color = c.panel, radius = radius, center = center)
            drawCircle(color = c.brass, radius = radius, center = center, style = Stroke(width = stroke))
            drawCircle(
                color = c.wax.copy(alpha = 0.45f),
                radius = radius - 3.dp.toPx(),
                center = center,
                style = Stroke(width = 0.8.dp.toPx()),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatScore(rating),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = Alegreya,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.4f).sp,
                    lineHeight = (size.value * 0.4f).sp,
                ),
                color = c.ink,
            )
            Text(
                text = "RATING",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 5.5.sp,
                    letterSpacing = 0.8.sp,
                    lineHeight = 7.sp,
                ),
                color = c.wax,
            )
        }
    }
}

/** Compact score stamp kept for dense lists such as top pours. */
@Composable
fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
    suffix: String = " / 10",
) {
    val c = LocalUpperCaskPalette.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = formatScore(rating),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = Alegreya,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            ),
            color = c.ink,
        )
        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Normal),
                color = c.inkMuted,
            )
        }
    }
}

/**
 * Etched copper gauge: a paper track with a coloured fill and measuring ticks at every
 * tenth, echoing the engraved scales on a distiller's hydrometer.
 */
@Composable
fun RatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxValue: Double = 10.0,
    fillColor: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    val fraction = (rating / maxValue).toFloat().coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
            .semantics {
                contentDescription = "Score gauge, ${formatScore(rating)} out of ${maxValue.toInt()}"
            },
    ) {
        val w = size.width
        val h = size.height
        drawRect(color = c.canvas, size = Size(w, h))
        if (fraction > 0f) {
            drawRect(color = fillColor ?: c.wax, size = Size(w * fraction, h))
        }
        for (index in 1..9) {
            val x = w * index / 10f
            drawLine(
                color = c.ink.copy(alpha = if (index / 10f <= fraction) 0.45f else 0.28f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1.dp.toPx(),
            )
        }
        drawRect(color = c.inkMuted, style = Stroke(width = 1.dp.toPx()))
    }
}

/** Labelled horizontal data bar for insights panels. */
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
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Medium),
            color = c.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(labelWidth),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .background(c.canvas)
                .border(1.dp, c.inkMuted)
                .padding(1.5.dp),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(fillColor ?: c.wax),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans),
            color = c.ink,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp),
        )
    }
}

// -----------------------------------------------------------------------------
// Geometric artwork, label photos and viewers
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
        WhiskeyType.SINGLE_MALT -> TypePalette(c.green, c.brass, c.onGreen)
        WhiskeyType.BLEND -> TypePalette(c.brass, c.wax, c.onBrass)
        WhiskeyType.BOURBON -> TypePalette(c.wax, c.brass, c.onWax)
        WhiskeyType.RYE -> TypePalette(c.olive, c.brass, c.onOlive)
        WhiskeyType.OTHER -> TypePalette(c.ink, c.brass, c.canvas)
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
            .background(palette.background, RoundedCornerShape(3.dp))
            .border(1.5.dp, c.ink, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
            // Two label-like arcs and a block: a tiny abstract bottle label.
            drawCircle(
                color = palette.accent,
                radius = size.minDimension * 0.40f,
                center = Offset(size.width * 0.88f, size.height * 0.16f),
            )
            drawRect(
                color = palette.accent,
                topLeft = Offset(0f, size.height * 0.80f),
                size = Size(size.width * 0.42f, size.height * 0.20f),
            )
            val lineColor = palette.glyph.copy(alpha = 0.22f)
            drawLine(
                color = lineColor,
                start = Offset(size.width * 0.15f, size.height * 0.18f),
                end = Offset(size.width * 0.15f, size.height * 0.82f),
                strokeWidth = 1.dp.toPx(),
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
 * Shows the user's label photo when there is one, falling back to heritage-coloured
 * geometric artwork. The image is clipped to a soft label corner and ink-framed.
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
                .clip(RoundedCornerShape(3.dp))
                .border(1.5.dp, c.ink, RoundedCornerShape(3.dp)),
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
    val slate = Color(0xFF0B1B22)
    val cream = Color(0xFFF6EBDD)
    val brass = Color(0xFFD8A25C)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(slate),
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
                    .size(48.dp),
                shape = ButtonCutShape,
                color = slate,
                contentColor = cream,
                border = BorderStroke(1.5.dp, brass),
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
// Empty states and dialogs
// -----------------------------------------------------------------------------

@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") icon: ImageVector? = null,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = LocalUpperCaskPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CaskSeal(size = 112.dp)
        Spacer(Modifier.height(24.dp))
        SectionLabel(text = title, color = c.woodAccent, modifier = Modifier.padding(bottom = 10.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = Alegreya,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                fontSize = 21.sp,
                lineHeight = 29.sp,
            ),
            color = c.onWood,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = actionLabel,
                onClick = onAction,
                icon = actionIcon ?: Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth(0.88f),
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
        shape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp),
        title = {
            Text(
                text = title.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 1.6.sp,
                ),
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AlegreyaSans),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (destructive) MaterialTheme.colorScheme.error else c.wax,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissLabel.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = c.inkMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

/** Small inscriptional label used for overlines and panel captions. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val c = LocalUpperCaskPalette.current
    Text(
        text = text.uppercase(LocalLocale.current.platformLocale),
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = AlegreyaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            letterSpacing = 1.8.sp,
            lineHeight = 13.sp,
        ),
        color = color ?: c.wax,
        modifier = modifier,
    )
}
