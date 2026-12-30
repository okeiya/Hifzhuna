package com.hifzhuna.app.core.designsystem

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import java.util.Locale

@Immutable
data class QuranFontPack(
    val mushafFontFamily: FontFamily,
    val surahNameFontFamily: FontFamily,
    val hasSurahNameV4Font: Boolean
)

object QuranFontLoader {

    private const val MUSHAF_DIGITAL_KHATT_PATH = "fonts/DigitalKhattV2.otf"
    private const val MUSHAF_FALLBACK_PATH = "fonts/uthmanic_naskh.ttf"
    private const val SURAH_NAME_V4_TTF_PATH = "fonts/surah-name-v4.ttf"
    private const val SURAH_NAME_V4_OTF_PATH = "fonts/surah-name-v4.otf"

    fun load(context: Context): QuranFontPack {
        val mushafFont = loadAssetFontOrNull(context, MUSHAF_DIGITAL_KHATT_PATH)
            ?: loadAssetFontOrNull(context, MUSHAF_FALLBACK_PATH)
            ?: FontFamily.Serif

        val surahV4Font = loadAssetFontOrNull(context, SURAH_NAME_V4_TTF_PATH)
            ?: loadAssetFontOrNull(context, SURAH_NAME_V4_OTF_PATH)

        return QuranFontPack(
            mushafFontFamily = mushafFont,
            surahNameFontFamily = surahV4Font ?: mushafFont,
            hasSurahNameV4Font = surahV4Font != null
        )
    }

    /**
     * Surah Name V4 menggunakan kode ligature ASCII "surah001" .. "surah114".
     */
    fun surahLigatureCode(surahId: Int): String =
        String.format(Locale.US, "surah%03d", surahId.coerceIn(1, 114))

    private fun loadAssetFontOrNull(context: Context, assetPath: String): FontFamily? {
        return try {
            context.assets.open(assetPath).close()
            FontFamily(Font(assetPath, context.assets))
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun rememberQuranFontPack(): QuranFontPack {
    val context = LocalContext.current
    return remember(context) { QuranFontLoader.load(context) }
}