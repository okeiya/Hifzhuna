package com.hifzhuna.app.ui.screen.hafalan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.core.designsystem.rememberQuranFontPack
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.usecase.AyahRenderInput
import com.hifzhuna.app.domain.usecase.BuildAyahAnnotatedStringUseCase
import com.hifzhuna.app.domain.usecase.MushafMaskColors
import com.hifzhuna.app.ui.screen.mushaf.MushafAyahItem
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SetorHafalanScreen(
    uiStateFlow: StateFlow<SetorHafalanUiState>,
    onBackClick: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onDiscardRecording: () -> Unit,
    onTogglePreviewPlayback: () -> Unit,
    onFluencyScoreChange: (Int) -> Unit,
    onAccuracyScoreChange: (Int) -> Unit,
    onMaddScoreChange: (Int) -> Unit,
    onTajwidScoreChange: (Int) -> Unit,
    onStatusChange: (HafalanStatus) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveSubmission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    SetorHafalanScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onStartRecording = onStartRecording,
        onStopRecording = onStopRecording,
        onDiscardRecording = onDiscardRecording,
        onTogglePreviewPlayback = onTogglePreviewPlayback,
        onFluencyScoreChange = onFluencyScoreChange,
        onAccuracyScoreChange = onAccuracyScoreChange,
        onMaddScoreChange = onMaddScoreChange,
        onTajwidScoreChange = onTajwidScoreChange,
        onStatusChange = onStatusChange,
        onNotesChange = onNotesChange,
        onSaveSubmission = onSaveSubmission,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetorHafalanScreenContent(
    uiState: SetorHafalanUiState,
    onBackClick: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onDiscardRecording: () -> Unit,
    onTogglePreviewPlayback: () -> Unit,
    onFluencyScoreChange: (Int) -> Unit,
    onAccuracyScoreChange: (Int) -> Unit,
    onMaddScoreChange: (Int) -> Unit,
    onTajwidScoreChange: (Int) -> Unit,
    onStatusChange: (HafalanStatus) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveSubmission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var micPermissionError by rememberSaveable { mutableStateOf(false) }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = false
            onStartRecording()
        } else {
            micPermissionError = true
        }
    }

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = false
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    val naskhiFontFamily = rememberQuranFontPack().mushafFontFamily

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        containerColor = MaterialTheme.colorScheme.background,
        sheetContainerColor = HifzhunaTheme.colors.cardBackground,
        sheetContentColor = HifzhunaTheme.colors.textPrimary,
        sheetPeekHeight = 64.dp,
        sheetDragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(HifzhunaTheme.colors.cardBorder)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Mushaf Target (${uiState.surahName} • Ayat ${uiState.startAyah}–${uiState.endAyah})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Setor Hafalan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HifzhunaTheme.colors.textPrimary
                        )
                        Text(
                            text = "${uiState.surahName} • Ayat ${uiState.startAyah}–${uiState.endAyah}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = HifzhunaTheme.colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        sheetContent = {
            MushafTargetDrawerContent(
                ayahs = uiState.targetAyahs,
                arabicFontSizeSp = uiState.arabicFontSizeSp,
                naskhiFontFamily = naskhiFontFamily,
                isRecording = uiState.isRecording,
                elapsedMs = uiState.recordingElapsedMs
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 84.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Kartu Rekaman Audio (.m4a AAC) + Tombol Tampilkan Mushaf Paralel
            item(key = "recorder_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
                    border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Rekaman Setoran (.m4a)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = HifzhunaTheme.colors.textPrimary
                            )
                            Text(
                                text = formatDurationMs(
                                    if (uiState.isRecording) uiState.recordingElapsedMs else uiState.recordedDurationMs
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.isRecording) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (uiState.isRecording) {
                                        onStopRecording()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            micPermissionError = false
                                            onStartRecording()
                                        } else {
                                            recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.isRecording) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            ) {
                                Icon(
                                    imageVector = if (uiState.isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (uiState.isRecording) "Hentikan" else "Rekam")
                            }

                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        if (sheetState.currentValue == SheetValue.Expanded) {
                                            sheetState.partialExpand()
                                        } else {
                                            sheetState.expand()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tampilkan Mushaf")
                            }
                        }

                        if (!uiState.recordedRelativePath.isNullOrBlank() && !uiState.isRecording) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onTogglePreviewPlayback,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPlayingPreview) {
                                            Icons.Outlined.Stop
                                        } else {
                                            Icons.Outlined.PlayArrow
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (uiState.isPlayingPreview) "Hentikan Putar" else "Putar Hasil Rekaman")
                                }
                                IconButton(onClick = onDiscardRecording) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus Rekaman",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        if (micPermissionError || !uiState.recorderError.isNullOrBlank()) {
                            Text(
                                text = uiState.recorderError ?: "Izin mikrofon diperlukan untuk merekam hafalan.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // 2. Kartu Penilaian 4 Kriteria (Skor 1-3 -> Total 0-100)
            item(key = "scoring_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
                    border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Penilaian Bacaan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = HifzhunaTheme.colors.textPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Skor: ${uiState.computedTotalScore} / 100",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        CriteriaScoreSelector(
                            title = "1. Kelancaran hafalan",
                            selectedScore = uiState.fluencyScore,
                            onSelectScore = onFluencyScoreChange
                        )
                        CriteriaScoreSelector(
                            title = "2. Ketepatan huruf & harokat",
                            selectedScore = uiState.accuracyScore,
                            onSelectScore = onAccuracyScoreChange
                        )
                        CriteriaScoreSelector(
                            title = "3. Ketepatan panjang pendek",
                            selectedScore = uiState.maddScore,
                            onSelectScore = onMaddScoreChange
                        )
                        CriteriaScoreSelector(
                            title = "4. Penerapan tajwid",
                            selectedScore = uiState.tajwidScore,
                            onSelectScore = onTajwidScoreChange
                        )
                    }
                }
            }

            // 3. Status & Catatan Pemeriksaan
            item(key = "status_notes_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
                    border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Status Hafalan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )

                        val statusOptions = listOf(
                            HafalanStatus.ULANGI to "Ulangi",
                            HafalanStatus.MUROJAAH to "Muroja'ah",
                            HafalanStatus.LULUS to "Lulus"
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            statusOptions.forEachIndexed { index, (status, label) ->
                                val isSelected = uiState.selectedStatus == status
                                SegmentedButton(
                                    selected = isSelected,
                                    onClick = { onStatusChange(status) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = statusOptions.size
                                    ),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        activeContentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(label)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = onNotesChange,
                            label = { Text("Catatan Pemeriksaan") },
                            placeholder = { Text("Tulis catatan ayat yang perlu diperbaiki...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item(key = "submit_button") {
                Button(
                    onClick = onSaveSubmission,
                    enabled = !uiState.isSaving && !uiState.isRecording,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (uiState.isSaving) "Menyimpan Setoran..." else "Simpan Setoran",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CriteriaScoreSelector(
    title: String,
    selectedScore: Int,
    onSelectScore: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = HifzhunaTheme.colors.textPrimary
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(1 to "1 (Kurang)", 2 to "2 (Cukup)", 3 to "3 (Baik)").forEachIndexed { idx, (score, label) ->
                SegmentedButton(
                    selected = selectedScore == score,
                    onClick = { onSelectScore(score) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafTargetDrawerContent(
    ayahs: List<MushafAyahItem>,
    arabicFontSizeSp: Float,
    naskhiFontFamily: FontFamily,
    isRecording: Boolean,
    elapsedMs: Long
) {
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 260.dp, max = 480.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (isRecording) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Rekaman berjalan paralel: ${formatDurationMs(elapsedMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = ayahs, key = { it.ayahId }) { ayah ->
                val annotated = remember(ayah, tajwidColors, maskColors) {
                    textBuilder.buildSingleAyah(
                        ayah = AyahRenderInput(
                            ayahId = ayah.ayahId,
                            ayahNumber = ayah.ayahNumber,
                            textArabic = ayah.textArabic,
                            tajwidSpans = ayah.tajwidSpans,
                            wordBoundaries = ayah.wordBoundaries
                        ),
                        mode = MushafMode.NORMAL,
                        peekedWords = emptySet(),
                        tajwidColors = tajwidColors,
                        maskColors = maskColors
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = annotated,
                        fontFamily = naskhiFontFamily,
                        fontSize = arabicFontSizeSp.sp,
                        lineHeight = (arabicFontSizeSp * 1.85f).sp,
                        color = HifzhunaTheme.colors.textPrimary,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)
            }
        }
    }
}

private fun formatDurationMs(durationMs: Long): String {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSec / 60L
    val seconds = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Preview(showBackground = true, name = "Setor Hafalan")
@Composable
private fun SetorHafalanPreview() {
    HifzhunaTheme(darkTheme = false) {
        SetorHafalanScreenContent(
            uiState = SetorHafalanUiState(
                targetId = 1L,
                surahName = "Surah Contoh 1",
                startAyah = 1,
                endAyah = 3,
                fluencyScore = 3,
                accuracyScore = 2,
                maddScore = 3,
                tajwidScore = 2,
                selectedStatus = HafalanStatus.ULANGI,
                targetAyahs = listOf(
                    MushafAyahItem(
                        ayahId = 1,
                        surahId = 1,
                        ayahNumber = 1,
                        page = 1,
                        juz = 1,
                        textArabic = "Kata1 Kata2 Kata3",
                        textIndonesian = "Terjemahan contoh ayat ke-1.",
                        wordBoundaries = emptyList(),
                        tajwidSpans = emptyList()
                    )
                )
            ),
            onBackClick = {},
            onStartRecording = {},
            onStopRecording = {},
            onDiscardRecording = {},
            onTogglePreviewPlayback = {},
            onFluencyScoreChange = {},
            onAccuracyScoreChange = {},
            onMaddScoreChange = {},
            onTajwidScoreChange = {},
            onStatusChange = {},
            onNotesChange = {},
            onSaveSubmission = {}
        )
    }
}