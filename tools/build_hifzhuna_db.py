#!/usr/bin/env python3
"""
Generator SQLite pre-packaged (hifzhuna.db) dari dataset resmi Tanzil.net.
Mendukung format XML maupun TXT (surah|ayah|text) tanpa memodifikasi huruf/harakat Uthmani.

Contoh penggunaan:
  python build_hifzhuna_db.py \
    --quran quran-uthmani.xml \
    --translation id.indonesian.txt \
    --metadata quran-data.xml \
    --output ../app/src/main/assets/databases/hifzhuna.db
"""

import argparse
import json
import os
import re
import sqlite3
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Dict, List, Optional, Tuple

# Metadata resmi 114 Surah (id, name_latin, name_indonesian, revelation_type, ayah_count)
SURAH_META: List[Tuple[int, str, str, str, int]] = [
    (1, "Al-Fatihah", "Pembukaan", "MAKKIYAH", 7),
    (2, "Al-Baqarah", "Sapi Betina", "MADANIYAH", 286),
    (3, "Ali 'Imran", "Keluarga Imran", "MADANIYAH", 200),
    (4, "An-Nisa'", "Wanita", "MADANIYAH", 176),
    (5, "Al-Ma'idah", "Hidangan", "MADANIYAH", 120),
    (6, "Al-An'am", "Binatang Ternak", "MAKKIYAH", 165),
    (7, "Al-A'raf", "Tempat Tertinggi", "MAKKIYAH", 206),
    (8, "Al-Anfal", "Rampasan Perang", "MADANIYAH", 75),
    (9, "At-Taubah", "Pengampunan", "MADANIYAH", 129),
    (10, "Yunus", "Nabi Yunus", "MAKKIYAH", 109),
    (11, "Hud", "Nabi Hud", "MAKKIYAH", 123),
    (12, "Yusuf", "Nabi Yusuf", "MAKKIYAH", 111),
    (13, "Ar-Ra'd", "Guruh", "MADANIYAH", 43),
    (14, "Ibrahim", "Nabi Ibrahim", "MAKKIYAH", 52),
    (15, "Al-Hijr", "Negeri Kaum Tsamud", "MAKKIYAH", 99),
    (16, "An-Nahl", "Lebah", "MAKKIYAH", 128),
    (17, "Al-Isra'", "Perjalanan Malam", "MAKKIYAH", 111),
    (18, "Al-Kahf", "Penghuni Gua", "MAKKIYAH", 110),
    (19, "Maryam", "Maryam", "MAKKIYAH", 98),
    (20, "Ta Ha", "Ta Ha", "MAKKIYAH", 135),
    (21, "Al-Anbiya'", "Para Nabi", "MAKKIYAH", 112),
    (22, "Al-Hajj", "Haji", "MADANIYAH", 78),
    (23, "Al-Mu'minun", "Orang-orang Mukmin", "MAKKIYAH", 118),
    (24, "An-Nur", "Cahaya", "MADANIYAH", 64),
    (25, "Al-Furqan", "Pembeda", "MAKKIYAH", 77),
    (26, "Asy-Syu'ara'", "Para Penyair", "MAKKIYAH", 227),
    (27, "An-Naml", "Semut", "MAKKIYAH", 93),
    (28, "Al-Qasas", "Kisah-kisah", "MAKKIYAH", 88),
    (29, "Al-'Ankabut", "Laba-laba", "MAKKIYAH", 69),
    (30, "Ar-Rum", "Bangsa Romawi", "MAKKIYAH", 60),
    (31, "Luqman", "Luqman", "MAKKIYAH", 34),
    (32, "As-Sajdah", "Sujud", "MAKKIYAH", 30),
    (33, "Al-Ahzab", "Golongan yang Bersekutu", "MADANIYAH", 73),
    (34, "Saba'", "Kaum Saba'", "MAKKIYAH", 54),
    (35, "Fatir", "Pencipta", "MAKKIYAH", 45),
    (36, "Ya Sin", "Ya Sin", "MAKKIYAH", 83),
    (37, "As-Saffat", "Barisan-barisan", "MAKKIYAH", 182),
    (38, "Sad", "Sad", "MAKKIYAH", 88),
    (39, "Az-Zumar", "Rombongan", "MAKKIYAH", 75),
    (40, "Ghafir", "Yang Mengampuni", "MAKKIYAH", 85),
    (41, "Fussilat", "Yang Dijelaskan", "MAKKIYAH", 54),
    (42, "Asy-Syura", "Musyawarah", "MAKKIYAH", 53),
    (43, "Az-Zukhruf", "Perhiasan", "MAKKIYAH", 89),
    (44, "Ad-Dukhan", "Kabut", "MAKKIYAH", 59),
    (45, "Al-Jasiyah", "Yang Berlutut", "MAKKIYAH", 37),
    (46, "Al-Ahqaf", "Bukit-bukit Pasir", "MAKKIYAH", 35),
    (47, "Muhammad", "Nabi Muhammad", "MADANIYAH", 38),
    (48, "Al-Fath", "Kemenangan", "MADANIYAH", 29),
    (49, "Al-Hujurat", "Kamar-kamar", "MADANIYAH", 18),
    (50, "Qaf", "Qaf", "MAKKIYAH", 45),
    (51, "Az-Zariyat", "Angin yang Menerbangkan", "MAKKIYAH", 60),
    (52, "At-Tur", "Bukit", "MAKKIYAH", 49),
    (53, "An-Najm", "Bintang", "MAKKIYAH", 62),
    (54, "Al-Qamar", "Bulan", "MAKKIYAH", 55),
    (55, "Ar-Rahman", "Yang Maha Pemurah", "MADANIYAH", 78),
    (56, "Al-Waqi'ah", "Hari Kiamat", "MAKKIYAH", 96),
    (57, "Al-Hadid", "Besi", "MADANIYAH", 29),
    (58, "Al-Mujadilah", "Wanita yang Mengajukan Gugatan", "MADANIYAH", 22),
    (59, "Al-Hasyr", "Pengusiran", "MADANIYAH", 24),
    (60, "Al-Mumtahanah", "Wanita yang Diuji", "MADANIYAH", 13),
    (61, "As-Saff", "Satu Barisan", "MADANIYAH", 14),
    (62, "Al-Jumu'ah", "Hari Jumat", "MADANIYAH", 11),
    (63, "Al-Munafiqun", "Orang-orang Munafik", "MADANIYAH", 11),
    (64, "At-Taghabun", "Hari Dinampakkan Kesalahan", "MADANIYAH", 18),
    (65, "At-Talaq", "Talak", "MADANIYAH", 12),
    (66, "At-Tahrim", "Mengharamkan", "MADANIYAH", 12),
    (67, "Al-Mulk", "Kerajaan", "MAKKIYAH", 30),
    (68, "Al-Qalam", "Pena", "MAKKIYAH", 52),
    (69, "Al-Haqqah", "Hari Kiamat", "MAKKIYAH", 52),
    (70, "Al-Ma'arij", "Tempat Naik", "MAKKIYAH", 44),
    (71, "Nuh", "Nabi Nuh", "MAKKIYAH", 28),
    (72, "Al-Jinn", "Jin", "MAKKIYAH", 28),
    (73, "Al-Muzzammil", "Orang yang Berselimut", "MAKKIYAH", 20),
    (74, "Al-Muddassir", "Orang yang Berkemul", "MAKKIYAH", 56),
    (75, "Al-Qiyamah", "Hari Kiamat", "MAKKIYAH", 40),
    (76, "Al-Insan", "Manusia", "MADANIYAH", 31),
    (77, "Al-Mursalat", "Malaikat yang Diutus", "MAKKIYAH", 50),
    (78, "An-Naba'", "Berita Besar", "MAKKIYAH", 40),
    (79, "An-Nazi'at", "Malaikat yang Mencabut", "MAKKIYAH", 46),
    (80, "'Abasa", "Ia Bermuka Masam", "MAKKIYAH", 42),
    (81, "At-Takwir", "Menggulung", "MAKKIYAH", 29),
    (82, "Al-Infitar", "Terbelah", "MAKKIYAH", 19),
    (83, "Al-Mutaffifin", "Orang-orang yang Curang", "MAKKIYAH", 36),
    (84, "Al-Insyiqaq", "Terbelah", "MAKKIYAH", 25),
    (85, "Al-Buruj", "Gugusan Bintang", "MAKKIYAH", 22),
    (86, "At-Tariq", "Yang Datang di Malam Hari", "MAKKIYAH", 17),
    (87, "Al-A'la", "Yang Paling Tinggi", "MAKKIYAH", 19),
    (88, "Al-Ghasyiyah", "Hari Pembalasan", "MAKKIYAH", 26),
    (89, "Al-Fajr", "Fajar", "MAKKIYAH", 30),
    (90, "Al-Balad", "Negeri", "MAKKIYAH", 20),
    (91, "Asy-Syams", "Matahari", "MAKKIYAH", 15),
    (92, "Al-Lail", "Malam", "MAKKIYAH", 21),
    (93, "Ad-Duha", "Waktu Dhuha", "MAKKIYAH", 11),
    (94, "Asy-Syarh", "Melapangkan", "MAKKIYAH", 8),
    (95, "At-Tin", "Buah Tin", "MAKKIYAH", 8),
    (96, "Al-'Alaq", "Segumpal Darah", "MAKKIYAH", 19),
    (97, "Al-Qadr", "Kemuliaan", "MAKKIYAH", 5),
    (98, "Al-Bayyinah", "Pembuktian", "MADANIYAH", 8),
    (99, "Az-Zalzalah", "Kegoncangan", "MADANIYAH", 8),
    (100, "Al-'Adiyat", "Kuda Perang yang Berlari Kencang", "MAKKIYAH", 11),
    (101, "Al-Qari'ah", "Hari Kiamat", "MAKKIYAH", 11),
    (102, "At-Takasur", "Bermegah-megahan", "MAKKIYAH", 8),
    (103, "Al-'Asr", "Masa", "MAKKIYAH", 3),
    (104, "Al-Humazah", "Pengumpat", "MAKKIYAH", 9),
    (105, "Al-Fil", "Gajah", "MAKKIYAH", 5),
    (106, "Quraisy", "Suku Quraisy", "MAKKIYAH", 4),
    (107, "Al-Ma'un", "Barang-barang yang Berguna", "MAKKIYAH", 7),
    (108, "Al-Kausar", "Nikmat yang Berlimpah", "MAKKIYAH", 3),
    (109, "Al-Kafirun", "Orang-orang Kafir", "MAKKIYAH", 6),
    (110, "An-Nasr", "Pertolongan", "MADANIYAH", 3),
    (111, "Al-Lahab", "Gejolak Api", "MAKKIYAH", 5),
    (112, "Al-Ikhlas", "Ikhlas", "MAKKIYAH", 4),
    (113, "Al-Falaq", "Waktu Subuh", "MAKKIYAH", 5),
    (114, "An-Nas", "Manusia", "MAKKIYAH", 6),
]

