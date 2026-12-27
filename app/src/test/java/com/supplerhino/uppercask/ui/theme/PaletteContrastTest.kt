package com.supplerhino.uppercask.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Guards the cooperage palette against accidental contrast regressions. Every pair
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
    fun paletteIsBuiltOnOakAndLabelStock() {
        assertEquals(Color(0xFFFAF0DC), LightPalette.panel)
        assertEquals(Color(0xFF2B1A10), LightPalette.ink)
        assertEquals(Color(0xFF24160D), DarkPalette.canvas)
    }

    @Test
    fun lightPalettePairsMeetAa() {
        val p = LightPalette
        assertAA("ink on panel", p.ink, p.panel)
        assertAA("muted ink on panel", p.inkMuted, p.panel)
        assertAA("onWood on oak canvas", p.onWood, p.canvas)
        assertAA("wood accent on oak canvas", p.woodAccent, p.canvas)
        assertAA("onWax on wax", p.onWax, p.wax)
        assertAA("onBrass on brass", p.onBrass, p.brass)
        assertAA("onGreen on green", p.onGreen, p.green)
        assertAA("onOlive on olive", p.onOlive, p.olive)
        assertAA("error on panel", p.error, p.panel)

        assertAA("Material onPrimary on primary", LightColors.onPrimary, LightColors.primary)
        assertAA("Material onSecondary on secondary", LightColors.onSecondary, LightColors.secondary)
        assertAA("Material onTertiary on tertiary", LightColors.onTertiary, LightColors.tertiary)
        assertAA("Material onBackground on background", LightColors.onBackground, LightColors.background)
        assertAA("Material onSurface on surface", LightColors.onSurface, LightColors.surface)
        assertAA("Material inverseOnSurface on inverseSurface", LightColors.inverseOnSurface, LightColors.inverseSurface)
        assertAA("Material onError on error", LightColors.onError, LightColors.error)
    }

    @Test
    fun darkPalettePairsMeetAa() {
        val p = DarkPalette
        assertAA("ink on label panel", p.ink, p.panel)
        assertAA("muted ink on label panel", p.inkMuted, p.panel)
        assertAA("onWood on charred canvas", p.onWood, p.canvas)
        assertAA("wood accent on charred canvas", p.woodAccent, p.canvas)
        assertAA("onWax on wax", p.onWax, p.wax)
        assertAA("onBrass on brass", p.onBrass, p.brass)
        assertAA("onGreen on green", p.onGreen, p.green)
        assertAA("onOlive on olive", p.onOlive, p.olive)
        assertAA("error on panel", p.error, p.panel)

        assertAA("Material onPrimary on primary", DarkColors.onPrimary, DarkColors.primary)
        assertAA("Material onSecondary on secondary", DarkColors.onSecondary, DarkColors.secondary)
        assertAA("Material onTertiary on tertiary", DarkColors.onTertiary, DarkColors.tertiary)
        assertAA("Material onBackground on background", DarkColors.onBackground, DarkColors.background)
        assertAA("Material onSurface on surface", DarkColors.onSurface, DarkColors.surface)
        assertAA("Material inverseOnSurface on inverseSurface", DarkColors.inverseOnSurface, DarkColors.inverseSurface)
        assertAA("Material onError on error", DarkColors.onError, DarkColors.error)
    }
}
