package com.supplerhino.uppercask.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * UpperCask palette, built around Slate Color #1B3644 from Sanzo Wada's
 * "A Dictionary of Color Combinations" (1933–34, colour 158).
 *
 * Supporting accents are taken from documented Wada combinations that contain Slate:
 *  - combo 263: Burnt Sienna #A93400 (with Slate)              -> action / error in paper theme
 *  - combo 140: Golden Yellow #FA9442 + Antwarp Blue #008AA1   -> sun blocks + teal family
 *  - combo 243: Ivory Buff #EBD999 + Olive Green #58771E       -> paper tint + olive bars
 *  - combo 296: Ochraceous Salmon #D99E73                      -> warm shadows in ink theme
 *  - combo 329: Cream Yellow #FFB852                           -> sun blocks in ink theme
 *
 * Antwarp Blue is a bright pigment, so the teal token is darkened in the paper theme and
 * lightened in the ink theme to keep label text readable. Every foreground/background
 * pair actually used in the UI is asserted in PaletteContrastTest (WCAG AA, 4.5:1).
 */
@Immutable
data class UpperCaskPalette(
    val canvas: Color,
    val panel: Color,
    val ink: Color,
    val inkMuted: Color,
    val shadow: Color,
    val rust: Color,
    val onRust: Color,
    val sun: Color,
    val onSun: Color,
    val teal: Color,
    val onTeal: Color,
    val olive: Color,
    val onOlive: Color,
)

val LightPalette = UpperCaskPalette(
    canvas = Color(0xFFF2E9D8),      // paper tinted from Ivory Buff
    panel = Color(0xFFFAF5EA),
    ink = Color(0xFF1B3644),         // Wada 158 Slate Color
    inkMuted = Color(0xFF4B5F68),
    shadow = Color(0xFF1B3644),
    rust = Color(0xFFA93400),        // Wada 20 Burnt Sienna
    onRust = Color(0xFFFFF9EE),
    sun = Color(0xFFFA9442),         // Wada 48 Golden Yellow
    onSun = Color(0xFF1B3644),
    teal = Color(0xFF0B5C6C),        // Antwarp Blue family, darkened for AA text
    onTeal = Color(0xFFFFF9EE),
    olive = Color(0xFF58771E),       // Wada 80 Olive Green
    onOlive = Color(0xFFFFF9EE),
)

val DarkPalette = UpperCaskPalette(
    canvas = Color(0xFF0D1C24),
    panel = Color(0xFF142B36),
    ink = Color(0xFFF3EBDD),
    inkMuted = Color(0xFFB4C2C2),
    shadow = Color(0xFFD99E73),      // Wada 50 Ochraceous Salmon
    rust = Color(0xFFFA9442),        // Golden Yellow action on ink ground
    onRust = Color(0xFF1B3644),
    sun = Color(0xFFFFB852),         // Wada 47 Cream Yellow
    onSun = Color(0xFF1B3644),
    teal = Color(0xFF63B7C7),        // Antwarp Blue family, lightened for ink text
    onTeal = Color(0xFF1B3644),
    olive = Color(0xFFA7BC76),
    onOlive = Color(0xFF1B3644),
)

val LightColors = lightColorScheme(
    primary = LightPalette.rust,
    onPrimary = LightPalette.onRust,
    primaryContainer = LightPalette.sun,
    onPrimaryContainer = LightPalette.onSun,
    inversePrimary = LightPalette.sun,
    secondary = LightPalette.teal,
    onSecondary = LightPalette.onTeal,
    secondaryContainer = Color(0xFFD8E4E3),
    onSecondaryContainer = LightPalette.ink,
    tertiary = LightPalette.olive,
    onTertiary = LightPalette.onOlive,
    tertiaryContainer = Color(0xFFDCE7BD),
    onTertiaryContainer = LightPalette.ink,
    background = LightPalette.canvas,
    onBackground = LightPalette.ink,
    surface = LightPalette.panel,
    onSurface = LightPalette.ink,
    surfaceVariant = Color(0xFFE8DFCE),
    onSurfaceVariant = LightPalette.inkMuted,
    surfaceTint = LightPalette.rust,
    inverseSurface = LightPalette.ink,
    inverseOnSurface = LightPalette.panel,
    error = LightPalette.rust,
    onError = LightPalette.onRust,
    errorContainer = Color(0xFFF4D9CE),
    onErrorContainer = Color(0xFF4E1600),
    outline = LightPalette.inkMuted,
    outlineVariant = Color(0xFFC9C0AF),
    scrim = Color(0xFF000000),
    surfaceBright = LightPalette.panel,
    surfaceDim = LightPalette.canvas,
    surfaceContainerLowest = LightPalette.panel,
    surfaceContainerLow = LightPalette.panel,
    surfaceContainer = LightPalette.panel,
    surfaceContainerHigh = Color(0xFFF4EBDD),
    surfaceContainerHighest = Color(0xFFEEE3D1),
)

val DarkColors = darkColorScheme(
    primary = DarkPalette.rust,
    onPrimary = DarkPalette.onRust,
    primaryContainer = Color(0xFF5B3A16),
    onPrimaryContainer = Color(0xFFFFE0C2),
    inversePrimary = Color(0xFFA93400),
    secondary = DarkPalette.teal,
    onSecondary = DarkPalette.onTeal,
    secondaryContainer = Color(0xFF254752),
    onSecondaryContainer = Color(0xFFD3EDF4),
    tertiary = DarkPalette.olive,
    onTertiary = DarkPalette.onOlive,
    tertiaryContainer = Color(0xFF3B471F),
    onTertiaryContainer = Color(0xFFE3EEBF),
    background = DarkPalette.canvas,
    onBackground = DarkPalette.ink,
    surface = DarkPalette.panel,
    onSurface = DarkPalette.ink,
    surfaceVariant = Color(0xFF1F3A46),
    onSurfaceVariant = DarkPalette.inkMuted,
    surfaceTint = DarkPalette.rust,
    inverseSurface = DarkPalette.ink,
    inverseOnSurface = Color(0xFF10222C),
    error = Color(0xFFFFB4A3),
    onError = Color(0xFF4E1600),
    errorContainer = Color(0xFF7A2A14),
    onErrorContainer = Color(0xFFFFDAD0),
    outline = Color(0xFF7F949A),
    outlineVariant = Color(0xFF34505C),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF1D3B48),
    surfaceDim = DarkPalette.canvas,
    surfaceContainerLowest = Color(0xFF0A161D),
    surfaceContainerLow = DarkPalette.panel,
    surfaceContainer = DarkPalette.panel,
    surfaceContainerHigh = Color(0xFF1A3542),
    surfaceContainerHighest = Color(0xFF203F4D),
)
