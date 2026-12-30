package com.hifzhuna.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hifzhuna.app.core.designsystem.HifzhunaTheme

@Immutable
data class MissingAudioDialogState(
    val surahId: Int,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int,
    val missingCount: Int,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val completedCount: Int = 0
) {
    val isSingleAyah: Boolean
        get() = startAyah == endAyah
}

@Composable
fun MissingAudioDownloadDialog(
    state: MissingAudioDialogState,
    onConfirmDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!state.isDownloading) onDismiss()
        },
        containerColor = HifzhunaTheme.colors.cardBackground,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isDownloading) "Mengunduh Audio..." else "Audio Belum Diunduh",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rangeText = if (state.isSingleAyah) {
                    "${state.surahName} • Ayat ke-${state.startAyah}"
                } else {
                    "${state.surahName} • Ayat ${state.startAyah}–${state.endAyah} (${state.missingCount} ayat belum tersedia)"
                }

                Text(
                    text = rangeText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = HifzhunaTheme.colors.textPrimary
                )

                if (state.isDownloading) {
                    Text(
                        text = "Mengunduh ${state.completedCount} / ${state.missingCount} ayat...",
                        style = MaterialTheme.typography.bodySmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { state.downloadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = HifzhunaTheme.colors.cardBorder
                    )
                } else {
                    Text(
                        text = "File audio belum tersimpan di perangkat. Unduh sekarang agar dapat diputar secara offline?",
                        style = MaterialTheme.typography.bodySmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }
            }
        },
        confirmButton = {
            if (!state.isDownloading) {
                Button(
                    onClick = onConfirmDownload,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Unduh Sekarang")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (state.isDownloading) "Sembunyikan" else "Nanti")
            }
        }
    )
}

@Preview(showBackground = true, name = "Dialog Penawaran Download Range")
@Composable
private fun MissingAudioDownloadDialogPreview() {
    HifzhunaTheme(darkTheme = false) {
        MissingAudioDownloadDialog(
            state = MissingAudioDialogState(
                surahId = 1,
                surahName = "Surah Contoh 1",
                startAyah = 1,
                endAyah = 7,
                missingCount = 7,
                isDownloading = false
            ),
            onConfirmDownload = {},
            onDismiss = {}
        )
    }
}