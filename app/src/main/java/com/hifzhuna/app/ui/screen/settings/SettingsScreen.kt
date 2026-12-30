package com.hifzhuna.app.ui.screen.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiStateFlow: StateFlow<SettingsUiState>,
    onLinkGoogleDrive: () -> Unit,
    onUnlinkGoogleDrive: () -> Unit,
    onBackupToDrive: () -> Unit,
    onRestoreFromDrive: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit,
    onStartAudioDownload: () -> Unit,
    onPauseAudioDownload: () -> Unit,
    onDeleteOfflineAudio: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    SettingsScreenContent(
        uiState = uiState,
        onLinkGoogleDrive = onLinkGoogleDrive,
        onUnlinkGoogleDrive = onUnlinkGoogleDrive,
        onBackupToDrive = onBackupToDrive,
        onRestoreFromDrive = onRestoreFromDrive,
        onDarkModeChange = onDarkModeChange,
        onShowTranslationChange = onShowTranslationChange,
        onArabicFontSizeChange = onArabicFontSizeChange,
        onTranslationFontSizeChange = onTranslationFontSizeChange,
        onStartAudioDownload = onStartAudioDownload,
        onPauseAudioDownload = onPauseAudioDownload,
        onDeleteOfflineAudio = onDeleteOfflineAudio,
        onNavigateToAbout = onNavigateToAbout,
        modifier = modifier
    )
}