# Batas awal 30 Juz standar Mushaf Madinah / Tanzil (juz, surah, ayah)
JUZ_BOUNDARIES: List[Tuple[int, int, int]] = [
    (1, 1, 1), (2, 2, 142), (3, 2, 253), (4, 3, 93), (5, 4, 24),
    (6, 4, 148), (7, 5, 82), (8, 6, 111), (9, 7, 88), (10, 8, 41),
    (11, 9, 93), (12, 11, 6), (13, 12, 53), (14, 15, 1), (15, 17, 1),
    (16, 18, 75), (17, 21, 1), (18, 23, 1), (19, 25, 21), (20, 27, 56),
    (21, 29, 46), (22, 33, 31), (23, 36, 28), (24, 39, 32), (25, 41, 47),
    (26, 46, 1), (27, 51, 31), (28, 58, 1), (29, 67, 1), (30, 78, 1),
]

# Karakter dasar & tanda diakritik Uthmani Tanzil
ARABIC_BASE_LETTERS = set(
    "ابتثجحخدذرزسشصضطظعغفقكلمنهويءآأؤإئىةٱ"
)
SUKUN_MARKS = {"\u0652", "\u06E1"}  # ْ dan small high dotless head of khah ۡ
SHADDAH = "\u0651"
FATHAH_DAMMAH = {"\u064E", "\u064F"}
KASRAH = "\u0650"
TANWIN = {"\u064B", "\u064C", "\u064D", "\u08F0", "\u08F1", "\u08F2"}
SMALL_HIGH_MEEM = "\u06E2"  # Penanda Iqlab di teks Uthmani Tanzil
MADDAH = "\u0653"
HAMZAH_LETTERS = {"ء", "أ", "إ", "ؤ", "ئ", "آ"}

