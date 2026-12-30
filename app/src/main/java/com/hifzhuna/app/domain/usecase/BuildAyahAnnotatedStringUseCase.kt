package com.hifzhuna.app.domain.usecase

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.hifzhuna.app.core.designsystem.TajwidColorPalette
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.model.TajwidRuleType
import javax.inject.Inject

data class WordBoundary(
    val start: Int,
    val end: Int
)

data class TajwidColorRange(
    val startIndex: Int,
    val endIndex: Int,
    val ruleType: TajwidRuleType
)

data class AyahRenderInput(
    val ayahId: Int,
    val ayahNumber: Int,
    val textArabic: String,
    val tajwidSpans: List<TajwidColorRange>,
    val wordBoundaries: List<WordBoundary>,
    val isBookmarked: Boolean = false,
    val isLastRead: Boolean = false,
    val isPlayingAudio: Boolean = false
)

data class MushafMaskColors(
    val normalTextColor: Color,
    val hiddenWordBackground: Color,
    val peekedWordTextColor: Color,
    val peekedWordBackground: Color,
    val ayahMarkerColor: Color,
    val activeAyahMarkerColor: Color,
    val activeAyahBackground: Color
)

class BuildAyahAnnotatedStringUseCase @Inject constructor() {

    companion object {
        const val TAG_AYAH = "AYAH"
        const val TAG_WORD = "WORD"
        private val WHITESPACE_TOKEN_REGEX = Regex("\\S+")
    }

    fun buildInlineChunk(
        ayahs: List<AyahRenderInput>,
        mode: MushafMode,
        peekedWords: Set<Pair<Int, Int>>,
        tajwidColors: TajwidColorPalette,
        maskColors: MushafMaskColors
    ): AnnotatedString = buildAnnotatedString {
        ayahs.forEachIndexed { idx, ayah ->
            appendAyah(
                builder = this,
                ayah = ayah,
                mode = mode,
                peekedWords = peekedWords,
                tajwidColors = tajwidColors,
                maskColors = maskColors
            )
            if (idx < ayahs.lastIndex) {
                append(" ")
            }
        }
    }

    fun buildSingleAyah(
        ayah: AyahRenderInput,
        mode: MushafMode,
        peekedWords: Set<Pair<Int, Int>>,
        tajwidColors: TajwidColorPalette,
        maskColors: MushafMaskColors
    ): AnnotatedString = buildAnnotatedString {
        appendAyah(
            builder = this,
            ayah = ayah,
            mode = mode,
            peekedWords = peekedWords,
            tajwidColors = tajwidColors,
            maskColors = maskColors
        )
    }

    private fun filterAndTrimRealWords(
        text: String,
        boundaries: List<WordBoundary>
    ): List<WordBoundary> {
        return boundaries.mapNotNull { boundary ->
            var s = boundary.start.coerceIn(0, text.length)
            var e = boundary.end.coerceIn(s, text.length)
            while (s < e && isQuranAnnotationMark(text[s])) s++
            while (e > s && isQuranAnnotationMark(text[e - 1])) e--
            if (s >= e) return@mapNotNull null

            val token = text.substring(s, e)
            if (isRealWordToken(token)) WordBoundary(s, e) else null
        }
    }

    private fun isQuranAnnotationMark(ch: Char): Boolean {
        return ch in '\u06D6'..'\u06ED' || ch == '\u06E9'
    }

    private fun isRealWordToken(token: String): Boolean {
        return token.any { ch ->
            ch in '\u0621'..'\u063A' ||
                    ch in '\u0641'..'\u064A' ||
                    ch == '\u0671' ||
                    ch == '\u066E' ||
                    ch == '\u066F' ||
                    ch == '\u06CC' ||
                    ch in 'A'..'Z' ||
                    ch in 'a'..'z'
        }
    }

