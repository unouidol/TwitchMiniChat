package com.fs.twitchminichat.welcome

import com.fs.twitchminichat.BundledPcgCatalogFixture
import java.nio.file.Files
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The update dot's look: an amber fill in a dark ring, visible on every background it sits on,
 * with no shadow (owner's review of #158, 2026-12-03).
 *
 * Resources are not rendered in local tests, so the colours are read from the source files
 * and their contrast is computed here, with the Web Content Accessibility Guidelines (WCAG) 2
 * formula. The dot is a non-text graphic, whose threshold is 3:1.
 */
class UpdateDotLookTest {

    @Test
    fun theDrawableIsTheDedicatedFillInTheDedicatedRing() {
        val drawable = mainFile("res/drawable/update_dot.xml")

        assertTrue(drawable.contains("<solid android:color=\"@color/update_dot_fill\" />"))
        assertTrue(drawable.contains("android:color=\"@color/update_dot_ring\""))
        assertFalse(drawable.contains("colorError"))
    }

    @Test
    fun theFillIsAmber() {
        val hue = hueDegrees(color("update_dot_fill"))

        assertTrue("hue $hue", hue in 35.0..60.0)
    }

    /**
     * On each background, the fill or the ring reaches 3:1, so the dot's edge is seen there;
     * and the fill reaches it against the ring, so the dot reads as a filled dot.
     */
    @Test
    fun theDotStandsOutOnEveryBackgroundInBothThemes() {
        val fill = color("update_dot_fill")
        val ring = color("update_dot_ring")

        for ((name, background) in BACKGROUNDS) {
            val best = max(contrast(fill, background), contrast(ring, background))
            assertTrue("$name: $best", best >= NON_TEXT_CONTRAST)
        }
        assertTrue(contrast(fill, ring) >= NON_TEXT_CONTRAST)
    }

    /**
     * The accounts page's dot keeps an elevation, only so that it is drawn above the button,
     * whose own elevation rises while pressed; with no outline, it casts no shadow.
     */
    @Test
    fun neitherDotCastsAShadow() {
        for (layout in listOf("res/layout/fragment_login.xml", "res/layout/fragment_chat.xml")) {
            val dot = dotDeclaration(mainFile(layout))

            assertTrue(layout, dot.contains("android:background=\"@drawable/update_dot\""))
            if (dot.contains("android:elevation")) {
                assertTrue(layout, dot.contains("android:outlineProvider=\"none\""))
            }
        }
        assertTrue(dotDeclaration(mainFile("res/layout/fragment_login.xml")).contains("android:elevation"))
    }

    @Test
    fun theContrastFormulaMatchesTheKnownExtremes() {
        assertEquals(21.0, contrast(0x000000, 0xFFFFFF), 0.001)
        assertEquals(1.0, contrast(0x777777, 0x777777), 0.001)
    }

    private fun dotDeclaration(layout: String): String {
        val start = layout.indexOf("android:id=\"@+id/dotSafetyPrivacyUpdate\"")
        assertTrue(start >= 0)
        return layout.substring(start, layout.indexOf("/>", start))
    }

    private fun color(name: String): Int {
        val colors = mainFile("res/values/colors.xml")
        val match = Regex("<color name=\"$name\">#([0-9A-Fa-f]{6})</color>").find(colors)
            ?: throw AssertionError("no colour $name")
        return match.groupValues[1].toInt(16)
    }

    private fun mainFile(path: String): String {
        val file = BundledPcgCatalogFixture.findAppModuleDirectory().resolve("src/main").resolve(path)
        return String(Files.readAllBytes(file), Charsets.UTF_8).replace("\r\n", "\n")
    }

    private companion object {
        const val NON_TEXT_CONTRAST = 3.0

        /**
         * What the dot sits on. The dark theme's two were measured on the test phone's
         * screenshots of 2026-12-03; the light theme's are MaterialComponents' DayNight
         * defaults, colorPrimary and the window background, which this app does not override.
         */
        val BACKGROUNDS = mapOf(
            "dark accounts button" to 0xBA86FC,
            "dark chat bar" to 0x121212,
            "light accounts button" to 0x6200EE,
            "light chat bar" to 0xFFFFFF,
        )

        fun channel(rgb: Int, shift: Int): Double = ((rgb shr shift) and 0xFF) / 255.0

        fun linear(c: Double): Double =
            if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

        fun luminance(rgb: Int): Double =
            0.2126 * linear(channel(rgb, 16)) +
                0.7152 * linear(channel(rgb, 8)) +
                0.0722 * linear(channel(rgb, 0))

        fun contrast(a: Int, b: Int): Double {
            val la = luminance(a)
            val lb = luminance(b)
            return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
        }

        fun hueDegrees(rgb: Int): Double {
            val r = channel(rgb, 16)
            val g = channel(rgb, 8)
            val b = channel(rgb, 0)
            val high = max(r, max(g, b))
            val low = min(r, min(g, b))
            val span = high - low
            if (span == 0.0) return -1.0
            val hue = when (high) {
                r -> 60.0 * (((g - b) / span) % 6.0)
                g -> 60.0 * ((b - r) / span + 2.0)
                else -> 60.0 * ((r - g) / span + 4.0)
            }
            return if (hue < 0) hue + 360.0 else hue
        }
    }
}
