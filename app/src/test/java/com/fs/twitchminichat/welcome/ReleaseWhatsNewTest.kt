package com.fs.twitchminichat.welcome

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins how a release body's marked "What's new" becomes the plain text the update window
 * shows: present, absent, too long, and full of markup.
 */
class ReleaseWhatsNewTest {

    private val open = ReleaseWhatsNew.OPEN_MARKER
    private val close = ReleaseWhatsNew.CLOSE_MARKER

    private fun marked(section: String) = "## What's new in 5.7.1?\n\n$open\n$section\n$close\n\nMore."

    @Test
    fun markers_areThoseTheReleaseProcedureDocuments() {
        assertEquals("<!-- tmc:whats-new -->", open)
        assertEquals("<!-- /tmc:whats-new -->", close)
        assertEquals(500, ReleaseWhatsNew.MAX_CHARS)
    }

    @Test
    fun markerPresent_givesOnlyTheMarkedSection() {
        val body = "Intro that is not shown.\r\n\r\n$open\r\nAlerts are more reliable.\r\n$close\r\n\r\nKnown issues."
        assertEquals("Alerts are more reliable.", ReleaseWhatsNew.extract(body))
    }

    @Test
    fun markerAbsent_givesNothing() {
        assertNull(ReleaseWhatsNew.extract(null))
        assertNull(ReleaseWhatsNew.extract(""))
        assertNull(ReleaseWhatsNew.extract("## What's new\n\nAlerts are more reliable."))
    }

    @Test
    fun onlyOneMarker_orInTheWrongOrder_givesNothing() {
        assertNull(ReleaseWhatsNew.extract("$open\nText without an end."))
        assertNull(ReleaseWhatsNew.extract("Text without a start.\n$close"))
        assertNull(ReleaseWhatsNew.extract("$close\nBackwards.\n$open"))
    }

    @Test
    fun emptySection_givesNothing() {
        assertNull(ReleaseWhatsNew.extract(marked("")))
        assertNull(ReleaseWhatsNew.extract(marked("  \n <br> <!-- note --> \n ")))
    }

    @Test
    fun html_becomesPlainText() {
        val text = ReleaseWhatsNew.extract(
            marked(
                """<p>New <b>Alt Dex</b> alerts. <a href="https://example.com/x">Read more</a></p>""" +
                    """<img src="https://example.com/i.png"><script>run()</script> &amp; &lt;fast&gt;"""
            )
        )
        assertEquals("New Alt Dex alerts. Read more\nrun() & <fast>", text)
        assertFalse(text!!.contains("href"))
        assertFalse(text.contains("https://"))
    }

    /** An escaped tag is shown as text, never turned back into markup to strip again. */
    @Test
    fun escapedMarkup_staysVisibleText() {
        assertEquals("Use &lt;b&gt; tags", ReleaseWhatsNew.extract(marked("Use &amp;lt;b&amp;gt; tags")))
    }

    @Test
    fun markdown_becomesPlainText() {
        val text = ReleaseWhatsNew.extract(
            marked(
                """
                ### Highlights
                **Alt Dex** alerts, *optional*, see [the guide](https://example.com/guide).
                - Press `Update Alt Dex` first.
                * ~~Old~~ behaviour gone.
                > Quoted ![logo](https://example.com/l.png)
                """.trimIndent()
            )
        )
        assertEquals(
            "Highlights\n" +
                "Alt Dex alerts, optional, see the guide.\n" +
                "• Press Update Alt Dex first.\n" +
                "• Old behaviour gone.\n" +
                "Quoted logo",
            text
        )
    }

    @Test
    fun identifiersWithUnderscores_andLoneAsterisks_areKept() {
        assertEquals(
            "UPDATE_NOTICE stays, 2 * 3 stays",
            ReleaseWhatsNew.extract(marked("UPDATE_NOTICE stays, 2 * 3 stays"))
        )
    }

    @Test
    fun spacing_isNormalised() {
        assertEquals(
            "One two.\n\nThree.",
            ReleaseWhatsNew.extract(marked("  One\ttwo.  \n\n\n\n  Three.  "))
        )
    }

    @Test
    fun controlAndBidiCharacters_areRemoved() {
        assertEquals(
            "Safe text",
            ReleaseWhatsNew.extract(marked("Safe\u202E \u0007text\u2066"))
        )
    }

    @Test
    fun exactlyTheCap_isKeptWhole() {
        val text = "a".repeat(ReleaseWhatsNew.MAX_CHARS)
        assertEquals(text, ReleaseWhatsNew.extract(marked(text)))
    }

    @Test
    fun tooLong_isCutAtASpace_withinTheCap() {
        val text = ReleaseWhatsNew.extract(marked("word ".repeat(200)))!!
        assertTrue(text.length <= ReleaseWhatsNew.MAX_CHARS)
        assertTrue(text.endsWith("word…"))
        assertFalse(text.contains(" …"))
    }

    @Test
    fun tooLong_withoutSpaces_isCutHard() {
        val text = ReleaseWhatsNew.extract(marked("x".repeat(800)))!!
        assertEquals(ReleaseWhatsNew.MAX_CHARS, text.length)
        assertTrue(text.endsWith("x…"))
    }

    @Test
    fun tooLong_neverSplitsAnEmoji() {
        // 498 letters, then emoji: the cut at 499 would fall inside the first one.
        val text = ReleaseWhatsNew.extract(marked("a".repeat(498) + "😀".repeat(10)))!!
        assertFalse(text.dropLast(1).last().isHighSurrogate())
        assertTrue(text.length <= ReleaseWhatsNew.MAX_CHARS)
    }

    /** The shape the 5.7.1 notes are expected to take: the lead paragraph, marked. */
    @Test
    fun aReleaseBodyShapedLikeThePublishedOnes() {
        val body = """
            ## What is Twitch Mini Chat?

            Twitch Mini Chat (TMC) is an Android app.

            ## What's new in 5.7.1?

            $open
            5.7.1 shows a dot on **Safety & Privacy** when a newer version is out.
            $close

            **Alerts**
            - Details that the app does not show.
        """.trimIndent()
        assertEquals(
            "5.7.1 shows a dot on Safety & Privacy when a newer version is out.",
            ReleaseWhatsNew.extract(body)
        )
    }
}
