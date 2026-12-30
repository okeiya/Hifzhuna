package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.ui.components.MissingAudioDownloadDialog
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HafalanListScreen(
    uiStateFlow: StateFlow<HafalanListUiState>,
    onAddTargetClick: () -> Unit,
    onTargetClick: (Long) -> Unit,
    onPlayTargetAudio: (HafalanTargetCardItem) -> Unit,
    onStopTargetAudio: () -> Unit,
    onToggleLoopForTarget: (Long) -> Unit,
    onConfirmDownloadMissingAudio: () -> Unit,
    onDismissMissingAudioDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    HafalanListScreenContent(
        uiState = uiState,
        onAddTargetClick = onAddTargetClick,
        onTargetClick = onTargetClick,
        onPlayTargetAudio = onPlayTargetAudio,
        onStopTargetAudio = onStopTargetAudio,
        onToggleLoopForTarget = onToggleLoopForTarget,
        onConfirmDownloadMissingAudio = onConfirmDownloadMissingAudio,
        onDismissMissingAudioDialog = onDismissMissingAudioDialog,
        modifier = modifier
    )
}

@Composable
fun HafalanListScreenContent(
    uiState: HafalanListUiState,
    onAddTargetClick: () -> Unit,
    onTargetClick: (Long) -> Unit,
    onPlayTargetAudio: (HafalanTargetCardItem) -> Unit,
    onStopTargetAudio: () -> Unit,
    onToggleLoopForTarget: (Long) -> Unit,
    onConfirmDownloadMissingAudio: () -> Unit,
    onDismissMissingAudioDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTargetClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Target Hafalan"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Target Hafalan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                    Text(
                        text = "Pantau target, dengarkan rentang ayat, dan setor hafalan",
                        style = MaterialTheme.typography.bodySmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (uiState.targets.isEmpty() && !uiState.isLoading) {
                EmptyHafalanState(onAddTargetClick = onAddTargetClick)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.targets,
                        key = { it.id }
                    ) { target ->
                        val isCurrentlyPlaying =
                            uiState.playingTargetId == target.id && uiState.isPlayingAudio
                        val isLoopEnabled = target.id in uiState.loopEnabledTargetIds

                        HafalanTargetCard(
                            item = target,
                            isPlaying = isCurrentlyPlaying,
                            isLoopEnabled = isLoopEnabled,
                            onCardClick = { onTargetClick(target.id) },
                            onPlayOrStopClick = {
                                if (isCurrentlyPlaying) {
                                    onStopTargetAudio()
                                } else {
                                    onPlayTargetAudio(target)
                                }
                            },
                            onToggleLoop = { onToggleLoopForTarget(target.id) }
                        )
                    }
                }
            }
        }
    }

    uiState.missingAudioDialog?.let { dialogState ->
        MissingAudioDownloadDialog(
            state = dialogState,
            onConfirmDownload = onConfirmDownloadMissingAudio,
            onDismiss = onDismissMissingAudioDialog
        )
    }
}

@Composable
private fun HafalanTargetCard(
    item: HafalanTargetCardItem,
    isPlaying: Boolean,
    isLoopEnabled: Boolean,
    onCardClick: () -> Unit,
    onPlayOrStopClick: () -> Unit,
    onToggleLoop: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HifzhunaTheme.colors.cardBackground
        ),
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.surahName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = HifzhunaTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Ayat ${item.startAyah} – ${item.endAyah} • ${item.durationDays} Hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                    if (item.periodLabel.isNotBlank()) {
                        Text(
                            text = item.periodLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HafalanStatusBadge(status = item.status)
                    item.lastScore?.let { score ->
                        Text(
                            text = "Skor: $score",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPlaying) {
                    Button(
                        onClick = onPlayOrStopClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hentikan",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onPlayOrStopClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Dengarkan",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                FilterChip(
                    selected = isLoopEnabled,
                    onClick = onToggleLoop,
                    label = {
                        Text(
                            text = "Loop",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Repeat,
                            contentDescription = "Loop",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}

@Composable
fun HafalanStatusBadge(status: HafalanStatus) {
    val (label, textColor) = when (status) {
        HafalanStatus.BELUM_DICEK -> "Belum dicek" to HifzhunaTheme.colors.statusBelumDicek
        HafalanStatus.ULANGI -> "Ulangi" to HifzhunaTheme.colors.statusUlangi
        HafalanStatus.MUROJAAH -> "Muroja'ah" to HifzhunaTheme.colors.statusMurojaah
        HafalanStatus.LULUS -> "Lulus" to HifzhunaTheme.colors.statusLulus
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = textColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyHafalanState(onAddTargetClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.FactCheck,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Belum Ada Target Hafalan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HifzhunaTheme.colors.textPrimary
            )
            Text(
                text = "Tambahkan surat dan rentang ayat yang ingin dihafalkan beserta jadwal pengingatnya.",
                style = MaterialTheme.typography.bodySmall,
                color = HifzhunaTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAddTargetClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Target")
            }
        }
    }
}

@Preview(showBackground = true, name = "Landing Hafalan")
@Composable
private fun HafalanListPreview() {
    HifzhunaTheme(darkTheme = false) {
        HafalanListScreenContent(
            uiState = HafalanListUiState(
                targets = listOf(
                    HafalanTargetCardItem(
                        id = 1L,
                        surahId = 1,
                        surahName = "Surah Contoh 1",
                        startAyah = 1,
                        endAyah = 7,
                        durationDays = 7,
                        periodLabel = "30 Des – 6 Jan",
                        status = HafalanStatus.MUROJAAH,
                        lastScore = 88
                    ),
                    HafalanTargetCardItem(
                        id = 2L,
                        surahId = 2,
                        surahName = "Surah Contoh 2",
                        startAyah = 1,
                        endAyah = 20,
                        durationDays = 15,
                        periodLabel = "30 Des – 14 Jan",
                        status = HafalanStatus.BELUM_DICEK,
                        lastScore = null
                    )
                ),
                loopEnabledTargetIds = setOf(1L)
            ),
            onAddTargetClick = {},
            onTargetClick = {},
            onPlayTargetAudio = {},
            onStopTargetAudio = {},
            onToggleLoopForTarget = {},
            onConfirmDownloadMissingAudio = {},
            onDismissMissingAudioDialog = {}
        )
    }
}