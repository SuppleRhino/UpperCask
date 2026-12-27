package com.supplerhino.uppercask.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * UpperCask's cooperage palette, built from the materials of a working whiskey cask:
 *
 *  - oak / char                  honey oak staves by day, charred oak staves after dark
 *  - label stock + ink           aged cream paper labels printed in warm brown-black ink
 *  - wax                         oxblood sealing wax (copper in the charred theme)
 *  - brass                       burnished copper hoops, rules and rivets
 *  - green / olive               bottle green glass and grain accents on labels
 *
 * Text placed directly on the wooden background uses [onWood] / [woodAccent];
 * text on paper labels uses [ink] / [inkMuted] / [wax].
 *
 * Every foreground/background pair used by the UI is asserted against WCAG AA
 * (4.5:1) in PaletteContrastTest.
 */
@Immutable
data class UpperCaskPalette(
    val canvas: Color,
    val panel: Color,
    val ink: Color,
    val inkMuted: Color,
    val shadow: Color,
    val wax: Color,
    val onWax: Color,
    val brass: Color,
    val onBrass: Color,
    val green: Color,
    val onGreen: Color,
    val olive: Color,
    val onOlive: Color,
    val error: Color,
    val onWood: Color,
    val woodAccent: Color,
)

val LightPalette = UpperCaskPalette(
    canvas = Color(0xFFC99A5F),
    panel = Color(0xFFFAF0DC),
    ink = Color(0xFF2B1A10),
    inkMuted = Color(0xFF5A4430),
    shadow = Color(0xFF1A0D06),
    wax = Color(0xFF6E1D2A),
    onWax = Color(0xFFF8EFDD),
    brass = Color(0xFFD9A45A),
    onBrass = Color(0xFF2B1A10),
    green = Color(0xFF1F4638),
    onGreen = Color(0xFFF8EFDD),
    olive = Color(0xFF5C6637),
    onOlive = Color(0xFFF8EFDD),
    error = Color(0xFF8A1F24),
    onWood = Color(0xFF1C0F08),
    woodAccent = Color(0xFF3A0B12),
)

/**
 * The charred theme: toasted dark oak staves carry the same cream paper labels,
 * with copper replacing wax for actions and accents.
 */
val DarkPalette = UpperCaskPalette(
    canvas = Color(0xFF24160D),
    panel = Color(0xFFF5E7CE),
    ink = Color(0xFF2B1A10),
    inkMuted = Color(0xFF5A4430),
    shadow = Color(0xFF000000),
    wax = Color(0xFFD9A45A),
    onWax = Color(0xFF1B1A12),
    brass = Color(0xFFE9C17E),
    onBrass = Color(0xFF1B1A12),
    green = Color(0xFF1F4638),
    onGreen = Color(0xFFF8EFDD),
    olive = Color(0xFF5C6637),
    onOlive = Color(0xFFF8EFDD),
    error = Color(0xFF8A1F24),
    onWood = Color(0xFFF6E8CC),
    woodAccent = Color(0xFFE9C17E),
)

val LightColors = lightColorScheme(
    primary = LightPalette.wax,
    onPrimary = LightPalette.onWax,
    primaryContainer = LightPalette.brass,
    onPrimaryContainer = LightPalette.onBrass,
    inversePrimary = LightPalette.brass,
    secondary = LightPalette.green,
    onSecondary = LightPalette.onGreen,
    secondaryContainer = Color(0xFFDCE4D2),
    onSecondaryContainer = LightPalette.ink,
    tertiary = LightPalette.olive,
    onTertiary = LightPalette.onOlive,
    tertiaryContainer = Color(0xFFE9E5C9),
    onTertiaryContainer = LightPalette.ink,
    background = LightPalette.canvas,
    onBackground = LightPalette.onWood,
    surface = LightPalette.panel,
    onSurface = LightPalette.ink,
    surfaceVariant = Color(0xFFEADCC2),
    onSurfaceVariant = LightPalette.inkMuted,
    surfaceTint = LightPalette.wax,
    inverseSurface = LightPalette.ink,
    inverseOnSurface = LightPalette.panel,
    error = LightPalette.error,
    onError = LightPalette.onWax,
    errorContainer = Color(0xFFF4D6CE),
    onErrorContainer = Color(0xFF4A0E12),
    outline = LightPalette.inkMuted,
    outlineVariant = Color(0xFFC8B08A),
    scrim = Color(0xFF000000),
    surfaceBright = LightPalette.panel,
    surfaceDim = Color(0xFFC1935A),
    surfaceContainerLowest = LightPalette.panel,
    surfaceContainerLow = LightPalette.panel,
    surfaceContainer = LightPalette.panel,
    surfaceContainerHigh = Color(0xFFF4E8D2),
    surfaceContainerHighest = Color(0xFFEEDFC4),
)

val DarkColors = darkColorScheme(
    primary = DarkPalette.wax,
    onPrimary = DarkPalette.onWax,
    primaryContainer = Color(0xFF6E1D2A),
    onPrimaryContainer = Color(0xFFF8EFDD),
    inversePrimary = Color(0xFF6E1D2A),
    secondary = DarkPalette.green,
    onSecondary = DarkPalette.onGreen,
    secondaryContainer = Color(0xFF244339),
    onSecondaryContainer = Color(0xFFD6EDE1),
    tertiary = DarkPalette.olive,
    onTertiary = DarkPalette.onOlive,
    tertiaryContainer = Color(0xFF3A431F),
    onTertiaryContainer = Color(0xFFE5EDC4),
    background = DarkPalette.canvas,
    onBackground = DarkPalette.onWood,
    surface = DarkPalette.panel,
    onSurface = DarkPalette.ink,
    surfaceVariant = Color(0xFFEADCC2),
    onSurfaceVariant = DarkPalette.inkMuted,
    surfaceTint = DarkPalette.wax,
    inverseSurface = Color(0xFFF6E8CC),
    inverseOnSurface = Color(0xFF24160D),
    error = DarkPalette.error,
    onError = Color(0xFFF8EFDD),
    errorContainer = Color(0xFFF4D6CE),
    onErrorContainer = Color(0xFF4A0E12),
    outline = DarkPalette.inkMuted,
    outlineVariant = Color(0xFFC8B08A),
    scrim = Color(0xFF000000),
    surfaceBright = DarkPalette.panel,
    surfaceDim = Color(0xFFE4D3B4),
    surfaceContainerLowest = DarkPalette.panel,
    surfaceContainerLow = DarkPalette.panel,
    surfaceContainer = DarkPalette.panel,
    surfaceContainerHigh = Color(0xFFF0E1C5),
    surfaceContainerHighest = Color(0xFFEAD8B8),
)
