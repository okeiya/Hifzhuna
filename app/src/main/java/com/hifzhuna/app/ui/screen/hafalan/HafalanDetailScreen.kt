package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.domain.model.HafalanStatus
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HafalanDetailScreen(
    uiStateFlow: StateFlow<HafalanDetailUiState>,
    onBackClick: () -> Unit,
    onSetorHafalanClick: (Long) -> Unit,
    onShowMushafClick: (surahId: Int, startAyah: Int) -> Unit,
    onToggleSubmissionAudio: (String) -> Unit,
    onDeleteTarget: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    HafalanDetailScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSetorHafalanClick = onSetorHafalanClick,
        onShowMushafClick = onShowMushafClick,
        onToggleSubmissionAudio = onToggleSubmissionAudio,
        onDeleteTarget = onDeleteTarget,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HafalanDetailScreenContent(
    uiState: HafalanDetailUiState,
    onBackClick: () -> Unit,
    onSetorHafalanClick: (Long) -> Unit,
    onShowMushafClick: (surahId: Int, startAyah: Int) -> Unit,
    onToggleSubmissionAudio: (String) -> Unit,
    onDeleteTarget: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Hafalan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = HifzhunaTheme.colors.textPrimary
                    )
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
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus Target",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.isLoading) {
                item(key = "loading") {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item(key = "target_summary") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
                    border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.surahName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HifzhunaTheme.colors.textPrimary
                                )
                                Text(
                                    text = "Ayat ${uiState.startAyah} – ${uiState.endAyah}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = HifzhunaTheme.colors.textSecondary
                                )
                            }
                            HafalanStatusBadge(status = uiState.status)
                        }

                        HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Jangka Waktu: ${uiState.durationDays} Hari (${uiState.periodLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = HifzhunaTheme.colors.textSecondary
                            )
                        }

                        if (uiState.reminderLabel.isNotBlank()) {
                            Text(
                                text = "Pengingat: ${uiState.reminderLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = HifzhunaTheme.colors.textSecondary
                            )
                        }

                        uiState.lastScore?.let { score ->
                            Text(
                                text = "Skor Terakhir: $score / 100",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onSetorHafalanClick(uiState.targetId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Setor Hafalan")
                            }

                            OutlinedButton(
                                onClick = { onShowMushafClick(uiState.surahId, uiState.startAyah) },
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
                    }
                }
            }

            item(key = "history_header") {
                Text(
                    text = "Riwayat Pengecekan Hafalan (${uiState.submissions.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            }

            if (uiState.submissions.isEmpty()) {
                item(key = "empty_history") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
                        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "Belum ada riwayat setoran untuk target ini. Tekan \"Setor Hafalan\" untuk mulai mengecek.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HifzhunaTheme.colors.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = uiState.submissions,
                    key = { it.id }
                ) { submission ->
                    SubmissionHistoryCard(
                        item = submission,
                        isPlayingAudio = uiState.playingSubmissionAudioPath == submission.audioRelativePath,
                        onToggleAudio = { path -> onToggleSubmissionAudio(path) }
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Hapus Target Hafalan?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = "Target hafalan beserta seluruh riwayat setorannya akan dihapus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteTarget(uiState.targetId)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun SubmissionHistoryCard(
    item: HafalanSubmissionHistoryItem,
    isPlayingAudio: Boolean,
    onToggleAudio: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = HifzhunaTheme.colors.cardBackground),
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = item.submittedAtLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                    Text(
                        text = "Skor: ${item.totalScore} / 100",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HafalanStatusBadge(status = item.resultStatus)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CriteriaMiniChip("Lancar", item.fluencyScore, Modifier.weight(1f))
                CriteriaMiniChip("Huruf", item.accuracyScore, Modifier.weight(1f))
                CriteriaMiniChip("Mad", item.maddScore, Modifier.weight(1f))
                CriteriaMiniChip("Tajwid", item.tajwidScore, Modifier.weight(1f))
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = "Catatan: ${item.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textPrimary
                )
            }

            item.audioRelativePath?.let { path ->
                OutlinedButton(
                    onClick = { onToggleAudio(path) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingAudio) {
                            "Hentikan Rekaman"
                        } else {
                            "Putar Rekaman (${item.audioDurationLabel})"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CriteriaMiniChip(
    label: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$score/3",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = HifzhunaTheme.colors.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Preview(showBackground = true, name = "Detail Hafalan")
@Composable
private fun HafalanDetailPreview() {
    HifzhunaTheme(darkTheme = false) {
        HafalanDetailScreenContent(
            uiState = HafalanDetailUiState(
                targetId = 1L,
                surahId = 1,
                surahName = "Surah Contoh 1",
                startAyah = 1,
                endAyah = 7,
                durationDays = 7,
                periodLabel = "30 Des – 6 Jan",
                status = HafalanStatus.MUROJAAH,
                lastScore = 88,
                reminderLabel = "Setiap hari pukul 05:30",
                submissions = listOf(
                    HafalanSubmissionHistoryItem(
                        id = 10L,
                        submittedAtLabel = "30 Des 2026, 06:15",
                        totalScore = 88,
                        resultStatus = HafalanStatus.MUROJAAH,
                        fluencyScore = 3,
                        accuracyScore = 3,
                        maddScore = 2,
                        tajwidScore = 3,
                        notes = "Perlu jaga mad wajib di ayat akhir.",
                        audioRelativePath = "recordings/1/sample.m4a",
                        audioDurationLabel = "01:12"
                    )
                )
            ),
            onBackClick = {},
            onSetorHafalanClick = {},
            onShowMushafClick = { _, _ -> },
            onToggleSubmissionAudio = {},
            onDeleteTarget = {}
        )
    }
}