@Composable
fun SettingsScreenContent(
    uiState: SettingsUiState,
    onLinkGoogleDrive: () -> Unit,
    onUnlinkGoogleDrive: () -> Unit,
    onBackupToDrive: () -> Unit,
    onRestoreFromDrive: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit,
    onStartAudioDownload: () -> Unit,
    onPauseAudioDownload: () -> Unit,
    onDeleteOfflineAudio: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRestoreConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteAudioConfirmDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "settings_header") {
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HifzhunaTheme.colors.textPrimary
            )
        }

        // 1. Bagian Akun & Cadangan Google Drive
        item(key = "account_backup_section") {
            AccountBackupCard(
                driveState = uiState.driveBackup,
                onLinkGoogleDrive = onLinkGoogleDrive,
                onUnlinkGoogleDrive = onUnlinkGoogleDrive,
                onBackupToDrive = onBackupToDrive,
                onRequestRestore = { showRestoreConfirmDialog = true }
            )
        }

        // 2. Bagian Tampilan (Mode Normal/Dark, Terjemahan, Slider Ukuran Font)
        item(key = "display_section") {
            DisplaySettingsCard(
                displayState = uiState.display,
                onDarkModeChange = onDarkModeChange,
                onShowTranslationChange = onShowTranslationChange,
                onArabicFontSizeChange = onArabicFontSizeChange,
                onTranslationFontSizeChange = onTranslationFontSizeChange
            )
        }

        // 3. Bagian Audio Offline (Tanpa label/nama qari)
        item(key = "offline_audio_section") {
            OfflineAudioCard(
                audioState = uiState.offlineAudio,
                onStartDownload = onStartAudioDownload,
                onPauseDownload = onPauseAudioDownload,
                onRequestDelete = { showDeleteAudioConfirmDialog = true }
            )
        }

        // 4. Baris Tentang Aplikasi (Atribusi Sumber Data)
        item(key = "about_section") {
            AboutAppCard(
                appVersion = uiState.appVersion,
                onClick = onNavigateToAbout
            )
        }
    }

    if (showRestoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog = false },
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Pulihkan Cadangan?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Data profil, preferensi, bacaan terakhir, penanda, target hafalan, dan rekaman audio saat ini akan digantikan oleh data cadangan dari Google Drive.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirmDialog = false
                        onRestoreFromDrive()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Pulihkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteAudioConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAudioConfirmDialog = false },
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Hapus Audio Offline?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Seluruh file audio murottal yang tersimpan di perangkat (${uiState.offlineAudio.downloadedSizeLabel}) akan dihapus. Anda dapat mengunduhnya kembali kapan saja.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAudioConfirmDialog = false
                        onDeleteOfflineAudio()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAudioConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HifzhunaTheme.colors.cardBackground
        ),
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun AccountBackupCard(
    driveState: DriveBackupUiState,
    onLinkGoogleDrive: () -> Unit,
    onUnlinkGoogleDrive: () -> Unit,
    onBackupToDrive: () -> Unit,
    onRequestRestore: () -> Unit
) {
    SettingsCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Akun & Cadangan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = HifzhunaTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Simpan preferensi, profil, bacaan terakhir, penanda bacaan, data hafalan, dan rekaman audio (.m4a) ke Google Drive (appDataFolder).",
                style = MaterialTheme.typography.bodySmall,
                color = HifzhunaTheme.colors.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Status tautan akun Google Drive
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (driveState.isGoogleAccountLinked) {
                    HifzhunaTheme.colors.highlightSurface
                } else {
                    MaterialTheme.colorScheme.background
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (driveState.isGoogleAccountLinked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        HifzhunaTheme.colors.cardBorder
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (driveState.isGoogleAccountLinked) {
                            Icons.Outlined.CloudDone
                        } else {
                            Icons.Outlined.CloudOff
                        },
                        contentDescription = null,
                        tint = if (driveState.isGoogleAccountLinked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            HifzhunaTheme.colors.textSecondary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (driveState.isGoogleAccountLinked) {
                                "Terhubung ke Google Drive"
                            } else {
                                "Belum Tertaut"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )
                        if (driveState.isGoogleAccountLinked && !driveState.linkedAccountEmail.isNullOrBlank()) {
                            Text(
                                text = driveState.linkedAccountEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = HifzhunaTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!driveState.lastBackupLabel.isNullOrBlank()) {
                            Text(
                                text = "Cadangan terakhir: ${driveState.lastBackupLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HifzhunaTheme.colors.textSecondary
                            )
                        }
                    }

                    if (driveState.isGoogleAccountLinked) {
                        TextButton(
                            onClick = onUnlinkGoogleDrive,
                            enabled = !driveState.isBusy
                        ) {
                            Text(
                                text = "Putuskan",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (driveState.isBusy) {
                Spacer(modifier = Modifier.height(12.dp))
                val operationText = when (driveState.operation) {
                    DriveSyncOperation.LINKING -> "Menghubungkan akun Google Drive..."
                    DriveSyncOperation.BACKING_UP -> driveState.statusMessage ?: "Mencadangkan data ke Google Drive..."
                    DriveSyncOperation.RESTORING -> driveState.statusMessage ?: "Memulihkan data dari Google Drive..."
                    DriveSyncOperation.IDLE -> ""
                }
                Text(
                    text = operationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                val progressValue = driveState.progress
                if (progressValue != null) {
                    LinearProgressIndicator(
                        progress = { progressValue.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (!driveState.statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = driveState.statusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (!driveState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = driveState.errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!driveState.isGoogleAccountLinked) {
                Button(
                    onClick = onLinkGoogleDrive,
                    enabled = !driveState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Tautkan Akun Google Drive")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBackupToDrive,
                        enabled = !driveState.isBusy,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Backup,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cadangkan")
                    }
                    OutlinedButton(
                        onClick = onRequestRestore,
                        enabled = !driveState.isBusy,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pulihkan")
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplaySettingsCard(
    displayState: DisplayPreferencesUiState,
    onDarkModeChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit
) {
    SettingsCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tampilan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                if (displayState.activeProfileName.isNotBlank()) {
                    Text(
                        text = "Profil: ${displayState.activeProfileName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Normal vs Dark
            Text(
                text = "Tema Aplikasi",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = HifzhunaTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = !displayState.isDarkMode,
                    onClick = { onDarkModeChange(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.primary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.background,
                        inactiveContentColor = HifzhunaTheme.colors.textSecondary,
                        inactiveBorderColor = HifzhunaTheme.colors.cardBorder
                    )
                ) {
                    Text("Normal")
                }
                SegmentedButton(
                    selected = displayState.isDarkMode,
                    onClick = { onDarkModeChange(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.DarkMode,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.primary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.background,
                        inactiveContentColor = HifzhunaTheme.colors.textSecondary,
                        inactiveBorderColor = HifzhunaTheme.colors.cardBorder
                    )
                ) {
                    Text("Dark")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            // Switch tampilkan terjemahan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tampilkan Terjemahan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                    Text(
                        text = "Aktifkan terjemahan Bahasa Indonesia di bawah ayat",
                        style = MaterialTheme.typography.bodySmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = displayState.showTranslation,
                    onCheckedChange = onShowTranslationChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedBorderColor = HifzhunaTheme.colors.cardBorder
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            // Slider ukuran font Arab
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ukuran Font Arab",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "${displayState.arabicFontSizeSp.roundToInt()} sp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = displayState.arabicFontSizeSp,
                onValueChange = onArabicFontSizeChange,
                valueRange = 18f..42f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = HifzhunaTheme.colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Slider ukuran font terjemahan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ukuran Font Terjemah",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "${displayState.translationFontSizeSp.roundToInt()} sp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = displayState.translationFontSizeSp,
                onValueChange = onTranslationFontSizeChange,
                valueRange = 12f..22f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = HifzhunaTheme.colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Kotak pratinjau skala huruf dengan teks dummy Latin/non-ayat
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Pratinjau Skala Tampilan",
                        style = MaterialTheme.typography.labelSmall,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                    Text(
                        text = "Contoh skala teks utama mushaf",
                        fontSize = displayState.arabicFontSizeSp.sp,
                        lineHeight = (displayState.arabicFontSizeSp * 1.4f).sp,
                        fontWeight = FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                    Text(
                        text = "Contoh skala teks terjemahan Bahasa Indonesia pada mode baca.",
                        fontSize = displayState.translationFontSizeSp.sp,
                        lineHeight = (displayState.translationFontSizeSp * 1.4f).sp,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineAudioCard(
    audioState: OfflineAudioUiState,
    onStartDownload: () -> Unit,
    onPauseDownload: () -> Unit,
    onRequestDelete: () -> Unit
) {
    SettingsCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audio Offline",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                AudioStatusBadge(state = audioState.state)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Unduh paket audio murottal per ayat agar dapat diputar tanpa koneksi internet.",
                style = MaterialTheme.typography.bodySmall,
                color = HifzhunaTheme.colors.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${audioState.downloadedAyahCount} / ${audioState.totalAyahCount} ayat",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "${audioState.downloadedSizeLabel} / ${audioState.totalSizeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }

            if (audioState.downloadedAyahCount > 0 || audioState.state == OfflineAudioState.DOWNLOADING) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { audioState.progressFraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = HifzhunaTheme.colors.cardBorder
                )
            }

            if (!audioState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = audioState.errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (audioState.state) {
                    OfflineAudioState.NOT_DOWNLOADED,
                    OfflineAudioState.ERROR -> {
                        Button(
                            onClick = onStartDownload,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unduh")
                        }
                    }

                    OfflineAudioState.DOWNLOADING -> {
                        OutlinedButton(
                            onClick = onPauseDownload,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Jeda")
                        }
                        OutlinedButton(
                            onClick = onRequestDelete,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    OfflineAudioState.PAUSED -> {
                        Button(
                            onClick = onStartDownload,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lanjutkan")
                        }
                        OutlinedButton(
                            onClick = onRequestDelete,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    OfflineAudioState.COMPLETED -> {
                        OutlinedButton(
                            onClick = onRequestDelete,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus Audio Offline", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioStatusBadge(state: OfflineAudioState) {
    val (label, textColor, bgColor) = when (state) {
        OfflineAudioState.NOT_DOWNLOADED -> Triple(
            "Belum Diunduh",
            HifzhunaTheme.colors.textSecondary,
            MaterialTheme.colorScheme.background
        )
        OfflineAudioState.DOWNLOADING -> Triple(
            "Mengunduh",
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer
        )
        OfflineAudioState.PAUSED -> Triple(
            "Dijeda",
            HifzhunaTheme.colors.statusMurojaah,
            MaterialTheme.colorScheme.background
        )
        OfflineAudioState.COMPLETED -> Triple(
            "Tersimpan",
            HifzhunaTheme.colors.statusLulus,
            HifzhunaTheme.colors.highlightSurface
        )
        OfflineAudioState.ERROR -> Triple(
            "Gagal",
            MaterialTheme.colorScheme.error,
            MaterialTheme.colorScheme.background
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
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
private fun AboutAppCard(
    appVersion: String,
    onClick: () -> Unit
) {
    SettingsCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Tentang Aplikasi",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tentang Aplikasi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "Atribusi sumber data teks Al-Quran & versi $appVersion",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buka Tentang Aplikasi",
                tint = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Preview(showBackground = true, name = "Settings Normal Mode")
@Composable
private fun SettingsScreenNormalPreview() {
    HifzhunaTheme(darkTheme = false) {
        SettingsScreenContent(
            uiState = SettingsUiState(
                driveBackup = DriveBackupUiState(
                    isGoogleAccountLinked = true,
                    linkedAccountEmail = "pengguna@contoh.id",
                    lastBackupLabel = "Hari ini, 08:30"
                ),
                display = DisplayPreferencesUiState(
                    activeProfileName = "Profil Utama",
                    isDarkMode = false,
                    showTranslation = true,
                    arabicFontSizeSp = 26f,
                    translationFontSizeSp = 14f
                ),
                offlineAudio = OfflineAudioUiState(
                    state = OfflineAudioState.PAUSED,
                    downloadedAyahCount = 1520,
                    totalAyahCount = 6236,
                    downloadedSizeLabel = "112 MB",
                    totalSizeLabel = "460 MB"
                )
            ),
            onLinkGoogleDrive = {},
            onUnlinkGoogleDrive = {},
            onBackupToDrive = {},
            onRestoreFromDrive = {},
            onDarkModeChange = {},
            onShowTranslationChange = {},
            onArabicFontSizeChange = {},
            onTranslationFontSizeChange = {},
            onStartAudioDownload = {},
            onPauseAudioDownload = {},
            onDeleteOfflineAudio = {},
            onNavigateToAbout = {}
        )
    }
}

@Preview(showBackground = true, name = "Settings Dark Mode")
@Composable
private fun SettingsScreenDarkPreview() {
    HifzhunaTheme(darkTheme = true) {
        SettingsScreenContent(
            uiState = SettingsUiState(
                driveBackup = DriveBackupUiState(isGoogleAccountLinked = false),
                display = DisplayPreferencesUiState(
                    activeProfileName = "Profil Utama",
                    isDarkMode = true,
                    showTranslation = false,
                    arabicFontSizeSp = 28f,
                    translationFontSizeSp = 15f
                ),
                offlineAudio = OfflineAudioUiState(
                    state = OfflineAudioState.NOT_DOWNLOADED,
                    downloadedAyahCount = 0,
                    totalAyahCount = 6236,
                    downloadedSizeLabel = "0 MB",
                    totalSizeLabel = "460 MB"
                )
            ),
            onLinkGoogleDrive = {},
            onUnlinkGoogleDrive = {},
            onBackupToDrive = {},
            onRestoreFromDrive = {},
            onDarkModeChange = {},
            onShowTranslationChange = {},
            onArabicFontSizeChange = {},
            onTranslationFontSizeChange = {},
            onStartAudioDownload = {},
            onPauseAudioDownload = {},
            onDeleteOfflineAudio = {},
            onNavigateToAbout = {}
        )
    }
}