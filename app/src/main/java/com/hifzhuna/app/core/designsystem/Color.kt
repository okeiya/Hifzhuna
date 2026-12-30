package com.hifzhuna.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.hifzhuna.app.domain.model.TajwidRuleType

// ============================================================================
// Tailwind CSS Palette Tokens
// ============================================================================

val PureWhite = Color(0xFFFFFFFF)

// Slate (Teks, Border, dan Permukaan Mode Dark)
val Slate50 = Color(0xFFF8FAFC)
val Slate100 = Color(0xFFF1F5F9)
val Slate200 = Color(0xFFE2E8F0)
val Slate400 = Color(0xFF94A3B8)
val Slate500 = Color(0xFF64748B)
val Slate600 = Color(0xFF475569)
val Slate700 = Color(0xFF334155)
val Slate800 = Color(0xFF1E293B)
val Slate900 = Color(0xFF0F172A)
val Slate950 = Color(0xFF020617)

// Teal (Aksen & Primary Mode Normal dan Dark)
val Teal50 = Color(0xFFF0FDFA)
val Teal100 = Color(0xFFCCFBF1)
val Teal400 = Color(0xFF2DD4BF)
val Teal500 = Color(0xFF14B8A6)
val Teal600 = Color(0xFF0D9488)
val Teal700 = Color(0xFF0F766E)
val Teal900 = Color(0xFF134E4A)

// Semantik Status Hafalan & Error
val Amber600 = Color(0xFFD97706)
val Amber400 = Color(0xFFFBBF24)
val Rose600 = Color(0xFFE11D48)
val Rose400 = Color(0xFFFB7185)
val Emerald600 = Color(0xFF059669)
val Emerald400 = Color(0xFF34D399)
val Sky600 = Color(0xFF0284C7)
val Sky400 = Color(0xFF38BDF8)

// ============================================================================
// Extended Theme Tokens (Border, Highlight, Masking Kata, Status Hafalan)
// ============================================================================

@Immutable
data class HifzhunaExtendedColors(
    val cardBackground: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val highlightSurface: Color,
    val hiddenWordBackground: Color,
    val hiddenWordUnderline: Color,
    val statusBelumDicek: Color,
    val statusUlangi: Color,
    val statusMurojaah: Color,
    val statusLulus: Color
)

val LightHifzhunaColors = HifzhunaExtendedColors(
    cardBackground = PureWhite,
    cardBorder = Slate200,
    textPrimary = Slate900,
    textSecondary = Slate600,
    highlightSurface = Teal50,
    hiddenWordBackground = Slate100,
    hiddenWordUnderline = Slate400,
    statusBelumDicek = Slate600,
    statusUlangi = Rose600,
    statusMurojaah = Amber600,
    statusLulus = Emerald600
)

val DarkHifzhunaColors = HifzhunaExtendedColors(
    cardBackground = Slate900,
    cardBorder = Slate700,
    textPrimary = Slate50,
    textSecondary = Slate400,
    highlightSurface = Teal900,
    hiddenWordBackground = Slate800,
    hiddenWordUnderline = Slate500,
    statusBelumDicek = Slate400,
    statusUlangi = Rose400,
    statusMurojaah = Amber400,
    statusLulus = Emerald400
)

// ============================================================================
// Dua Set Palet Warna Hukum Tajwid (Mode Normal & Mode Dark)
// ============================================================================