HARAKAT_AND_MARKS = set(
    "\u064B\u064C\u064D\u064E\u064F\u0650\u0651\u0652\u0653\u0654\u0655"
    "\u0656\u0657\u0658\u0670\u06D6\u06D7\u06D8\u06D9\u06DA\u06DB\u06DC"
    "\u06DF\u06E0\u06E1\u06E2\u06E3\u06E4\u06E5\u06E6\u06E7\u06E8\u06EA"
    "\u06EB\u06EC\u06ED"
)

IDGHAM_BIGHUNNAH_LETTERS = {"ي", "ن", "م", "و"}
IDGHAM_BILAGHUNNAH_LETTERS = {"ل", "ر"}
IKHFA_LETTERS = {"ت", "ث", "ج", "د", "ذ", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ف", "ق", "ك"}
QALQALAH_LETTERS = {"ق", "ط", "ب", "ج", "د"}
IZHAR_SYAFAWI_EXCLUDED = {"ب", "م"}
IZHAR_HALQI_WORDS_EXCEPTION = {"ٱلدُّنْيَا", "الدُّنْيَا", "بُنْيَـٰنٌ", "صِنْوَانٌ", "قِنْوَانٌ"}


def parse_tanzil_file(path: Path) -> Tuple[Dict[int, str], Dict[Tuple[int, int], str]]:
    """
    Membaca file teks/terjemahan Tanzil baik format XML maupun TXT (surah|ayah|text).
    Mengembalikan:
      - surah_names_arabic: {surah_id: name_arabic} (terisi jika XML)
      - ayahs: {(surah_id, ayah_number): text}
    """
    surah_names_arabic: Dict[int, str] = {}
    ayahs: Dict[Tuple[int, int], str] = {}

    raw = path.read_text(encoding="utf-8-sig").lstrip()
    if raw.startswith("<"):
        root = ET.fromstring(raw)
        for sura_el in root.findall("sura"):
            s_idx = int(sura_el.attrib["index"])
            if "name" in sura_el.attrib:
                surah_names_arabic[s_idx] = sura_el.attrib["name"]
            for aya_el in sura_el.findall("aya"):
                a_idx = int(aya_el.attrib["index"])
                ayahs[(s_idx, a_idx)] = aya_el.attrib["text"]
    else:
        for line in raw.splitlines():
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split("|", 2)
            if len(parts) == 3 and parts[0].isdigit() and parts[1].isdigit():
                ayahs[(int(parts[0]), int(parts[1]))] = parts[2]
    return surah_names_arabic, ayahs


def parse_quran_metadata(
    meta_path: Optional[Path],
) -> Tuple[Dict[int, str], List[Tuple[int, int, int]], List[Tuple[int, int, int]]]:
    """
    Mengambil metadata nama Arab surah, batas page, dan batas hizb quarter dari quran-data.xml jika tersedia.
    """
    surah_arabic: Dict[int, str] = {}
    page_bounds: List[Tuple[int, int, int]] = []
    hizb_bounds: List[Tuple[int, int, int]] = []

    if not meta_path or not meta_path.exists():
        return surah_arabic, page_bounds, hizb_bounds

    root = ET.parse(meta_path).getroot()
    suras_node = root.find("suras")
    if suras_node is not None:
        for s in suras_node.findall("sura"):
            if "index" in s.attrib and "name" in s.attrib:
                surah_arabic[int(s.attrib["index"])] = s.attrib["name"]

    pages_node = root.find("pages")
    if pages_node is not None:
        for p in pages_node.findall("page"):
            page_bounds.append((int(p.attrib["index"]), int(p.attrib["sura"]), int(p.attrib["aya"])))

    hizbs_node = root.find("hizbs")
    if hizbs_node is not None:
        for h in hizbs_node.findall("quarter"):
            hizb_bounds.append((int(h.attrib["index"]), int(h.attrib["sura"]), int(h.attrib["aya"])))

    return surah_arabic, page_bounds, hizb_bounds


def resolve_boundary_index(
    surah_id: int,
    ayah_num: int,
    boundaries: List[Tuple[int, int, int]],
    default_val: int = 1,
) -> int:
    if not boundaries:
        return default_val
    current = default_val
    target = (surah_id, ayah_num)
    for idx, b_surah, b_ayah in boundaries:
        if target >= (b_surah, b_ayah):
            current = idx
        else:
            break
    return current


def compute_word_boundaries(text: str) -> Tuple[int, str]:
    """
    Menghitung jumlah kata Arab dan rentang indeks karakter 'start:end' per kata.
    Token yang hanya berisi tanda waqaf (misal ۖ ۗ ۚ) tidak dihitung sebagai kata
    sehingga mode Tahfidz/Muroja'ah tidak salah menyembunyikan tanda waqaf.
    """
    ranges: List[str] = []
    for m in re.finditer(r"\S+", text):
        token = m.group(0)
        if any(ch in ARABIC_BASE_LETTERS for ch in token):
            ranges.append(f"{m.start()}:{m.end()}")
    return len(ranges), ",".join(ranges)


def _cluster_base_letters(text: str) -> List[Tuple[int, int, str, str]]:
    """
    Mengelompokkan string Arab menjadi daftar huruf dasar + harakatnya:
    [(start_idx, end_idx, base_char, marks_str), ...]
    """
    clusters: List[Tuple[int, int, str, str]] = []
    i = 0
    n = len(text)
    while i < n:
        ch = text[i]
        if ch in ARABIC_BASE_LETTERS:
            start = i
            j = i + 1
            while j < n and text[j] in HARAKAT_AND_MARKS:
                j += 1
            clusters.append((start, j, ch, text[i + 1 : j]))
            i = j
        else:
            i += 1
    return clusters


def _has_vowel_or_shaddah(marks: str) -> bool:
    for m in marks:
        if m in {"\u064E", "\u064F", "\u0650", SHADDAH} or m in TANWIN:
            return True
    return False


def _is_word_separated(text: str, end_a: int, start_b: int) -> bool:
    return " " in text[end_a:start_b]


def detect_tajwid_spans(text: str) -> List[Tuple[int, int, str]]:
    """
    Menghasilkan rentang indeks warna hukum tajwid (start_index, end_index, rule_type)
    yang selaras dengan aturan mushaf Uthmani Tanzil dan dijamin tidak tumpang tindih.
    """
    clusters = _cluster_base_letters(text)
    raw_spans: List[Tuple[int, int, str]] = []
    total = len(clusters)

    # Deteksi pengecualian Izhar Wajib (1 kata: الدنيا, بنيان, قنوان, صنوان)
    word_ranges = [m.span() for m in re.finditer(r"\S+", text)]

    def same_word(pos_a: int, pos_b: int) -> bool:
        for ws, we in word_ranges:
            if ws <= pos_a < we and ws <= pos_b < we:
                return True
        return False

    for idx, (s, e, base, marks) in enumerate(clusters):
        next_cluster = clusters[idx + 1] if idx + 1 < total else None

        # 1. Ghunnah Musyaddadah (نّ / مّ)
        if base in {"ن", "م"} and SHADDAH in marks:
            raw_spans.append((s, e, "GHUNNAH"))
            continue

        # 2. Hukum Nun Sukun & Tanwin
        is_tanwin = any(t in marks for t in TANWIN)
        is_nun_sukun = (
            base == "ن"
            and (
                any(sk in marks for sk in SUKUN_MARKS)
                or SMALL_HIGH_MEEM in marks
                or (not _has_vowel_or_shaddah(marks) and next_cluster is not None)
            )
        )

        if (is_nun_sukun or is_tanwin) and next_cluster is not None:
            ns, ne, n_base, n_marks = next_cluster
            # Pada tanwin fathah yang diikuti alif pengganti (ًا), lompati alif ke huruf berikutnya
            target_idx = idx + 1
            if is_tanwin and n_base in {"ا", "ى"} and not _has_vowel_or_shaddah(n_marks):
                if idx + 2 < total:
                    target_idx = idx + 2
            ns, ne, n_base, n_marks = clusters[target_idx]

            span_end = ne if _is_word_separated(text, e, ns) is False else e

            if SMALL_HIGH_MEEM in marks or n_base == "ب":
                raw_spans.append((s, ne, "IQLAB"))
                continue
            elif n_base in IDGHAM_BIGHUNNAH_LETTERS:
                if is_nun_sukun and same_word(s, ns):
                    # Izhar Wajib (mis. الدنيا, قنوان) -> bukan Idgham
                    pass
                else:
                    raw_spans.append((s, ne, "IDGHAM_BIGHUNNAH"))
                    continue
            elif n_base in IDGHAM_BILAGHUNNAH_LETTERS:
                raw_spans.append((s, ne, "IDGHAM_BILAGHUNNAH"))
                continue
            elif n_base in IKHFA_LETTERS:
                raw_spans.append((s, ne, "IKHFA_HAQIQI"))
                continue

        # 3. Hukum Mim Sukun
        is_mim_sukun = (
            base == "م"
            and (
                any(sk in marks for sk in SUKUN_MARKS)
                or (not _has_vowel_or_shaddah(marks) and next_cluster is not None)
            )
        )
        if is_mim_sukun and next_cluster is not None:
            ns, ne, n_base, _ = next_cluster
            if n_base == "م":
                raw_spans.append((s, ne, "IDGHAM_SYAFAWI"))
                continue
            elif n_base == "ب":
                raw_spans.append((s, ne, "IKHFA_SYAFAWI"))
                continue

        # 4. Qalqalah (ق ط ب ج د sukun)
        if base in QALQALAH_LETTERS and any(sk in marks for sk in SUKUN_MARKS):
            raw_spans.append((s, e, "QALQALAH"))
            continue

        # 5. Hukum Mad dengan tanda Maddah (\u0653)
        if MADDAH in marks and next_cluster is not None:
            ns, ne, n_base, n_marks = next_cluster
            if SHADDAH in n_marks or any(sk in n_marks for sk in SUKUN_MARKS):
                raw_spans.append((s, ne, "MAD_LAZIM"))
            elif n_base in HAMZAH_LETTERS:
                if same_word(s, ns):
                    raw_spans.append((s, ne, "MAD_WAJIB_MUTTASHIL"))
                else:
                    raw_spans.append((s, ne, "MAD_JAIZ_MUNFASHIL"))
            continue

        # 6. Lafzul Jalalah (الله) Tafkhim vs Tarqiq
        if (
            idx + 3 < total
            and base == "ا"
            and clusters[idx + 1][2] == "ل"
            and clusters[idx + 2][2] == "ل"
            and SHADDAH in clusters[idx + 2][3]
            and clusters[idx + 3][2] == "ه"
            and idx > 0
        ):
            prev_marks = clusters[idx - 1][3]
            word_end = clusters[idx + 3][1]
            if KASRAH in prev_marks:
                raw_spans.append((s, word_end, "LAFZUL_JALALAH_TARQIQ"))
            elif any(v in prev_marks for v in FATHAH_DAMMAH):
                raw_spans.append((s, word_end, "LAFZUL_JALALAH_TAFKHIM"))

    # Pastikan terurut dan bebas tumpang tindih
    raw_spans.sort(key=lambda item: (item[0], -(item[1] - item[0])))
    clean_spans: List[Tuple[int, int, str]] = []
    last_end = 0
    for s, e, rule in raw_spans:
        if 0 <= s < e <= len(text) and s >= last_end:
            clean_spans.append((s, e, rule))
            last_end = e
    return clean_spans


def load_external_tajwid_overrides(json_path: Optional[Path]) -> Dict[Tuple[int, int], List[Tuple[int, int, str]]]:
    """
    Opsional: jika Anda memiliki file JSON eksternal berisi span tajwid terkurasi
    format {"1:1": [[start, end, "RULE_TYPE"], ...]}, data tersebut akan menggantikan deteksi otomatis.
    """
    if not json_path or not json_path.exists():
        return {}
    data = json.loads(json_path.read_text(encoding="utf-8"))
    result: Dict[Tuple[int, int], List[Tuple[int, int, str]]] = {}
    for key, spans in data.items():
        s_str, a_str = key.split(":")
        result[(int(s_str), int(a_str))] = [(int(x[0]), int(x[1]), str(x[2])) for x in spans]
    return result


TAJWID_MATERIALS_SEED: List[Tuple] = [
    (
        1, "Hukum Nun Sukun & Tanwin", "Idgham Bighunnah",
        "Memasukkan bunyi nun sukun/tanwin ke huruf berikutnya disertai dengung 2 harakat.",
        "Terjadi apabila Nun Sukun (نْ) atau Tanwin bertemu salah satu dari 4 huruf: ي، ن، م، و dalam dua kata yang terpisah. Cara bacanya dilebur disertai ghunnah (dengung) selama 2 harakat.",
        "IDGHAM_BIGHUNNAH", "مَن يَعْمَلْ", 2, 5, "QS. An-Nisa': 123",
        "Nun sukun bertemu huruf Ya (ي) sehingga dilebur dengan dengung.", 1,
    ),
    (
        2, "Hukum Nun Sukun & Tanwin", "Idgham Bilaghunnah",
        "Memasukkan bunyi nun sukun/tanwin ke huruf Lam atau Ra tanpa dengung.",
        "Terjadi apabila Nun Sukun (نْ) atau Tanwin bertemu huruf Lam (ل) atau Ra (ر). Bunyi nun melebur sempurna ke huruf setelahnya tanpa dengung.",
        "IDGHAM_BILAGHUNNAH", "مِن رَّبِّهِمْ", 2, 6, "QS. Al-Baqarah: 5",
        "Nun sukun dilebur langsung ke huruf Ra bertasydid tanpa dengung.", 2,
    ),
    (
        3, "Hukum Nun Sukun & Tanwin", "Iqlab",
        "Mengubah bunyi nun sukun/tanwin menjadi Mim yang disamarkan dengan dengung.",
        "Terjadi apabila Nun Sukun (نْ) atau Tanwin bertemu huruf Ba (ب). Di dalam mushaf Uthmani biasanya ditandai dengan huruf Mim kecil (ۢ) di atas Nun.",
        "IQLAB", "مِنۢ بَعْدِ", 2, 6, "QS. Al-Baqarah: 27",
        "Nun sukun berubah menjadi suara Mim samar sebelum Ba disertai dengung.", 3,
    ),
    (
        4, "Hukum Nun Sukun & Tanwin", "Ikhfa Haqiqi",
        "Menyamarkan bunyi nun sukun/tanwin antara Izhar dan Idgham disertai dengung.",
        "Terjadi apabila Nun Sukun (نْ) atau Tanwin bertemu salah satu dari 15 huruf Ikhfa (ت ث ج د ذ ز س ش ص ض ط ظ ف ق ك). Posisi lidah bersiap menuju makhraj huruf berikutnya dengan dengung 2 harakat.",
        "IKHFA_HAQIQI", "مِن قَبْلِكَ", 2, 5, "QS. Al-Baqarah: 4",
        "Nun sukun disamarkan menuju makhraj Qaf dengan dengung tebal.", 4,
    ),
    (
        5, "Hukum Mim Sukun", "Idgham Syafawi (Mimi)",
        "Meleburkan Mim sukun ke Mim berikutnya disertai dengung 2 harakat.",
        "Terjadi apabila Mim Sukun (مْ) bertemu huruf Mim berharakat (م). Dibaca dengan merapatkan kedua bibir disertai ghunnah 2 harakat.",
        "IDGHAM_SYAFAWI", "لَهُم مَّغْفِرَةٌ", 4, 8, "QS. Al-Mulk: 12",
        "Mim sukun bertemu Mim berharakat dilebur dengan dengung.", 5,
    ),
    (
        6, "Hukum Mim Sukun", "Ikhfa Syafawi",
        "Menyamarkan Mim sukun ketika bertemu huruf Ba disertai dengung.",
        "Terjadi apabila Mim Sukun (مْ) bertemu huruf Ba (ب). Dibaca dengan merapatkan bibir secara ringan disertai dengung 2 harakat.",
        "IKHFA_SYAFAWI", "تَرْمِيهِم بِحِجَارَةٍ", 7, 11, "QS. Al-Fil: 4",
        "Mim sukun disamarkan saat bertemu Ba.", 6,
    ),
    (
        7, "Ghunnah & Qalqalah", "Ghunnah Musyaddadah",
        "Dengung jelas 2 harakat pada huruf Nun dan Mim bertasydid.",
        "Setiap huruf Nun bertasydid (نّ) atau Mim bertasydid (مّ) wajib dibaca dengan dengung yang sempurna dari rongga hidung (khaisyum) selama 2 harakat.",
        "GHUNNAH", "إِنَّ ٱللَّهَ", 2, 5, "QS. Al-Baqarah: 20",
        "Nun bertasydid ditahan dengan dengung 2 harakat.", 7,
    ),
    (
        8, "Ghunnah & Qalqalah", "Qalqalah",
        "Pantulan suara pada huruf ق ط ب ج د ketika bersukun.",
        "Huruf Qalqalah (ق، ط، ب، ج، د) yang berharakat sukun asli (Qalqalah Sughra) atau sukun karena waqaf (Qalqalah Kubra) dibaca memantul dengan jelas.",
        "QALQALAH", "لَمْ يَلِدْ", 6, 8, "QS. Al-Ikhlas: 3",
        "Huruf Dal sukun di akhir ayat dibaca memantul kuat (Kubra).", 8,
    ),
    (
        9, "Hukum Mad", "Mad Wajib Muttashil",
        "Pemanjangan 4–5 harakat saat Mad bertemu Hamzah dalam satu kata.",
        "Terjadi apabila Mad Thabi'i bertemu huruf Hamzah (ء) dalam satu kata yang sama. Panjang bacaannya 4 hingga 5 harakat.",
        "MAD_WAJIB_MUTTASHIL", "جَآءَ نَصْرُ ٱللَّهِ", 1, 4, "QS. An-Nasr: 1",
        "Alif mad bertemu Hamzah dalam satu kata.", 9,
    ),
    (
        10, "Hukum Mad", "Mad Jaiz Munfashil",
        "Pemanjangan 4–5 harakat saat Mad bertemu Hamzah di kata berikutnya.",
        "Terjadi apabila huruf Mad di akhir suatu kata bertemu Hamzah di awal kata berikutnya. Panjang bacaan 4–5 harakat (atau 2 harakat menurut riwayat Qashr).",
        "MAD_JAIZ_MUNFASHIL", "يَـٰٓأَيُّهَا ٱلنَّاسُ", 2, 5, "QS. Al-Baqarah: 21",
        "Mad di akhir partikel 'Ya' bertemu Hamzah pada 'Ayyuha'.", 10,
    ),
    (
        11, "Hukum Mad", "Mad Lazim",
        "Pemanjangan 6 harakat saat huruf Mad bertemu sukun/tasydid.",
        "Terjadi apabila huruf Mad bertemu huruf bersukun asli atau bertasydid dalam satu kata. Wajib dipanjangkan tepat 6 harakat.",
        "MAD_LAZIM", "وَلَا ٱلضَّآلِّينَ", 7, 11, "QS. Al-Fatihah: 7",
        "Alif mad bertemu Lam bertasydid dibaca panjang 6 harakat.", 11,
    ),
    (
        12, "Lafzul Jalalah", "Tafkhim & Tarqiq",
        "Lafadz Allah dibaca tebal setelah fathah/dhammah, tipis setelah kasrah.",
        "Lam pada lafadz Allah (ٱللَّه) dibaca tebal (Tafkhim) apabila didahului huruf berharakat Fathah atau Dhammah, dan dibaca tipis (Tarqiq) apabila didahului Kasrah.",
        "LAFZUL_JALALAH_TAFKHIM", "قُلْ هُوَ ٱللَّهُ", 9, 15, "QS. Al-Ikhlas: 1",
        "Didahului Fathah pada huruf Wawu sehingga dibaca tebal.", 12,
    ),
]


DDL_STATEMENTS = [
    """
    CREATE TABLE surahs (
        id INTEGER PRIMARY KEY NOT NULL,
        name_arabic TEXT NOT NULL,
        name_latin TEXT NOT NULL,
        name_indonesian TEXT NOT NULL,
        revelation_type TEXT NOT NULL,
        ayah_count INTEGER NOT NULL,
        juz_start INTEGER NOT NULL,
        page_start INTEGER NOT NULL
    )
    """,
    "CREATE INDEX index_surahs_name_latin ON surahs (name_latin)",
    "CREATE INDEX index_surahs_juz_start ON surahs (juz_start)",
    """
    CREATE TABLE ayahs (
        id INTEGER PRIMARY KEY NOT NULL,
        surah_id INTEGER NOT NULL,
        ayah_number INTEGER NOT NULL,
        text_arabic TEXT NOT NULL,
        text_indonesian TEXT NOT NULL,
        juz INTEGER NOT NULL,
        hizb_quarter INTEGER NOT NULL,
        page INTEGER NOT NULL,
        word_count INTEGER NOT NULL,
        word_ranges TEXT NOT NULL,
        FOREIGN KEY (surah_id) REFERENCES surahs (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE UNIQUE INDEX index_ayahs_surah_id_ayah_number ON ayahs (surah_id, ayah_number)",
    "CREATE INDEX index_ayahs_juz ON ayahs (juz)",
    "CREATE INDEX index_ayahs_page ON ayahs (page)",
    """
    CREATE TABLE tajwid_spans (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        ayah_id INTEGER NOT NULL,
        start_index INTEGER NOT NULL,
        end_index INTEGER NOT NULL,
        rule_type TEXT NOT NULL,
        FOREIGN KEY (ayah_id) REFERENCES ayahs (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE INDEX index_tajwid_spans_ayah_id_start_index ON tajwid_spans (ayah_id, start_index)",
    """
    CREATE TABLE tajwid_materials (
        id INTEGER PRIMARY KEY NOT NULL,
        category TEXT NOT NULL,
        title TEXT NOT NULL,
        summary TEXT NOT NULL,
        explanation TEXT NOT NULL,
        rule_type TEXT,
        example_arabic TEXT NOT NULL,
        example_highlight_start INTEGER NOT NULL,
        example_highlight_end INTEGER NOT NULL,
        example_reference TEXT NOT NULL,
        example_note TEXT NOT NULL,
        sort_order INTEGER NOT NULL
    )
    """,
    "CREATE INDEX index_tajwid_materials_category_sort_order ON tajwid_materials (category, sort_order)",
    """
    CREATE TABLE ayah_audio_downloads (
        ayah_id INTEGER PRIMARY KEY NOT NULL,
        surah_id INTEGER NOT NULL,
        ayah_number INTEGER NOT NULL,
        relative_path TEXT NOT NULL,
        file_size_bytes INTEGER NOT NULL,
        status TEXT NOT NULL,
        downloaded_at INTEGER,
        FOREIGN KEY (ayah_id) REFERENCES ayahs (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE INDEX index_ayah_audio_downloads_surah_id_ayah_number ON ayah_audio_downloads (surah_id, ayah_number)",
    "CREATE INDEX index_ayah_audio_downloads_status ON ayah_audio_downloads (status)",
    """
    CREATE TABLE profiles (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        name TEXT NOT NULL,
        avatar_color_hex TEXT NOT NULL,
        is_active INTEGER NOT NULL,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL
    )
    """,
    """
    CREATE TABLE profile_preferences (
        profile_id INTEGER PRIMARY KEY NOT NULL,
        is_dark_mode INTEGER NOT NULL,
        show_translation INTEGER NOT NULL,
        arabic_font_size_sp REAL NOT NULL,
        translation_font_size_sp REAL NOT NULL,
        last_mushaf_mode TEXT NOT NULL,
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    """
    CREATE TABLE last_reads (
        profile_id INTEGER PRIMARY KEY NOT NULL,
        surah_id INTEGER NOT NULL,
        ayah_id INTEGER NOT NULL,
        ayah_number INTEGER NOT NULL,
        updated_at INTEGER NOT NULL,
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (surah_id) REFERENCES surahs (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (ayah_id) REFERENCES ayahs (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE INDEX index_last_reads_surah_id ON last_reads (surah_id)",
    "CREATE INDEX index_last_reads_ayah_id ON last_reads (ayah_id)",
    """
    CREATE TABLE bookmarks (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        profile_id INTEGER NOT NULL,
        surah_id INTEGER NOT NULL,
        ayah_id INTEGER NOT NULL,
        ayah_number INTEGER NOT NULL,
        created_at INTEGER NOT NULL,
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (surah_id) REFERENCES surahs (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (ayah_id) REFERENCES ayahs (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE UNIQUE INDEX index_bookmarks_profile_id_ayah_id ON bookmarks (profile_id, ayah_id)",
    "CREATE INDEX index_bookmarks_surah_id ON bookmarks (surah_id)",
    "CREATE INDEX index_bookmarks_ayah_id ON bookmarks (ayah_id)",
    """
    CREATE TABLE hafalan_targets (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        profile_id INTEGER NOT NULL,
        surah_id INTEGER NOT NULL,
        start_ayah INTEGER NOT NULL,
        end_ayah INTEGER NOT NULL,
        duration_days INTEGER NOT NULL,
        start_epoch_day INTEGER NOT NULL,
        target_end_epoch_day INTEGER NOT NULL,
        status TEXT NOT NULL,
        last_score INTEGER,
        reminder_enabled INTEGER NOT NULL,
        reminder_hour INTEGER NOT NULL,
        reminder_minute INTEGER NOT NULL,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL,
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (surah_id) REFERENCES surahs (id) ON UPDATE NO ACTION ON DELETE RESTRICT
    )
    """,
    "CREATE INDEX index_hafalan_targets_profile_id_status ON hafalan_targets (profile_id, status)",
    "CREATE INDEX index_hafalan_targets_surah_id ON hafalan_targets (surah_id)",
    """
    CREATE TABLE hafalan_submissions (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        target_id INTEGER NOT NULL,
        profile_id INTEGER NOT NULL,
        audio_relative_path TEXT,
        audio_duration_ms INTEGER NOT NULL,
        fluency_score INTEGER NOT NULL,
        accuracy_score INTEGER NOT NULL,
        madd_score INTEGER NOT NULL,
        tajwid_score INTEGER NOT NULL,
        total_score INTEGER NOT NULL,
        result_status TEXT NOT NULL,
        notes TEXT NOT NULL,
        submitted_at INTEGER NOT NULL,
        FOREIGN KEY (target_id) REFERENCES hafalan_targets (id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
    """,
    "CREATE INDEX index_hafalan_submissions_target_id_submitted_at ON hafalan_submissions (target_id, submitted_at)",
    "CREATE INDEX index_hafalan_submissions_profile_id ON hafalan_submissions (profile_id)",
]


def build_database(
    quran_path: Path,
    translation_path: Path,
    metadata_path: Optional[Path],
    tajwid_json_path: Optional[Path],
    output_path: Path,
) -> None:
    surah_arabic_from_quran, arabic_ayahs = parse_tanzil_file(quran_path)
    _, indonesian_ayahs = parse_tanzil_file(translation_path)
    surah_arabic_from_meta, page_bounds, hizb_bounds = parse_quran_metadata(metadata_path)
    tajwid_overrides = load_external_tajwid_overrides(tajwid_json_path)

    if len(arabic_ayahs) != 6236:
        raise ValueError(f"Jumlah ayat Arab harus 6236, ditemukan {len(arabic_ayahs)}")
    if len(indonesian_ayahs) != 6236:
        raise ValueError(f"Jumlah terjemah Indonesia harus 6236, ditemukan {len(indonesian_ayahs)}")

    output_path.parent.mkdir(parents=True, exist_ok=True)
    if output_path.exists():
        output_path.unlink()

    conn = sqlite3.connect(str(output_path))
    try:
        cur = conn.cursor()
        cur.execute("PRAGMA foreign_keys = ON;")
        for stmt in DDL_STATEMENTS:
            cur.execute(stmt)

        # 1. Insert 114 Surah
        surah_rows = []
        for s_id, name_latin, name_id, rev_type, ayah_count in SURAH_META:
            name_ar = surah_arabic_from_quran.get(s_id) or surah_arabic_from_meta.get(s_id) or name_latin
            juz_start = resolve_boundary_index(s_id, 1, JUZ_BOUNDARIES, 1)
            page_start = resolve_boundary_index(s_id, 1, page_bounds, 1)
            surah_rows.append((s_id, name_ar, name_latin, name_id, rev_type, ayah_count, juz_start, page_start))

        cur.executemany(
            """
            INSERT INTO surahs (
                id, name_arabic, name_latin, name_indonesian,
                revelation_type, ayah_count, juz_start, page_start
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            surah_rows,
        )

        # 2. Insert 6236 Ayahs + Tajwid Spans + Audio Download index
        ayah_rows = []
        span_rows = []
        audio_rows = []
        global_ayah_id = 0

        for s_id, _, _, _, ayah_count in SURAH_META:
            for a_num in range(1, ayah_count + 1):
                global_ayah_id += 1
                text_ar = arabic_ayahs[(s_id, a_num)]
                text_id = indonesian_ayahs[(s_id, a_num)]
                juz = resolve_boundary_index(s_id, a_num, JUZ_BOUNDARIES, 1)
                hizb_q = resolve_boundary_index(s_id, a_num, hizb_bounds, 1)
                page = resolve_boundary_index(s_id, a_num, page_bounds, 1)
                word_count, word_ranges = compute_word_boundaries(text_ar)

                ayah_rows.append(
                    (
                        global_ayah_id,
                        s_id,
                        a_num,
                        text_ar,
                        text_id,
                        juz,
                        hizb_q,
                        page,
                        word_count,
                        word_ranges,
                    )
                )

                spans = tajwid_overrides.get((s_id, a_num)) or detect_tajwid_spans(text_ar)
                for st, en, rule in spans:
                    span_rows.append((global_ayah_id, st, en, rule))

                audio_rows.append(
                    (
                        global_ayah_id,
                        s_id,
                        a_num,
                        f"audio/{s_id}/{a_num}.mp3",
                        0,
                        "NOT_DOWNLOADED",
                        None,
                    )
                )

        cur.executemany(
            """
            INSERT INTO ayahs (
                id, surah_id, ayah_number, text_arabic, text_indonesian,
                juz, hizb_quarter, page, word_count, word_ranges
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            ayah_rows,
        )

        cur.executemany(
            """
            INSERT INTO tajwid_spans (ayah_id, start_index, end_index, rule_type)
            VALUES (?, ?, ?, ?)
            """,
            span_rows,
        )

        cur.executemany(
            """
            INSERT INTO ayah_audio_downloads (
                ayah_id, surah_id, ayah_number, relative_path,
                file_size_bytes, status, downloaded_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            audio_rows,
        )

        # 3. Insert Materi Tajwid Offline
        cur.executemany(
            """
            INSERT INTO tajwid_materials (
                id, category, title, summary, explanation, rule_type,
                example_arabic, example_highlight_start, example_highlight_end,
                example_reference, example_note, sort_order
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            TAJWID_MATERIALS_SEED,
        )

        # Wajib: samakan user_version dengan @Database(version = 1) di Room
        cur.execute("PRAGMA user_version = 1;")
        conn.commit()
        cur.execute("VACUUM;")
        conn.commit()

        print(f"Berhasil membuat {output_path}")
        print(f"Total Surah: {len(surah_rows)}, Ayat: {len(ayah_rows)}, Tajwid Span: {len(span_rows)}")
    finally:
        conn.close()


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Build Hifzhuna pre-packaged SQLite database")
    parser.add_argument("--quran", required=True, type=Path, help="Path quran-uthmani.xml atau .txt dari Tanzil")
    parser.add_argument("--translation", required=True, type=Path, help="Path id.indonesian.xml atau .txt dari Tanzil")
    parser.add_argument("--metadata", required=False, type=Path, default=None, help="Opsional path quran-data.xml Tanzil")
    parser.add_argument("--tajwid-json", required=False, type=Path, default=None, help="Opsional JSON span tajwid terkurasi")
    parser.add_argument("--output", required=True, type=Path, help="Output path hifzhuna.db")

    args = parser.parse_args()
    build_database(args.quran, args.translation, args.metadata, args.tajwid_json, args.output)