package com.supplerhino.uppercask.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.supplerhino.uppercask.data.colourLabel
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import kotlin.math.roundToInt

/**
 * Whiskey colour scale: clear -> pale straw -> gold -> amber -> deep amber -> copper -> mahogany.
 * The gradient is data, not decoration: it is the scale the taster is matching against.
 */
val ColourScaleStops: List<Pair<Float, Color>> = listOf(
    0.00f to Color(0xFFF4EFE6),
    0.15f to Color(0xFFF0D993),
    0.35f to Color(0xFFE3B452),
    0.55f to Color(0xFFCB8434),
    0.72f to Color(0xFFA85B25),
    0.86f to Color(0xFF7D3B19),
    1.00f to Color(0xFF3D1B0E),
)

fun whiskyColourAt(value: Int): Color {
    val fraction = value.coerceIn(0, 100) / 100f
    for (index in 0 until ColourScaleStops.lastIndex) {
        val (startPosition, startColor) = ColourScaleStops[index]
        val (endPosition, endColor) = ColourScaleStops[index + 1]
        if (fraction <= endPosition) {
            val local = ((fraction - startPosition) / (endPosition - startPosition)).coerceIn(0f, 1f)
            return lerp(startColor, endColor, local)
        }
    }
    return ColourScaleStops.last().second
}

/** Flat colour chip with an ink frame. */
@Composable
fun ColourSwatch(
    colour: Int,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = modifier
            .background(whiskyColourAt(colour))
            .border(2.dp, c.ink),
    )
}

/**
 * Horizontal slider whose track is the whiskey colour spectrum itself. Taps and drags
 * move a rectangular label-tab handle; accessible progress actions are exposed too.
 */
@Composable
fun ColourGradientSlider(
    value: Int?,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    val clamped = value?.coerceIn(0, 100)
    val fraction = clamped?.div(100f)
    val selected = clamped?.let { whiskyColourAt(it) }
    val currentOnChange by rememberUpdatedState(onChange)
    val density = LocalDensity.current
    val padX = with(density) { 15.dp.toPx() }
    val trackHeightPx = with(density) { 22.dp.toPx() }
    val handleHalfWidth = with(density) { 7.dp.toPx() }
    val handleHeight = with(density) { 34.dp.toPx() }
    val borderColor = c.ink
    val handleFill = c.panel

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .semantics {
                contentDescription = if (clamped == null) {
                    "Whiskey colour, not recorded"
                } else {
                    "Whiskey colour, ${colourLabel(clamped)}"
                }
                progressBarRangeInfo = ProgressBarRangeInfo(fraction ?: 0f, 0f..1f)
                setProgress { target ->
                    currentOnChange((target.coerceIn(0f, 1f) * 100f).roundToInt())
                    true
                }
            }
            .pointerInput(Unit) {
                fun update(x: Float) {
                    val usable = (size.width - 2f * padX).coerceAtLeast(1f)
                    val next = (((x - padX) / usable).coerceIn(0f, 1f) * 100f).roundToInt()
                    currentOnChange(next)
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    update(down.position.x)
                    down.consume()
                    drag(down.id) { change ->
                        update(change.position.x)
                        change.consume()
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackWidth = size.width - 2f * padX
            val trackTop = (size.height - trackHeightPx) / 2f
            // 2dp ink frame
            drawRect(
                color = borderColor,
                topLeft = Offset(padX, trackTop),
                size = Size(trackWidth, trackHeightPx),
            )
            val inset = 2.dp.toPx()
            val innerHeight = (trackHeightPx - inset * 2f).coerceAtLeast(1f)
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = ColourScaleStops.toTypedArray(),
                    startX = padX + inset,
                    endX = padX + trackWidth - inset,
                ),
                topLeft = Offset(padX + inset, trackTop + inset),
                size = Size(trackWidth - inset * 2f, innerHeight),
            )

            if (fraction == null || selected == null) return@Canvas
            val centerX = padX + fraction * trackWidth
            val handleTop = (size.height - handleHeight) / 2f
            val handleLeft = centerX - handleHalfWidth
            // hard offset shadow
            drawRect(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(handleLeft + 3.dp.toPx(), handleTop + 3.dp.toPx()),
                size = Size(handleHalfWidth * 2f, handleHeight),
            )
            drawRect(
                color = handleFill,
                topLeft = Offset(handleLeft, handleTop),
                size = Size(handleHalfWidth * 2f, handleHeight),
            )
            drawRect(
                color = borderColor,
                topLeft = Offset(handleLeft, handleTop),
                size = Size(handleHalfWidth * 2f, handleHeight),
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = selected,
                radius = 4.5.dp.toPx(),
                center = Offset(centerX, size.height / 2f),
            )
        }
    }
}

private val DialogInk = Color(0xFF1A0F08)   // deep charred oak
private val DialogCream = Color(0xFFF6E8CC)
private val DialogSun = Color(0xFFE9C17E)   // burnished copper

/**
 * Full-screen flat colour field to hold beside a real glass, with a live slider so the
 * shade can be matched before saving it back to the log. No gradients here: a flat
 * field is easier to compare against liquid in the glass.
 */
@Composable
fun ColourCompareDialog(
    initialColour: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var colour by rememberSaveable(initialColour) { mutableIntStateOf(initialColour.coerceIn(0, 100)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DialogInk),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(42.dp),
                    shape = RectangleShape,
                    color = DialogInk,
                    contentColor = DialogCream,
                    border = BorderStroke(2.dp, DialogCream),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close colour compare",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "COLOUR MATCH",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        ),
                        color = DialogCream,
                    )
                    Text(
                        text = "Hold beside your glass",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AlegreyaSans),
                        color = DialogCream.copy(alpha = 0.65f),
                    )
                }
                TextButton(onClick = { onSave(colour) }) {
                    Text(
                        text = "USE COLOUR",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = DialogSun,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(whiskyColourAt(colour)),
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                        .background(DialogInk)
                        .border(2.dp, DialogCream)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = colourLabel(colour).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Bold),
                        color = DialogSun,
                    )
                    Text(
                        text = "  ${colour.toString().padStart(2, '0')}/100",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Normal),
                        color = DialogCream,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DialogInk)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MATCH THE SHADE",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Bold),
                        color = DialogCream.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = colourLabel(colour).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Bold),
                        color = DialogSun,
                    )
                }
                LedgerSlider(
                    value = colour.toFloat(),
                    onValueChange = { colour = it.roundToInt().coerceIn(0, 100) },
                    valueRange = 0f..100f,
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = DialogSun,
                    inactiveColor = DialogCream.copy(alpha = 0.25f),
                    contentDescription = "Match the colour shade",
                )
                Row {
                    Text(
                        text = "CLEAR",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Normal),
                        color = DialogCream.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "DARK",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Normal),
                        color = DialogCream.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}
