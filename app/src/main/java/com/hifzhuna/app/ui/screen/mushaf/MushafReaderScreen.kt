package com.hifzhuna.app.ui.screen.mushaf

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.core.designsystem.QuranFontLoader
import com.hifzhuna.app.core.designsystem.TajwidColorPalette
import com.hifzhuna.app.core.designsystem.rememberQuranFontPack
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.model.RevelationType
import com.hifzhuna.app.domain.model.TajwidRuleType
import com.hifzhuna.app.domain.usecase.AyahRenderInput
import com.hifzhuna.app.domain.usecase.BuildAyahAnnotatedStringUseCase
import com.hifzhuna.app.domain.usecase.MushafMaskColors
import com.hifzhuna.app.domain.usecase.TajwidColorRange
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged

private sealed interface MushafListRow {
    val key: String
    val surahId: Int

    data class SurahHeaderRow(
        val sectionIndex: Int,
        val surah: MushafSurahHeader,
        val showBasmalah: Boolean,
        val basmalahText: String
    ) : MushafListRow {
        override val key: String = "surah_header_${surah.id}"
        override val surahId: Int = surah.id
    }

    data class InlineChunkRow(
        override val surahId: Int,
        val ayahs: List<MushafAyahItem>
    ) : MushafListRow {
        override val key: String = "chunk_${surahId}_${ayahs.first().ayahId}_${ayahs.last().ayahId}"
    }

    data class TranslationAyahRow(
        val ayah: MushafAyahItem
    ) : MushafListRow {
        override val key: String = "ayah_block_${ayah.ayahId}"
        override val surahId: Int = ayah.surahId
    }
}

private val TAHFIDZ_SWIPE_MODES = listOf(
    MushafMode.TAHFIDZ_1,
    MushafMode.TAHFIDZ_2,
    MushafMode.MUROJAAH
)

@Composable
fun MushafReaderScreen(
    uiStateFlow: StateFlow<MushafReaderUiState>,
    onBackClick: () -> Unit,
    onSelectMode: (MushafMode) -> Unit,
    onLoadNextSurah: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onResetPeekWords: () -> Unit,
    onOpenAyahMenu: (MushafAyahItem) -> Unit,
    onDismissAyahMenu: () -> Unit,
    onMarkLastRead: (MushafAyahItem) -> Unit,
    onToggleBookmark: (MushafAyahItem) -> Unit,
    onPlayOrOfferAudio: (MushafAyahItem) -> Unit,
    onStopAudio: () -> Unit,
    onConfirmDownloadAyahAudio: (AudioDownloadOffer) -> Unit,
    onDismissDownloadOffer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    MushafReaderScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSelectMode = onSelectMode,
        onLoadNextSurah = onLoadNextSurah,
        onTogglePeekWord = onTogglePeekWord,
        onResetPeekWords = onResetPeekWords,
        onOpenAyahMenu = onOpenAyahMenu,
        onDismissAyahMenu = onDismissAyahMenu,
        onMarkLastRead = onMarkLastRead,
        onToggleBookmark = onToggleBookmark,
        onPlayOrOfferAudio = onPlayOrOfferAudio,
        onStopAudio = onStopAudio,
        onConfirmDownloadAyahAudio = onConfirmDownloadAyahAudio,
        onDismissDownloadOffer = onDismissDownloadOffer,
        modifier = modifier
    )
}

