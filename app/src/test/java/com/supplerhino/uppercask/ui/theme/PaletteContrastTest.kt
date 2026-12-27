package com.supplerhino.uppercask.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Guards the Wada-derived palette against accidental contrast regressions. Every pair
 * below is used for real text or icons in the app and must meet WCAG AA (4.5:1).
 */
class PaletteContrastTest {

    private fun contrast(foreground: Color, background: Color): Double {
        val lighter = maxOf(foreground.luminance(), background.luminance())
        val darker = minOf(foreground.luminance(), background.luminance())
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertAA(name: String, foreground: Color, background: Color) {
        val ratio = contrast(foreground, background)
        assertTrue(
            String.format(Locale.US, "%s contrast %.2f:1 is below WCAG AA 4.5:1", name, ratio),
            ratio >= 4.5,
        )
    }

    @Test
    fun paletteIsBuiltOnWadaSlate() {
        assertEquals(Color(0xFF1B3644), LightPalette.ink)
    }

    @Test
    fun lightPalettePairsMeetAa() {
        val p = LightPalette
        assertAA("ink on canvas", p.ink, p.canvas)
        assertAA("ink on panel", p.ink, p.panel)
        assertAA("muted ink on canvas", p.inkMuted, p.canvas)
        assertAA("muted ink on panel", p.inkMuted, p.panel)
        assertAA("paper on selected ink chip", p.canvas, p.ink)
        assertAA("onRust on rust", p.onRust, p.rust)
        assertAA("onSun on sun", p.onSun, p.sun)
        assertAA("onTeal on teal", p.onTeal, p.teal)
        assertAA("onOlive on olive", p.onOlive, p.olive)

        assertAA("Material onPrimary on primary", LightColors.onPrimary, LightColors.primary)
        assertAA("Material onSecondary on secondary", LightColors.onSecondary, LightColors.secondary)
        assertAA("Material onTertiary on tertiary", LightColors.onTertiary, LightColors.tertiary)
        assertAA("Material inverseOnSurface on inverseSurface", LightColors.inverseOnSurface, LightColors.inverseSurface)
        assertAA("Material onError on error", LightColors.onError, LightColors.error)
    }

    @Test
    fun darkPalettePairsMeetAa() {
        val p = DarkPalette
        assertAA("ink on canvas", p.ink, p.canvas)
        assertAA("ink on panel", p.ink, p.panel)
        assertAA("muted ink on canvas", p.inkMuted, p.canvas)
        assertAA("muted ink on panel", p.inkMuted, p.panel)
        assertAA("canvas on selected ink chip", p.canvas, p.ink)
        assertAA("onRust on rust", p.onRust, p.rust)
        assertAA("onSun on sun", p.onSun, p.sun)
        assertAA("onTeal on teal", p.onTeal, p.teal)
        assertAA("onOlive on olive", p.onOlive, p.olive)

        assertAA("Material onPrimary on primary", DarkColors.onPrimary, DarkColors.primary)
        assertAA("Material onSecondary on secondary", DarkColors.onSecondary, DarkColors.secondary)
        assertAA("Material onTertiary on tertiary", DarkColors.onTertiary, DarkColors.tertiary)
        assertAA("Material inverseOnSurface on inverseSurface", DarkColors.inverseOnSurface, DarkColors.inverseSurface)
        assertAA("Material onError on error", DarkColors.onError, DarkColors.error)
    }
}