    private fun appendAyah(
        builder: AnnotatedString.Builder,
        ayah: AyahRenderInput,
        mode: MushafMode,
        peekedWords: Set<Pair<Int, Int>>,
        tajwidColors: TajwidColorPalette,
        maskColors: MushafMaskColors
    ) {
        val ayahStart = builder.length
        val text = ayah.textArabic
        builder.append(text)

        val rawWords = ayah.wordBoundaries.ifEmpty {
            parseFallbackWordBoundaries(text)
        }
        val words = filterAndTrimRealWords(text, rawWords)
        val wordCount = words.size

        if (ayah.isPlayingAudio) {
            builder.addStyle(
                style = SpanStyle(background = maskColors.activeAyahBackground),
                start = ayahStart,
                end = ayahStart + text.length
            )
        }

        when (mode) {
            MushafMode.NORMAL,
            MushafMode.TERJEMAH -> {
                ayah.tajwidSpans.forEach { span ->
                    val s = span.startIndex.coerceIn(0, text.length)
                    val e = span.endIndex.coerceIn(s, text.length)
                    if (s < e) {
                        builder.addStyle(
                            style = SpanStyle(color = tajwidColors.colorFor(span.ruleType)),
                            start = ayahStart + s,
                            end = ayahStart + e
                        )
                    }
                }
            }

            MushafMode.TAHFIDZ_1,
            MushafMode.TAHFIDZ_2,
            MushafMode.MUROJAAH -> {
                words.forEachIndexed { wordIndex, boundary ->
                    val isHiddenByMode = shouldHideWord(
                        mode = mode,
                        wordIndex = wordIndex,
                        wordCount = wordCount
                    )
                    if (isHiddenByMode) {
                        val absStart = ayahStart + boundary.start.coerceIn(0, text.length)
                        val absEnd = ayahStart + boundary.end.coerceIn(0, text.length)
                        if (absStart < absEnd) {
                            val isPeeked = (ayah.ayahId to wordIndex) in peekedWords
                            if (isPeeked) {
                                builder.addStyle(
                                    style = SpanStyle(
                                        color = maskColors.peekedWordTextColor,
                                        background = maskColors.peekedWordBackground,
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    start = absStart,
                                    end = absEnd
                                )
                            } else {
                                builder.addStyle(
                                    style = SpanStyle(
                                        color = Color.Transparent,
                                        background = maskColors.hiddenWordBackground
                                    ),
                                    start = absStart,
                                    end = absEnd
                                )
                            }
                            builder.addStringAnnotation(
                                tag = TAG_WORD,
                                annotation = "${ayah.ayahId}:$wordIndex",
                                start = absStart,
                                end = absEnd
                            )
                        }
                    }
                }
            }
        }

        builder.append(" ")
        val markerStart = builder.length
        builder.append(formatAyahEndMarker(ayah.ayahNumber))
        val markerEnd = builder.length

        val markerColor = if (ayah.isBookmarked || ayah.isLastRead || ayah.isPlayingAudio) {
            maskColors.activeAyahMarkerColor
        } else {
            maskColors.ayahMarkerColor
        }
        builder.addStyle(
            style = SpanStyle(
                color = markerColor,
                fontWeight = FontWeight.SemiBold
            ),
            start = markerStart,
            end = markerEnd
        )

        builder.addStringAnnotation(
            tag = TAG_AYAH,
            annotation = ayah.ayahId.toString(),
            start = ayahStart,
            end = markerEnd
        )
    }

    private fun shouldHideWord(
        mode: MushafMode,
        wordIndex: Int,
        wordCount: Int
    ): Boolean {
        if (wordCount <= 0) return false
        return when (mode) {
            MushafMode.NORMAL,
            MushafMode.TERJEMAH -> false

            // Tahfidz Mode 1: tutup kata secara selang-seling
            MushafMode.TAHFIDZ_1 -> wordIndex % 2 == 1

            // Tahfidz Mode 2: tampil kata ke-1, tutup kata ke-2 & ke-3, tampil kata ke-4, dst;
            // kata pertama & terakhir selalu tampil.
            MushafMode.TAHFIDZ_2 -> {
                if (wordIndex == 0 || wordIndex == wordCount - 1) {
                    false
                } else {
                    wordIndex % 3 != 0
                }
            }

            // Mode Muroja'ah: tampilkan kata pertama, tengah, akhir;
            // jika ayat > 20 kata, tampilkan pula kelipatan kata ke-10.
            MushafMode.MUROJAAH -> {
                val isFirst = wordIndex == 0
                val isMiddle = wordIndex == wordCount / 2
                val isLast = wordIndex == wordCount - 1
                val isTenthMultiple = wordCount > 20 && ((wordIndex + 1) % 10 == 0)
                !(isFirst || isMiddle || isLast || isTenthMultiple)
            }
        }
    }

    private fun parseFallbackWordBoundaries(text: String): List<WordBoundary> =
        WHITESPACE_TOKEN_REGEX.findAll(text)
            .map { WordBoundary(start = it.range.first, end = it.range.last + 1) }
            .let { filterAndTrimRealWords(text, it.toList()) }

    fun parseWordRangesString(raw: String): List<WordBoundary> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",").mapNotNull { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val s = parts[0].toIntOrNull()
                val e = parts[1].toIntOrNull()
                if (s != null && e != null && s < e) WordBoundary(s, e) else null
            } else {
                null
            }
        }
    }

    fun formatAyahEndMarker(ayahNumber: Int): String {
        val easternDigits = ayahNumber.toString().map { ch ->
            if (ch in '0'..'9') ('\u0660' + (ch - '0')) else ch
        }.joinToString("")
        return "\u06DD$easternDigits"
    }
}