@Composable
fun MushafReaderScreenContent(
    uiState: MushafReaderUiState,
    onBackClick: () -> Unit,
    onSelectMode: (MushafMode) -> Unit,
    onLoadNextSurah: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onResetPeekWords: () -> Unit,
    onOpenAyahMenu: (MushafAyahItem) -> Unit,
    onDismissAyahMenu: () -> Unit,
    onMarkLastRead: (MushafAyahItem) -> Unit,
    onToggleBookmark: (MushafAyahItem) -> Unit,
    onPlayOrOfferAudio: (MushafAyahItem) -> Unit,
    onStopAudio: () -> Unit,
    onConfirmDownloadAyahAudio: (AudioDownloadOffer) -> Unit,
    onDismissDownloadOffer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontPack = rememberQuranFontPack()
    val textBuilder = remember { BuildAyahAnnotatedStringUseCase() }
    val tajwidColors = HifzhunaTheme.tajwidColors
    val extendedColors = HifzhunaTheme.colors
    val primaryColor = MaterialTheme.colorScheme.primary

    val maskColors = remember(extendedColors, primaryColor) {
        MushafMaskColors(
            normalTextColor = extendedColors.textPrimary,
            hiddenWordBackground = extendedColors.hiddenWordBackground,
            peekedWordTextColor = primaryColor,
            peekedWordBackground = extendedColors.highlightSurface,
            ayahMarkerColor = primaryColor,
            activeAyahMarkerColor = extendedColors.statusMurojaah,
            activeAyahBackground = extendedColors.highlightSurface
        )
    }

    val isTranslationBlockLayout =
        uiState.selectedMode == MushafMode.TERJEMAH || uiState.showTranslationSetting

    val rows = remember(uiState.sections, uiState.basmalahText, isTranslationBlockLayout) {
        buildMushafRows(
            sections = uiState.sections,
            basmalahText = uiState.basmalahText,
            isTranslationLayout = isTranslationBlockLayout
        )
    }

    var isHeaderVisible by rememberSaveable { mutableStateOf(true) }
    var activeViewportSurahId by remember(uiState.initialSurahId) {
        mutableIntStateOf(uiState.initialSurahId)
    }
    var sharedScrollAnchor by remember(uiState.initialSurahId, uiState.initialScrollAyahNumber) {
        mutableStateOf(0 to 0)
    }
    var hasPerformedInitialScroll by remember(uiState.initialSurahId, uiState.initialScrollAyahNumber) {
        mutableStateOf(false)
    }

    val currentSurahHeader = remember(uiState.sections, activeViewportSurahId) {
        uiState.sections.firstOrNull { it.surah.id == activeViewportSurahId }?.surah
            ?: uiState.sections.firstOrNull()?.surah
    }

    val isTahfidzMode = uiState.selectedMode in TAHFIDZ_SWIPE_MODES

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { isHeaderVisible = !isHeaderVisible })
            }
    ) {
        if (isTahfidzMode) {
            val initialPage = TAHFIDZ_SWIPE_MODES.indexOf(uiState.selectedMode).coerceAtLeast(0)
            val pagerState = rememberPagerState(initialPage = initialPage) {
                TAHFIDZ_SWIPE_MODES.size
            }

            // Sinkronkan klik icon header -> halaman pager
            LaunchedEffect(uiState.selectedMode) {
                val targetPage = TAHFIDZ_SWIPE_MODES.indexOf(uiState.selectedMode)
                if (targetPage >= 0 && pagerState.currentPage != targetPage) {
                    pagerState.animateScrollToPage(targetPage)
                }
            }

            // Sinkronkan swipe horizontal -> mode Tahfidz 1 / Tahfidz 2 / Muroja'ah
            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { settled ->
                        val swipedMode = TAHFIDZ_SWIPE_MODES.getOrNull(settled) ?: return@collect
                        if (swipedMode != uiState.selectedMode) {
                            onSelectMode(swipedMode)
                        }
                    }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val pageMode = TAHFIDZ_SWIPE_MODES[pageIndex]
                val listState = rememberLazyListState()
                val isCurrentPage = pagerState.currentPage == pageIndex

                MushafFeedPage(
                    rows = rows,
                    mode = pageMode,
                    listState = listState,
                    isActivePage = isCurrentPage,
                    sharedScrollAnchor = sharedScrollAnchor,
                    hasPerformedInitialScroll = hasPerformedInitialScroll,
                    initialSurahId = uiState.initialSurahId,
                    initialScrollAyahNumber = uiState.initialScrollAyahNumber,
                    hasMoreNextSurahs = uiState.hasMoreNextSurahs,
                    arabicFontSizeSp = uiState.arabicFontSizeSp,
                    translationFontSizeSp = uiState.translationFontSizeSp,
                    naskhiFontFamily = fontPack.mushafFontFamily,
                    surahNameFontFamily = fontPack.surahNameFontFamily,
                    hasSurahNameV4Font = fontPack.hasSurahNameV4Font,
                    activePlayingAyahId = uiState.activePlayingAyahId,
                    peekedWords = uiState.peekedWords,
                    textBuilder = textBuilder,
                    tajwidColors = tajwidColors,
                    maskColors = maskColors,
                    onInitialScrollCompleted = { hasPerformedInitialScroll = true },
                    onUpdateScrollAnchor = { idx, offset -> sharedScrollAnchor = idx to offset },
                    onScrollDownHideHeader = { isHeaderVisible = false },
                    onVisibleSurahChanged = { sId -> activeViewportSurahId = sId },
                    onLoadNextSurah = onLoadNextSurah,
                    onScreenTap = { isHeaderVisible = !isHeaderVisible },
                    onTogglePeekWord = onTogglePeekWord,
                    onOpenAyahMenu = { ayahId ->
                        findAyahById(uiState.sections, ayahId)?.let(onOpenAyahMenu)
                    }
                )
            }

            // Indikator sub-mode Tahfidz yang halus saat berada di mode Tahfidz
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "${mushafModeLabel(uiState.selectedMode)} • Geser kiri/kanan",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        } else {
            val listState = rememberLazyListState()

            MushafFeedPage(
                rows = rows,
                mode = uiState.selectedMode,
                listState = listState,
                isActivePage = true,
                sharedScrollAnchor = sharedScrollAnchor,
                hasPerformedInitialScroll = hasPerformedInitialScroll,
                initialSurahId = uiState.initialSurahId,
                initialScrollAyahNumber = uiState.initialScrollAyahNumber,
                hasMoreNextSurahs = uiState.hasMoreNextSurahs,
                arabicFontSizeSp = uiState.arabicFontSizeSp,
                translationFontSizeSp = uiState.translationFontSizeSp,
                naskhiFontFamily = fontPack.mushafFontFamily,
                surahNameFontFamily = fontPack.surahNameFontFamily,
                hasSurahNameV4Font = fontPack.hasSurahNameV4Font,
                activePlayingAyahId = uiState.activePlayingAyahId,
                peekedWords = uiState.peekedWords,
                textBuilder = textBuilder,
                tajwidColors = tajwidColors,
                maskColors = maskColors,
                onInitialScrollCompleted = { hasPerformedInitialScroll = true },
                onUpdateScrollAnchor = { idx, offset -> sharedScrollAnchor = idx to offset },
                onScrollDownHideHeader = { isHeaderVisible = false },
                onVisibleSurahChanged = { sId -> activeViewportSurahId = sId },
                onLoadNextSurah = onLoadNextSurah,
                onScreenTap = { isHeaderVisible = !isHeaderVisible },
                onTogglePeekWord = onTogglePeekWord,
                onOpenAyahMenu = { ayahId ->
                    findAyahById(uiState.sections, ayahId)?.let(onOpenAyahMenu)
                }
            )
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Header 1 Baris Auto-Hide (muncul saat layar diketuk, otomatis sembunyi saat scroll ke bawah)
        AnimatedVisibility(
            visible = isHeaderVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            MushafSingleRowHeader(
                surahTitle = currentSurahHeader?.nameLatin ?: "Mushaf",
                selectedMode = uiState.selectedMode,
                lastTahfidzMode = uiState.lastTahfidzMode,
                isAudioPlaying = uiState.activePlayingAyahId != null,
                hasPeekedWords = uiState.peekedWords.isNotEmpty(),
                onBackClick = onBackClick,
                onSelectNormal = { onSelectMode(MushafMode.NORMAL) },
                onSelectOrCycleTahfidz = {
                    val nextMode = if (uiState.selectedMode in TAHFIDZ_SWIPE_MODES) {
                        val idx = TAHFIDZ_SWIPE_MODES.indexOf(uiState.selectedMode)
                        TAHFIDZ_SWIPE_MODES[(idx + 1) % TAHFIDZ_SWIPE_MODES.size]
                    } else {
                        uiState.lastTahfidzMode
                    }
                    onSelectMode(nextMode)
                },
                onSelectTerjemah = { onSelectMode(MushafMode.TERJEMAH) },
                onStopAudio = onStopAudio,
                onResetPeekWords = onResetPeekWords
            )
        }
    }

    uiState.selectedAyahForMenu?.let { selectedAyah ->
        val surahName = uiState.sections
            .firstOrNull { it.surah.id == selectedAyah.surahId }
            ?.surah?.nameLatin
            .orEmpty()

        AyahLongPressActionSheet(
            ayah = selectedAyah,
            surahName = surahName,
            onDismiss = onDismissAyahMenu,
            onMarkLastRead = {
                onMarkLastRead(selectedAyah)
                onDismissAyahMenu()
            },
            onToggleBookmark = {
                onToggleBookmark(selectedAyah)
                onDismissAyahMenu()
            },
            onPlayAudio = {
                onPlayOrOfferAudio(selectedAyah)
                onDismissAyahMenu()
            }
        )
    }

    uiState.audioDownloadOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = onDismissDownloadOffer,
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Audio Ayat Belum Tersedia",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Audio untuk ${offer.surahNameLatin} Ayat ke-${offer.ayahNumber} belum diunduh. Unduh audio ayat ini sekarang?",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { onConfirmDownloadAyahAudio(offer) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Unduh Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDownloadOffer) {
                    Text("Nanti")
                }
            }
        )
    }
}