@Immutable
data class TajwidColorPalette(
    val ghunnah: Color,
    val idghamBighunnah: Color,
    val idghamBilaghunnah: Color,
    val idghamMutamatsilain: Color,
    val idghamMutajanisain: Color,
    val idghamMutaqaribain: Color,
    val idghamSyafawi: Color,
    val ikhfaHaqiqi: Color,
    val ikhfaSyafawi: Color,
    val iqlab: Color,
    val qalqalah: Color,
    val madWajibMuttashil: Color,
    val madJaizMunfashil: Color,
    val madLazim: Color,
    val madAridhLissukun: Color,
    val lafzulJalalahTafkhim: Color,
    val lafzulJalalahTarqiq: Color
) {
    fun colorFor(ruleType: TajwidRuleType): Color = when (ruleType) {
        TajwidRuleType.GHUNNAH -> ghunnah
        TajwidRuleType.IDGHAM_BIGHUNNAH -> idghamBighunnah
        TajwidRuleType.IDGHAM_BILAGHUNNAH -> idghamBilaghunnah
        TajwidRuleType.IDGHAM_MUTAMATSILAIN -> idghamMutamatsilain
        TajwidRuleType.IDGHAM_MUTAJANISAIN -> idghamMutajanisain
        TajwidRuleType.IDGHAM_MUTAQARIBAIN -> idghamMutaqaribain
        TajwidRuleType.IDGHAM_SYAFAWI -> idghamSyafawi
        TajwidRuleType.IKHFA_HAQIQI -> ikhfaHaqiqi
        TajwidRuleType.IKHFA_SYAFAWI -> ikhfaSyafawi
        TajwidRuleType.IQLAB -> iqlab
        TajwidRuleType.QALQALAH -> qalqalah
        TajwidRuleType.MAD_WAJIB_MUTTASHIL -> madWajibMuttashil
        TajwidRuleType.MAD_JAIZ_MUNFASHIL -> madJaizMunfashil
        TajwidRuleType.MAD_LAZIM -> madLazim
        TajwidRuleType.MAD_ARIDH_LISSUKUN -> madAridhLissukun
        TajwidRuleType.LAFZUL_JALALAH_TAFKHIM -> lafzulJalalahTafkhim
        TajwidRuleType.LAFZUL_JALALAH_TARQIQ -> lafzulJalalahTarqiq
    }
}

val LightTajwidColors = TajwidColorPalette(
    ghunnah = Color(0xFFD97706),               // Amber-600
    idghamBighunnah = Color(0xFF7C3AED),       // Violet-600
    idghamBilaghunnah = Color(0xFF64748B),     // Slate-500
    idghamMutamatsilain = Color(0xFFA21CAF),   // Fuchsia-700
    idghamMutajanisain = Color(0xFF9333EA),    // Purple-600
    idghamMutaqaribain = Color(0xFF6D28D9),    // Violet-700
    idghamSyafawi = Color(0xFF4F46E5),         // Indigo-600
    ikhfaHaqiqi = Color(0xFFE11D48),           // Rose-600
    ikhfaSyafawi = Color(0xFFDB2777),          // Pink-600
    iqlab = Color(0xFF0284C7),                 // Sky-600
    qalqalah = Color(0xFF059669),              // Emerald-600
    madWajibMuttashil = Color(0xFFB91C1C),     // Red-700
    madJaizMunfashil = Color(0xFFEA580C),      // Orange-600
    madLazim = Color(0xFF1D4ED8),              // Blue-700
    madAridhLissukun = Color(0xFF0F766E),      // Teal-700
    lafzulJalalahTafkhim = Color(0xFFB45309),  // Amber-700
    lafzulJalalahTarqiq = Color(0xFF0369A1)    // Sky-700
)

val DarkTajwidColors = TajwidColorPalette(
    ghunnah = Color(0xFFFBBF24),               // Amber-400
    idghamBighunnah = Color(0xFFA78BFA),       // Violet-400
    idghamBilaghunnah = Color(0xFF94A3B8),     // Slate-400
    idghamMutamatsilain = Color(0xFFE879F9),   // Fuchsia-400
    idghamMutajanisain = Color(0xFFC084FC),    // Purple-400
    idghamMutaqaribain = Color(0xFFDDD6FE),    // Violet-200
    idghamSyafawi = Color(0xFF818CF8),         // Indigo-400
    ikhfaHaqiqi = Color(0xFFFB7185),           // Rose-400
    ikhfaSyafawi = Color(0xFFF472B6),          // Pink-400
    iqlab = Color(0xFF38BDF8),                 // Sky-400
    qalqalah = Color(0xFF34D399),              // Emerald-400
    madWajibMuttashil = Color(0xFFF87171),     // Red-400
    madJaizMunfashil = Color(0xFFFB923C),      // Orange-400
    madLazim = Color(0xFF60A5FA),              // Blue-400
    madAridhLissukun = Color(0xFF2DD4BF),      // Teal-400
    lafzulJalalahTafkhim = Color(0xFFFCD34D),  // Amber-300
    lafzulJalalahTarqiq = Color(0xFF7DD3FC)    // Sky-300
)