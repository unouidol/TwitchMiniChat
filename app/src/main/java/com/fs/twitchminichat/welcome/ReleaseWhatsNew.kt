package com.fs.twitchminichat.welcome

/**
 * Takes the short "What's new" text out of a GitHub release body, as plain text.
 *
 * Only the part between [OPEN_MARKER] and [CLOSE_MARKER] is read. The two markers are HTML
 * comments, so GitHub's release page does not show them, and the one body serves the web
 * page and the app. A body without both markers, in that order, gives no text: the update
 * window then shows only its button.
 *
 * The text is shown as plain text and never interpreted, so the cleaning is about how it
 * reads, not about safety: no HTML, no Markdown markup, no links that open anything. What
 * is left is capped at [MAX_CHARS].
 */
object ReleaseWhatsNew {

    /** Opens the section. Written by hand in the release body; see AGENTS.md. */
    const val OPEN_MARKER = "<!-- tmc:whats-new -->"

    /** Closes the section. */
    const val CLOSE_MARKER = "<!-- /tmc:whats-new -->"

    /** The longest text kept, the trailing ellipsis included. */
    const val MAX_CHARS = 500

    private const val ELLIPSIS = "…"

    private val HTML_COMMENT = Regex("""<!--[\s\S]*?-->""")
    private val HTML_BREAK = Regex("""<br\s*/?>|</(p|div|li|h[1-6])\s*>""", RegexOption.IGNORE_CASE)
    private val HTML_TAG = Regex("""<[^<>]*>""")
    private val MARKDOWN_IMAGE = Regex("""!\[([^\]]*)]\([^)]*\)""")
    private val MARKDOWN_LINK = Regex("""\[([^\]]*)]\([^)]*\)""")
    private val MARKDOWN_STRONG = Regex("""\*\*|__|~~""")
    private val MARKDOWN_EMPHASIS = Regex("""(?<![*\w])\*(?=\S)([^*\n]+?)(?<=\S)\*(?![*\w])""")
    private val HEADING_PREFIX = Regex("""^\s{0,3}#{1,6}\s*""")
    private val QUOTE_PREFIX = Regex("""^\s{0,3}>\s?""")
    private val BULLET_PREFIX = Regex("""^\s*[-*+]\s+""")
    private val INLINE_SPACE = Regex("""[ \t ]+""")
    private val BLANK_LINES = Regex("""\n{3,}""")

    /*
     * Control characters other than the tab and the newline, and the bidirectional
     * overrides, which can make a text read in an order other than the one it is stored in.
     * A tab is spacing, and becomes one space below.
     */
    private val INVISIBLE = Regex("""[\u0000-\u0008\u000B-\u001F\u007F\u202A-\u202E\u2066-\u2069]""")

    private val ENTITIES = listOf(
        "&lt;" to "<",
        "&gt;" to ">",
        "&quot;" to "\"",
        "&#39;" to "'",
        "&nbsp;" to " ",
        // Last, so that "&amp;lt;" reads "&lt;" and not "<".
        "&amp;" to "&"
    )

    /**
     * The plain-text "What's new" of [releaseBody], or `null` when it has none.
     *
     * `null` when the body is `null`, when either marker is missing, when the closing marker
     * comes before the opening one, or when nothing is left after cleaning.
     */
    fun extract(releaseBody: String?): String? {
        val body = releaseBody ?: return null
        val open = body.indexOf(OPEN_MARKER)
        if (open < 0) return null
        val contentStart = open + OPEN_MARKER.length
        val close = body.indexOf(CLOSE_MARKER, contentStart)
        if (close < 0) return null

        val plain = toPlainText(body.substring(contentStart, close))
        return if (plain.isEmpty()) null else cap(plain)
    }

    /** Removes HTML and Markdown markup and normalises the spacing. */
    internal fun toPlainText(section: String): String {
        var text = section.replace("\r\n", "\n").replace('\r', '\n')
        text = HTML_COMMENT.replace(text, "")
        text = HTML_BREAK.replace(text, "\n")
        text = HTML_TAG.replace(text, "")
        ENTITIES.forEach { (entity, character) -> text = text.replace(entity, character) }
        text = INVISIBLE.replace(text, "")

        text = text.lines().joinToString("\n") { line ->
            var cleaned = HEADING_PREFIX.replace(line, "")
            cleaned = QUOTE_PREFIX.replace(cleaned, "")
            cleaned = BULLET_PREFIX.replace(cleaned, "• ")
            cleaned = MARKDOWN_IMAGE.replace(cleaned, "$1")
            cleaned = MARKDOWN_LINK.replace(cleaned, "$1")
            cleaned = MARKDOWN_STRONG.replace(cleaned, "")
            cleaned = MARKDOWN_EMPHASIS.replace(cleaned, "$1")
            cleaned = cleaned.replace("`", "")
            INLINE_SPACE.replace(cleaned, " ").trim()
        }

        return BLANK_LINES.replace(text, "\n\n").trim()
    }

    /**
     * Cuts [text] to at most [MAX_CHARS], at the last space when that does not lose more
     * than half of it, and ends it with an ellipsis.
     */
    internal fun cap(text: String): String {
        if (text.length <= MAX_CHARS) return text
        val room = MAX_CHARS - ELLIPSIS.length
        // Never half of a character outside the Basic Multilingual Plane, such as an emoji.
        val hard = text.substring(0, room).let {
            if (it.last().isHighSurrogate()) it.dropLast(1) else it
        }
        val lastSpace = hard.lastIndexOfAny(charArrayOf(' ', '\n'))
        val cut = if (lastSpace >= room / 2) hard.substring(0, lastSpace) else hard
        return cut.trimEnd() + ELLIPSIS
    }
}