@Composable
private fun MushafSingleRowHeader(
    surahTitle: String,
    selectedMode: MushafMode,
    lastTahfidzMode: MushafMode,
    isAudioPlaying: Boolean,
    hasPeekedWords: Boolean,
    onBackClick: () -> Unit,
    onSelectNormal: () -> Unit,
    onSelectOrCycleTahfidz: () -> Unit,
    onSelectTerjemah: () -> Unit,
    onStopAudio: () -> Unit,
    onResetPeekWords: () -> Unit
) {
    val isNormal = selectedMode == MushafMode.NORMAL
    val isTahfidz = selectedMode in TAHFIDZ_SWIPE_MODES
    val isTerjemah = selectedMode == MushafMode.TERJEMAH
    val tahfidzTag = when (if (isTahfidz) selectedMode else lastTahfidzMode) {
        MushafMode.TAHFIDZ_1 -> "1"
        MushafMode.TAHFIDZ_2 -> "2"
        MushafMode.MUROJAAH -> "M"
        else -> "1"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = HifzhunaTheme.colors.textPrimary
                    )
                }

                Text(
                    text = surahTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HifzhunaTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isAudioPlaying) {
                    IconButton(onClick = onStopAudio) {
                        Icon(
                            imageVector = Icons.Outlined.Stop,
                            contentDescription = "Hentikan Audio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (hasPeekedWords) {
                    IconButton(onClick = onResetPeekWords) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = "Sembunyikan Kata",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Icon Normal
                HeaderModeIconButton(
                    icon = if (isNormal) Icons.Filled.AutoStories else Icons.Outlined.AutoStories,
                    contentDescription = "Mode Normal",
                    isSelected = isNormal,
                    badgeText = null,
                    onClick = onSelectNormal
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Icon Tahfidz (1 / 2 / M)
                HeaderModeIconButton(
                    icon = if (isTahfidz) Icons.Filled.VisibilityOff else Icons.Outlined.VisibilityOff,
                    contentDescription = "Mode Tahfidz",
                    isSelected = isTahfidz,
                    badgeText = if (isTahfidz) tahfidzTag else null,
                    onClick = onSelectOrCycleTahfidz
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Icon Terjemah
                HeaderModeIconButton(
                    icon = if (isTerjemah) Icons.Filled.Translate else Icons.Outlined.Translate,
                    contentDescription = "Mode Terjemah",
                    isSelected = isTerjemah,
                    badgeText = null,
                    onClick = onSelectTerjemah
                )

                Spacer(modifier = Modifier.width(4.dp))
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = HifzhunaTheme.colors.cardBorder
            )
        }
    }
}

@Composable
private fun HeaderModeIconButton(
    icon: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    badgeText: String?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    HifzhunaTheme.colors.textSecondary
                },
                modifier = Modifier.size(20.dp)
            )
            if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MushafFeedPage(
    rows: List<MushafListRow>,
    mode: MushafMode,
    listState: LazyListState,
    isActivePage: Boolean,
    sharedScrollAnchor: Pair<Int, Int>,
    hasPerformedInitialScroll: Boolean,
    initialSurahId: Int,
    initialScrollAyahNumber: Int,
    hasMoreNextSurahs: Boolean,
    arabicFontSizeSp: Float,
    translationFontSizeSp: Float,
    naskhiFontFamily: FontFamily,
    surahNameFontFamily: FontFamily,
    hasSurahNameV4Font: Boolean,
    activePlayingAyahId: Int?,
    peekedWords: Set<Pair<Int, Int>>,
    textBuilder: BuildAyahAnnotatedStringUseCase,
    tajwidColors: TajwidColorPalette,
    maskColors: MushafMaskColors,
    onInitialScrollCompleted: () -> Unit,
    onUpdateScrollAnchor: (Int, Int) -> Unit,
    onScrollDownHideHeader: () -> Unit,
    onVisibleSurahChanged: (Int) -> Unit,
    onLoadNextSurah: () -> Unit,
    onScreenTap: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onOpenAyahMenu: (Int) -> Unit
) {
    // Sinkronkan posisi scroll saat pindah antar halaman Tahfidz 1 / 2 / Muroja'ah
    LaunchedEffect(isActivePage) {
        if (isActivePage && hasPerformedInitialScroll) {
            val (targetIdx, targetOffset) = sharedScrollAnchor
            if (targetIdx in rows.indices &&
                (listState.firstVisibleItemIndex != targetIdx ||
                        kotlin.math.abs(listState.firstVisibleItemScrollOffset - targetOffset) > 40)
            ) {
                listState.scrollToItem(targetIdx, targetOffset)
            }
        }
    }

    // Lompat ke ayat tujuan awal (dari Bookmark / LastRead / Detail Hafalan / Juz)
    LaunchedEffect(hasPerformedInitialScroll, rows.size, initialSurahId, initialScrollAyahNumber) {
        if (!hasPerformedInitialScroll && rows.isNotEmpty()) {
            if (initialScrollAyahNumber > 1) {
                val targetIndex = rows.indexOfFirst { row ->
                    when (row) {
                        is MushafListRow.SurahHeaderRow -> false
                        is MushafListRow.InlineChunkRow ->
                            row.surahId == initialSurahId && row.ayahs.any { it.ayahNumber >= initialScrollAyahNumber }
                        is MushafListRow.TranslationAyahRow ->
                            row.surahId == initialSurahId && row.ayah.ayahNumber >= initialScrollAyahNumber
                    }
                }
                if (targetIndex > 0) {
                    listState.scrollToItem(targetIndex)
                    onUpdateScrollAnchor(targetIndex, 0)
                }
            }
            onInitialScrollCompleted()
        }
    }

    // Pantau arah scroll (auto-hide header), surah aktif di viewport, dan auto-load surah berikutnya
    LaunchedEffect(listState, rows, isActivePage, hasMoreNextSurahs) {
        if (!isActivePage) return@LaunchedEffect
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset

        snapshotFlow {
            val firstIdx = listState.firstVisibleItemIndex
            val firstOff = listState.firstVisibleItemScrollOffset
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            Triple(firstIdx, firstOff, lastVisible)
        }.collect { (firstIdx, firstOff, lastVisible) ->
            onUpdateScrollAnchor(firstIdx, firstOff)

            val isScrollingDown =
                firstIdx > prevIndex || (firstIdx == prevIndex && firstOff - prevOffset > 16)
            if (isScrollingDown) {
                onScrollDownHideHeader()
            }
            prevIndex = firstIdx
            prevOffset = firstOff

            rows.getOrNull(firstIdx)?.surahId?.let(onVisibleSurahChanged)

            if (hasMoreNextSurahs && rows.isNotEmpty() && lastVisible >= rows.lastIndex - 2) {
                onLoadNextSurah()
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 64.dp, bottom = 56.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(
            items = rows,
            key = { it.key }
        ) { row ->
            when (row) {
                is MushafListRow.SurahHeaderRow -> {
                    SurahCalligraphyHeader(
                        surah = row.surah,
                        showTopSeparator = row.sectionIndex > 0,
                        showBasmalah = row.showBasmalah,
                        basmalahText = row.basmalahText,
                        naskhiFontFamily = naskhiFontFamily,
                        surahNameFontFamily = surahNameFontFamily,
                        hasSurahNameV4Font = hasSurahNameV4Font,
                        arabicFontSizeSp = arabicFontSizeSp
                    )
                }

                is MushafListRow.InlineChunkRow -> {
                    InlineMushafChunkText(
                        ayahs = row.ayahs,
                        mode = mode,
                        activePlayingAyahId = activePlayingAyahId,
                        peekedWords = peekedWords,
                        arabicFontSizeSp = arabicFontSizeSp,
                        naskhiFontFamily = naskhiFontFamily,
                        textBuilder = textBuilder,
                        tajwidColors = tajwidColors,
                        maskColors = maskColors,
                        onScreenTap = onScreenTap,
                        onTogglePeekWord = onTogglePeekWord,
                        onLongPressAyahId = onOpenAyahMenu
                    )
                }

                is MushafListRow.TranslationAyahRow -> {
                    AyahTranslationBlock(
                        ayah = row.ayah,
                        mode = mode,
                        isPlaying = activePlayingAyahId == row.ayah.ayahId,
                        peekedWords = peekedWords,
                        arabicFontSizeSp = arabicFontSizeSp,
                        translationFontSizeSp = translationFontSizeSp,
                        naskhiFontFamily = naskhiFontFamily,
                        textBuilder = textBuilder,
                        tajwidColors = tajwidColors,
                        maskColors = maskColors,
                        onScreenTap = onScreenTap,
                        onTogglePeekWord = onTogglePeekWord,
                        onLongPressAyah = { onOpenAyahMenu(row.ayah.ayahId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahCalligraphyHeader(
    surah: MushafSurahHeader,
    showTopSeparator: Boolean,
    showBasmalah: Boolean,
    basmalahText: String,
    naskhiFontFamily: FontFamily,
    surahNameFontFamily: FontFamily,
    hasSurahNameV4Font: Boolean,
    arabicFontSizeSp: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showTopSeparator) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(
                thickness = 1.dp,
                color = HifzhunaTheme.colors.cardBorder
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = surah.ayahCount.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                    Text(
                        text = "Ayat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }

                Column(
                    modifier = Modifier.weight(1.8f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (hasSurahNameV4Font) {
                            QuranFontLoader.surahLigatureCode(surah.id)
                        } else {
                            surah.nameArabic.ifBlank { surah.nameLatin }
                        },
                        fontFamily = surahNameFontFamily,
                        fontSize = if (hasSurahNameV4Font) 36.sp else 28.sp,
                        style = TextStyle(fontFeatureSettings = "liga, rlig, dlig"),
                        color = HifzhunaTheme.colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = surah.nameIndonesian,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HifzhunaTheme.colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = revelationLabel(surah.revelationType),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (showBasmalah) {
            Spacer(modifier = Modifier.height(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = basmalahText,
                    fontFamily = naskhiFontFamily,
                    fontSize = (arabicFontSizeSp * 0.95f).sp,
                    lineHeight = (arabicFontSizeSp * 1.65f).sp,
                    color = HifzhunaTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(
            thickness = 1.dp,
            color = HifzhunaTheme.colors.cardBorder
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun InlineMushafChunkText(
    ayahs: List<MushafAyahItem>,
    mode: MushafMode,
    activePlayingAyahId: Int?,
    peekedWords: Set<Pair<Int, Int>>,
    arabicFontSizeSp: Float,
    naskhiFontFamily: FontFamily,
    textBuilder: BuildAyahAnnotatedStringUseCase,
    tajwidColors: TajwidColorPalette,
    maskColors: MushafMaskColors,
    onScreenTap: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onLongPressAyahId: (Int) -> Unit
) {
    val annotatedText = remember(
        ayahs,
        mode,
        peekedWords,
        activePlayingAyahId,
        tajwidColors,
        maskColors
    ) {
        textBuilder.buildInlineChunk(
            ayahs = ayahs.map { ayah ->
                AyahRenderInput(
                    ayahId = ayah.ayahId,
                    ayahNumber = ayah.ayahNumber,
                    textArabic = ayah.textArabic,
                    tajwidSpans = ayah.tajwidSpans,
                    wordBoundaries = ayah.wordBoundaries,
                    isBookmarked = ayah.isBookmarked,
                    isLastRead = ayah.isLastRead,
                    isPlayingAudio = activePlayingAyahId == ayah.ayahId
                )
            },
            mode = mode,
            peekedWords = peekedWords,
            tajwidColors = tajwidColors,
            maskColors = maskColors
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        InteractiveArabicText(
            annotatedText = annotatedText,
            arabicFontSizeSp = arabicFontSizeSp,
            naskhiFontFamily = naskhiFontFamily,
            onScreenTap = onScreenTap,
            onTogglePeekWord = onTogglePeekWord,
            onLongPressAyahId = onLongPressAyahId
        )
    }
}

@Composable
private fun AyahTranslationBlock(
    ayah: MushafAyahItem,
    mode: MushafMode,
    isPlaying: Boolean,
    peekedWords: Set<Pair<Int, Int>>,
    arabicFontSizeSp: Float,
    translationFontSizeSp: Float,
    naskhiFontFamily: FontFamily,
    textBuilder: BuildAyahAnnotatedStringUseCase,
    tajwidColors: TajwidColorPalette,
    maskColors: MushafMaskColors,
    onScreenTap: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onLongPressAyah: () -> Unit
) {
    val annotatedText = remember(
        ayah,
        mode,
        peekedWords,
        isPlaying,
        tajwidColors,
        maskColors
    ) {
        textBuilder.buildSingleAyah(
            ayah = AyahRenderInput(
                ayahId = ayah.ayahId,
                ayahNumber = ayah.ayahNumber,
                textArabic = ayah.textArabic,
                tajwidSpans = ayah.tajwidSpans,
                wordBoundaries = ayah.wordBoundaries,
                isBookmarked = ayah.isBookmarked,
                isLastRead = ayah.isLastRead,
                isPlayingAudio = isPlaying
            ),
            mode = mode,
            peekedWords = peekedWords,
            tajwidColors = tajwidColors,
            maskColors = maskColors
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isPlaying) HifzhunaTheme.colors.highlightSurface
                else MaterialTheme.colorScheme.surface
            )
            .pointerInput(ayah.ayahId) {
                detectTapGestures(
                    onTap = { onScreenTap() },
                    onLongPress = { onLongPressAyah() }
                )
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ayat ${ayah.ayahNumber}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ayah.isLastRead) {
                    StatusTag(label = "Terakhir Dibaca")
                }
                if (ayah.isBookmarked) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "Ditandai",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        InteractiveArabicText(
            annotatedText = annotatedText,
            arabicFontSizeSp = arabicFontSizeSp,
            naskhiFontFamily = naskhiFontFamily,
            onScreenTap = onScreenTap,
            onTogglePeekWord = onTogglePeekWord,
            onLongPressAyahId = { onLongPressAyah() }
        )

        Text(
            text = ayah.textIndonesian,
            fontSize = translationFontSizeSp.sp,
            lineHeight = (translationFontSizeSp * 1.5f).sp,
            color = HifzhunaTheme.colors.textSecondary
        )
    }

    HorizontalDivider(
        thickness = 1.dp,
        color = HifzhunaTheme.colors.cardBorder,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun InteractiveArabicText(
    annotatedText: AnnotatedString,
    arabicFontSizeSp: Float,
    naskhiFontFamily: FontFamily,
    onScreenTap: () -> Unit,
    onTogglePeekWord: (ayahId: Int, wordIndex: Int) -> Unit,
    onLongPressAyahId: (Int) -> Unit
) {
    var layoutResult by remember(annotatedText) { mutableStateOf<TextLayoutResult?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = annotatedText,
            fontFamily = naskhiFontFamily,
            fontSize = arabicFontSizeSp.sp,
            lineHeight = (arabicFontSizeSp * 1.85f).sp,
            color = HifzhunaTheme.colors.textPrimary,
            textAlign = TextAlign.Start,
            onTextLayout = { layoutResult = it },
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(annotatedText) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            val result = layoutResult
                            if (result == null || annotatedText.isEmpty()) {
                                onScreenTap()
                                return@detectTapGestures
                            }
                            val charOffset = result.getOffsetForPosition(tapOffset)
                                .coerceIn(0, annotatedText.length - 1)
                            val wordAnnotation = annotatedText
                                .getStringAnnotations(
                                    tag = BuildAyahAnnotatedStringUseCase.TAG_WORD,
                                    start = charOffset,
                                    end = (charOffset + 1).coerceAtMost(annotatedText.length)
                                )
                                .firstOrNull()
                            if (wordAnnotation != null) {
                                val parts = wordAnnotation.item.split(":")
                                val ayahId = parts.getOrNull(0)?.toIntOrNull()
                                val wordIdx = parts.getOrNull(1)?.toIntOrNull()
                                if (ayahId != null && wordIdx != null) {
                                    onTogglePeekWord(ayahId, wordIdx)
                                    return@detectTapGestures
                                }
                            }
                            onScreenTap()
                        },
                        onLongPress = { pressOffset ->
                            val result = layoutResult ?: return@detectTapGestures
                            if (annotatedText.isEmpty()) return@detectTapGestures
                            val charOffset = result.getOffsetForPosition(pressOffset)
                                .coerceIn(0, annotatedText.length - 1)
                            val ayahAnnotation = annotatedText
                                .getStringAnnotations(
                                    tag = BuildAyahAnnotatedStringUseCase.TAG_AYAH,
                                    start = charOffset,
                                    end = (charOffset + 1).coerceAtMost(annotatedText.length)
                                )
                                .firstOrNull()
                            val ayahId = ayahAnnotation?.item?.toIntOrNull()
                            if (ayahId != null) {
                                onLongPressAyahId(ayahId)
                            }
                        }
                    )
                }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AyahLongPressActionSheet(
    ayah: MushafAyahItem,
    surahName: String,
    onDismiss: () -> Unit,
    onMarkLastRead: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPlayAudio: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = HifzhunaTheme.colors.cardBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (surahName.isNotBlank()) "$surahName • Ayat ke-${ayah.ayahNumber}" else "Ayat ke-${ayah.ayahNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HifzhunaTheme.colors.textPrimary
            )
            Text(
                text = "Juz ${ayah.juz}",
                style = MaterialTheme.typography.labelSmall,
                color = HifzhunaTheme.colors.textSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)
            Spacer(modifier = Modifier.height(4.dp))

            AyahMenuActionRow(
                icon = Icons.Outlined.History,
                title = "Tandai Bacaan Terakhir",
                subtitle = "Menggantikan tanda bacaan terakhir sebelumnya",
                onClick = onMarkLastRead
            )

            AyahMenuActionRow(
                icon = if (ayah.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkAdd,
                title = if (ayah.isBookmarked) "Hapus Penanda Ayat" else "Tandai Penanda Ayat",
                subtitle = if (ayah.isBookmarked) "Keluarkan ayat dari daftar bookmark" else "Simpan ayat ke daftar penanda profil",
                onClick = onToggleBookmark
            )

            AyahMenuActionRow(
                icon = Icons.Outlined.PlayArrow,
                title = "Mainkan Suara",
                subtitle = if (ayah.isAudioDownloaded) {
                    "Putar murottal ayat secara offline"
                } else {
                    "Audio belum tersedia, ketuk untuk opsi unduh"
                },
                onClick = onPlayAudio
            )
        }
    }
}

@Composable
private fun AyahMenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = HifzhunaTheme.colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Composable
private fun StatusTag(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = HifzhunaTheme.colors.highlightSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private fun buildMushafRows(
    sections: List<MushafSurahSection>,
    basmalahText: String,
    isTranslationLayout: Boolean
): List<MushafListRow> {
    if (sections.isEmpty()) return emptyList()
    val rows = mutableListOf<MushafListRow>()
    sections.forEachIndexed { index, section ->
        rows += MushafListRow.SurahHeaderRow(
            sectionIndex = index,
            surah = section.surah,
            showBasmalah = section.shouldShowBasmalahHeader(basmalahText),
            basmalahText = basmalahText
        )
        if (isTranslationLayout) {
            section.ayahs.forEach { ayah ->
                rows += MushafListRow.TranslationAyahRow(ayah)
            }
        } else {
            section.ayahs.chunked(15).forEach { group ->
                rows += MushafListRow.InlineChunkRow(
                    surahId = section.surah.id,
                    ayahs = group
                )
            }
        }
    }
    return rows
}

private fun findAyahById(
    sections: List<MushafSurahSection>,
    ayahId: Int
): MushafAyahItem? {
    for (section in sections) {
        val match = section.ayahs.firstOrNull { it.ayahId == ayahId }
        if (match != null) return match
    }
    return null
}

private fun mushafModeLabel(mode: MushafMode): String = when (mode) {
    MushafMode.NORMAL -> "Normal"
    MushafMode.TAHFIDZ_1 -> "Tahfidz 1"
    MushafMode.TAHFIDZ_2 -> "Tahfidz 2"
    MushafMode.MUROJAAH -> "Muroja'ah"
    MushafMode.TERJEMAH -> "Terjemah"
}

private fun revelationLabel(type: RevelationType): String = when (type) {
    RevelationType.MAKKIYAH -> "Makkiyah"
    RevelationType.MADANIYAH -> "Madaniyah"
}

@Preview(showBackground = true, name = "Mushaf Reader Normal UX")
@Composable
private fun MushafReaderNormalPreview() {
    HifzhunaTheme(darkTheme = false) {
        MushafReaderScreenContent(
            uiState = MushafReaderUiState(
                sections = listOf(
                    MushafSurahSection(
                        surah = MushafSurahHeader(
                            id = 2,
                            nameLatin = "Surah Contoh 1",
                            nameArabic = "Surah Contoh 1",
                            nameIndonesian = "Arti Contoh 1",
                            revelationType = RevelationType.MADANIYAH,
                            ayahCount = 2
                        ),
                        ayahs = listOf(
                            MushafAyahItem(
                                ayahId = 1,
                                surahId = 2,
                                ayahNumber = 1,
                                page = 1,
                                juz = 1,
                                textArabic = "Kata1 Kata2 Kata3 Kata4",
                                textIndonesian = "Terjemahan contoh ayat ke-1.",
                                wordBoundaries = emptyList(),
                                tajwidSpans = listOf(
                                    TajwidColorRange(6, 11, TajwidRuleType.GHUNNAH)
                                ),
                                isBookmarked = true
                            ),
                            MushafAyahItem(
                                ayahId = 2,
                                surahId = 2,
                                ayahNumber = 2,
                                page = 1,
                                juz = 1,
                                textArabic = "Kata5 Kata6 Kata7 Kata8",
                                textIndonesian = "Terjemahan contoh ayat ke-2.",
                                wordBoundaries = emptyList(),
                                tajwidSpans = listOf(
                                    TajwidColorRange(0, 5, TajwidRuleType.QALQALAH)
                                )
                            )
                        )
                    )
                ),
                basmalahText = "Basmalah Contoh",
                selectedMode = MushafMode.NORMAL
            ),
            onBackClick = {},
            onSelectMode = {},
            onLoadNextSurah = {},
            onTogglePeekWord = { _, _ -> },
            onResetPeekWords = {},
            onOpenAyahMenu = {},
            onDismissAyahMenu = {},
            onMarkLastRead = {},
            onToggleBookmark = {},
            onPlayOrOfferAudio = {},
            onStopAudio = {},
            onConfirmDownloadAyahAudio = {},
            onDismissDownloadOffer = {}
        )
    }
}

@Preview(showBackground = true, name = "Mushaf Reader Tahfidz Swipe Dark")
@Composable
private fun MushafReaderTahfidzPreview() {
    HifzhunaTheme(darkTheme = true) {
        MushafReaderScreenContent(
            uiState = MushafReaderUiState(
                sections = listOf(
                    MushafSurahSection(
                        surah = MushafSurahHeader(
                            id = 1,
                            nameLatin = "Surah Contoh 2",
                            nameArabic = "Surah Contoh 2",
                            nameIndonesian = "Arti Contoh 2",
                            revelationType = RevelationType.MAKKIYAH,
                            ayahCount = 1
                        ),
                        ayahs = listOf(
                            MushafAyahItem(
                                ayahId = 1,
                                surahId = 1,
                                ayahNumber = 1,
                                page = 1,
                                juz = 1,
                                textArabic = "Kata1 Kata2 Kata3 Kata4 Kata5 Kata6 Kata7",
                                textIndonesian = "Terjemahan contoh ayat ke-1.",
                                wordBoundaries = emptyList(),
                                tajwidSpans = emptyList()
                            )
                        )
                    )
                ),
                basmalahText = "Basmalah Contoh",
                selectedMode = MushafMode.TAHFIDZ_2,
                peekedWords = setOf(1 to 1)
            ),
            onBackClick = {},
            onSelectMode = {},
            onLoadNextSurah = {},
            onTogglePeekWord = { _, _ -> },
            onResetPeekWords = {},
            onOpenAyahMenu = {},
            onDismissAyahMenu = {},
            onMarkLastRead = {},
            onToggleBookmark = {},
            onPlayOrOfferAudio = {},
            onStopAudio = {},
            onConfirmDownloadAyahAudio = {},
            onDismissDownloadOffer = {}
        )
    }
}