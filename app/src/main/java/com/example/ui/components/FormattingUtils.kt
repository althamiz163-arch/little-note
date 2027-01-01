package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

/**
 * 1:1 offset-preserving VisualTransformation so BasicTextField cursors and selection
 * stay rock-solid while rendering **bold**, *italic*, __underline__, # Headings, bullets,
 * and [ ] / [x] tasks directly inside the journal page.
 */
class JournalMarkdownTransformation(
    private val markerColor: Color,
    private val accentColor: Color,
    private val doneColor: Color,
    private val headingSizeSp: Float,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val builder = AnnotatedString.Builder(raw)

        // Line-based styles: headings, bullets, checklists
        var lineStart = 0
        while (lineStart < raw.length) {
            val nl = raw.indexOf('\n', lineStart)
            val lineEnd = if (nl == -1) raw.length else nl
            val line = raw.substring(lineStart, lineEnd)

            when {
                line.startsWith("# ") -> {
                    builder.addStyle(
                        SpanStyle(color = markerColor),
                        lineStart,
                        lineStart + 2,
                    )
                    if (lineEnd > lineStart + 2) {
                        builder.addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = headingSizeSp.sp,
                                color = accentColor,
                            ),
                            lineStart + 2,
                            lineEnd,
                        )
                    }
                }
                line.startsWith("• ") || line.startsWith("- ") -> {
                    builder.addStyle(
                        SpanStyle(color = accentColor, fontWeight = FontWeight.Bold),
                        lineStart,
                        lineStart + 1,
                    )
                }
                line.startsWith("[x] ") || line.startsWith("[X] ") -> {
                    builder.addStyle(
                        SpanStyle(color = accentColor, fontWeight = FontWeight.Bold),
                        lineStart,
                        lineStart + 3,
                    )
                    if (lineEnd > lineStart + 4) {
                        builder.addStyle(
                            SpanStyle(
                                color = doneColor,
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            lineStart + 4,
                            lineEnd,
                        )
                    }
                }
                line.startsWith("[ ] ") -> {
                    builder.addStyle(
                        SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold),
                        lineStart,
                        lineStart + 3,
                    )
                }
            }

            if (nl == -1) break
            lineStart = nl + 1
        }

        // Inline **bold**
        applyPairedInlineStyle(
            raw = raw,
            builder = builder,
            marker = "**",
            contentStyle = SpanStyle(fontWeight = FontWeight.Bold),
            markerStyle = SpanStyle(color = markerColor),
        )

        // Inline __underline__
        applyPairedInlineStyle(
            raw = raw,
            builder = builder,
            marker = "__",
            contentStyle = SpanStyle(textDecoration = TextDecoration.Underline),
            markerStyle = SpanStyle(color = markerColor),
        )

        // Inline *italic* (skipping ** pairs)
        var i = 0
        while (i < raw.length) {
            if (raw[i] == '*' && (i + 1 >= raw.length || raw[i + 1] != '*') && (i == 0 || raw[i - 1] != '*')) {
                var close = i + 1
                var found = -1
                while (close < raw.length) {
                    if (raw[close] == '\n') break
                    if (raw[close] == '*' &&
                        (close + 1 >= raw.length || raw[close + 1] != '*') &&
                        raw[close - 1] != '*'
                    ) {
                        found = close
                        break
                    }
                    close++
                }
                if (found > i + 1) {
                    builder.addStyle(SpanStyle(color = markerColor), i, i + 1)
                    builder.addStyle(SpanStyle(fontStyle = FontStyle.Italic), i + 1, found)
                    builder.addStyle(SpanStyle(color = markerColor), found, found + 1)
                    i = found + 1
                    continue
                }
            }
            i++
        }

        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }

    private fun applyPairedInlineStyle(
        raw: String,
        builder: AnnotatedString.Builder,
        marker: String,
        contentStyle: SpanStyle,
        markerStyle: SpanStyle,
    ) {
        val mLen = marker.length
        var start = 0
        while (start < raw.length) {
            val openIdx = raw.indexOf(marker, start)
            if (openIdx == -1) break
            val closeIdx = raw.indexOf(marker, openIdx + mLen)
            if (closeIdx == -1) break
            // Avoid spanning across empty markers or unrelated blank lines
            if (closeIdx > openIdx + mLen && !raw.substring(openIdx + mLen, closeIdx).contains("\n\n")) {
                builder.addStyle(markerStyle, openIdx, openIdx + mLen)
                builder.addStyle(contentStyle, openIdx + mLen, closeIdx)
                builder.addStyle(markerStyle, closeIdx, closeIdx + mLen)
                start = closeIdx + mLen
            } else {
                start = openIdx + mLen
            }
        }
    }
}

