package com.m3.designsystem.theme.palette

import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Garde-fous de la palette « M3 » (clair et sombre) : lisibilité du texte, bordures visibles, surfaces distinctes.
 * Ces tests auraient attrapé le défaut d'origine (texte quasi invisible sur le fond).
 * Seuils : WCAG AA, soit 4,5 pour le texte et 3 pour les éléments graphiques.
 */
class M3BrandContrastTest {

    private class Pair(val label: String, val fg: M3BrandRoles.() -> Long, val bg: M3BrandRoles.() -> Long)

    private val schemes = listOf("clair" to M3BrandArgb.light, "sombre" to M3BrandArgb.dark)

    private fun channel(value: Long): Double {
        val v = value / 255.0
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(argb: Long): Double =
        0.2126 * channel((argb shr 16) and 0xFF) + 0.7152 * channel((argb shr 8) and 0xFF) + 0.0722 * channel(argb and 0xFF)

    private fun contrast(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** Vérifie chaque paire dans chaque thème et liste toutes les paires insuffisantes (message lisible en cas d'échec). */
    private fun assertMinimum(pairs: List<Pair>, minimum: Double) {
        val failures = mutableListOf<String>()
        for ((theme, roles) in schemes) for (p in pairs) {
            val ratio = contrast(roles.(p.fg)(), roles.(p.bg)())
            if (ratio < minimum) failures += "$theme : ${p.label} = ${"%.2f".format(ratio)} (< $minimum)"
        }
        assertTrue(failures.joinToString("; "), failures.isEmpty())
    }

    @Test fun textOnSurfacesIsReadable() = assertMinimum(
        listOf(
            Pair("onSurface/background", { onSurface }, { background }),
            Pair("onBackground/background", { onBackground }, { background }),
            Pair("onSurface/surface", { onSurface }, { surface }),
            Pair("onSurface/surfaceVariant", { onSurface }, { surfaceVariant }),
            Pair("onSurface/surfaceContainerLowest", { onSurface }, { surfaceContainerLowest }),
            Pair("onSurface/surfaceContainerLow", { onSurface }, { surfaceContainerLow }),
            Pair("onSurface/surfaceContainer", { onSurface }, { surfaceContainer }),
            Pair("onSurface/surfaceContainerHigh (touches de chiffres)", { onSurface }, { surfaceContainerHigh }),
            Pair("onSurface/surfaceContainerHighest (panneaux)", { onSurface }, { surfaceContainerHighest }),
            Pair("onSurface/surfaceDim", { onSurface }, { surfaceDim }),
            Pair("onSurface/surfaceBright", { onSurface }, { surfaceBright }),
            Pair("onSurfaceVariant/surface", { onSurfaceVariant }, { surface }),
            Pair("onSurfaceVariant/surfaceContainerHighest", { onSurfaceVariant }, { surfaceContainerHighest }),
            Pair("onSurfaceVariant/surfaceContainerHigh", { onSurfaceVariant }, { surfaceContainerHigh }),
            Pair("onSurfaceVariant/surfaceVariant", { onSurfaceVariant }, { surfaceVariant }),
            Pair("inverseOnSurface/inverseSurface", { inverseOnSurface }, { inverseSurface })
        ),
        4.5
    )

    @Test fun textOnAccentColorsIsReadable() = assertMinimum(
        listOf(
            Pair("onPrimary/primary", { onPrimary }, { primary }),
            Pair("onPrimaryContainer/primaryContainer", { onPrimaryContainer }, { primaryContainer }),
            Pair("onSecondary/secondary", { onSecondary }, { secondary }),
            Pair("onSecondaryContainer/secondaryContainer (touches de fonction)", { onSecondaryContainer }, { secondaryContainer }),
            Pair("onTertiary/tertiary", { onTertiary }, { tertiary }),
            Pair("onTertiaryContainer/tertiaryContainer (touches d'opérateur)", { onTertiaryContainer }, { tertiaryContainer })
        ),
        4.5
    )

    @Test fun accentTextOnSurfacesIsReadable() = assertMinimum(
        listOf(
            Pair("primary/surface", { primary }, { surface }),
            Pair("primary/surfaceContainerHighest", { primary }, { surfaceContainerHighest })
        ),
        4.5
    )

    @Test fun bordersAreVisible() = assertMinimum(
        listOf(
            Pair("outline/surface", { outline }, { surface }),
            Pair("outline/surfaceContainerHighest (contour du sélecteur)", { outline }, { surfaceContainerHighest })
        ),
        3.0
    )

    @Test fun surfaceLevelsAreDistinguishable() = assertMinimum(
        listOf(
            Pair("touches de chiffres / fond", { surfaceContainerHigh }, { surface }),
            Pair("panneau / fond", { surfaceContainerHighest }, { surface }),
            Pair("pastilles / panneau", { surfaceContainerHigh }, { surfaceContainerHighest }),
            Pair("touches de fonction / fond", { secondaryContainer }, { surface })
        ),
        1.1
    )

    @Test fun operatorKeysStandOutFromBackground() = assertMinimum(
        listOf(Pair("touches d'opérateur / fond", { tertiaryContainer }, { surface })),
        3.0
    )

    @Test fun equalsKeyGreenIsReadableAndVisible() {
        assertTrue("marine sur vert illisible", contrast(M3BrandArgb.NAVY, M3BrandArgb.GREEN) >= 4.5)
        for ((theme, roles) in schemes) {
            val ratio = contrast(M3BrandArgb.GREEN, roles.surface)
            assertTrue("$theme : vert / fond = ${"%.2f".format(ratio)}", ratio >= 1.4)
        }
    }

    @Test fun textIsOppositeToBackground() {
        // Garde-fou direct du défaut d'origine : texte sombre sur fond sombre.
        val light = M3BrandArgb.light
        val dark = M3BrandArgb.dark
        assertTrue(luminance(light.surface) > 0.5)
        assertTrue(luminance(light.onSurface) < 0.1)
        assertTrue(luminance(dark.surface) < 0.05)
        assertTrue(luminance(dark.onSurface) > 0.5)
    }

    @Test fun allRolesAreOpaque() {
        val fields = M3BrandRoles::class.java.declaredFields.filter { it.type == java.lang.Long.TYPE }
        assertTrue("rôles manquants : ${fields.size}", fields.size >= 30)
        for ((theme, roles) in schemes) for (field in fields) {
            field.isAccessible = true
            val value = field.getLong(roles)
            assertEquals("$theme : ${field.name} n'est pas opaque", 0xFFL, (value shr 24) and 0xFF)
        }
    }

    @Test fun brandColorsMatchTheLogo() {
        assertEquals(0xFFB2C3B0L, M3BrandArgb.SAGE)
        assertEquals(0xFFEBE8D5L, M3BrandArgb.CREAM)
        assertEquals(0xFF22304CL, M3BrandArgb.NAVY)
        assertEquals(0xFF5151E6L, M3BrandArgb.INDIGO)
        assertEquals(0xFF6CDC84L, M3BrandArgb.GREEN)
    }
}
