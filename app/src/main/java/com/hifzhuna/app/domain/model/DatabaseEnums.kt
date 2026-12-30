package com.hifzhuna.app.domain.model

enum class RevelationType {
    MAKKIYAH,
    MADANIYAH
}

enum class TajwidRuleType {
    GHUNNAH,
    IDGHAM_BIGHUNNAH,
    IDGHAM_BILAGHUNNAH,
    IDGHAM_MUTAMATSILAIN,
    IDGHAM_MUTAJANISAIN,
    IDGHAM_MUTAQARIBAIN,
    IDGHAM_SYAFAWI,
    IKHFA_HAQIQI,
    IKHFA_SYAFAWI,
    IQLAB,
    QALQALAH,
    MAD_WAJIB_MUTTASHIL,
    MAD_JAIZ_MUNFASHIL,
    MAD_LAZIM,
    MAD_ARIDH_LISSUKUN,
    LAFZUL_JALALAH_TAFKHIM,
    LAFZUL_JALALAH_TARQIQ
}

enum class MushafMode {
    NORMAL,
    TAHFIDZ_1,
    TAHFIDZ_2,
    MUROJAAH,
    TERJEMAH
}

enum class AudioDownloadStatus {
    NOT_DOWNLOADED,
    QUEUED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

enum class HafalanStatus {
    BELUM_DICEK,
    ULANGI,
    MUROJAAH,
    LULUS
}