fun applyWrapFormatting(value: TextFieldValue, marker: String): TextFieldValue {
    val text = value.text
    val start = value.selection.min.coerceIn(0, text.length)
    val end = value.selection.max.coerceIn(0, text.length)

    if (start == end) {
        val insertion = "$marker$marker"
        val newText = text.substring(0, start) + insertion + text.substring(end)
        val cursor = start + marker.length
        return TextFieldValue(newText, TextRange(cursor))
    }

    val selected = text.substring(start, end)
    // Toggle off if already wrapped
    val alreadyInside = selected.startsWith(marker) && selected.endsWith(marker) && selected.length >= marker.length * 2
    if (alreadyInside) {
        val unwrapped = selected.removePrefix(marker).removeSuffix(marker)
        val newText = text.substring(0, start) + unwrapped + text.substring(end)
        return TextFieldValue(newText, TextRange(start, start + unwrapped.length))
    }

    val wrapped = "$marker$selected$marker"
    val newText = text.substring(0, start) + wrapped + text.substring(end)
    return TextFieldValue(newText, TextRange(start, start + wrapped.length))
}

fun toggleLinePrefix(value: TextFieldValue, prefix: String): TextFieldValue {
    val text = value.text
    val selStart = value.selection.min.coerceIn(0, text.length)
    val lineStart = text.lastIndexOf('\n', (selStart - 1).coerceAtLeast(0)).let {
        if (selStart == 0 || it == -1) 0 else it + 1
    }
    val nextNl = text.indexOf('\n', lineStart)
    val lineEnd = if (nextNl == -1) text.length else nextNl
    val line = text.substring(lineStart, lineEnd)

    val knownPrefixes = listOf("# ", "• ", "- ", "[ ] ", "[x] ", "[X] ")
    val existing = knownPrefixes.firstOrNull { line.startsWith(it) }

    val newLine: String
    val delta: Int
    if (existing == prefix) {
        newLine = line.removePrefix(prefix)
        delta = -prefix.length
    } else if (existing != null && prefix != "• " || (existing != null)) {
        newLine = prefix + line.removePrefix(existing)
        delta = prefix.length - existing.length
    } else {
        newLine = prefix + line
        delta = prefix.length
    }

    val newText = text.substring(0, lineStart) + newLine + text.substring(lineEnd)
    val newCursor = (selStart + delta).coerceIn(lineStart, newText.length)
    return TextFieldValue(newText, TextRange(newCursor))
}

fun insertBulletNewlineIfNeeded(oldText: String, newValue: TextFieldValue): TextFieldValue {
    if (newValue.text.length != oldText.length + 1) return newValue
    val cursor = newValue.selection.start
    if (cursor <= 0 || newValue.text[cursor - 1] != '\n') return newValue

    val prevLineEnd = cursor - 1
    val prevLineStart = newValue.text.lastIndexOf('\n', (prevLineEnd - 1).coerceAtLeast(0)).let {
        if (prevLineEnd == 0 || it == -1) 0 else it + 1
    }
    val prevLine = newValue.text.substring(prevLineStart, prevLineEnd)
    val contPrefix = when {
        prevLine.startsWith("• ") -> if (prevLine.trim() == "•") null else "• "
        prevLine.startsWith("- ") -> if (prevLine.trim() == "-") null else "- "
        prevLine.startsWith("[ ] ") -> if (prevLine.trim() == "[ ]") null else "[ ] "
        prevLine.startsWith("[x] ") -> if (prevLine.trim() == "[x]") null else "[ ] "
        else -> return newValue
    }

    return if (contPrefix == null) {
        // Clear empty bullet line when user presses enter
        val cleared = newValue.text.substring(0, prevLineStart) + "\n" + newValue.text.substring(cursor)
        TextFieldValue(cleared, TextRange(prevLineStart + 1))
    } else {
        val continued = newValue.text.substring(0, cursor) + contPrefix + newValue.text.substring(cursor)
        TextFieldValue(continued, TextRange(cursor + contPrefix.length))
    }
}

fun toggleCheckboxInContent(content: String, lineIndex: Int): String {
    val lines = content.split("\n").toMutableList()
    if (lineIndex !in lines.indices) return content
    val line = lines[lineIndex]
    lines[lineIndex] = when {
        line.startsWith("[ ] ") -> "[x] " + line.removePrefix("[ ] ")
        line.startsWith("[x] ") -> "[ ] " + line.removePrefix("[x] ")
        line.startsWith("[X] ") -> "[ ] " + line.removePrefix("[X] ")
        else -> line
    }
    return lines.joinToString("\n")
}
