package com.hifzhuna.app.ui.screen.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.data.remote.drive.HifzhunaSyncState

@Composable
fun HifzhunaBackupSection(
    modifier: Modifier = Modifier,
    viewModel: HifzhunaSyncViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        viewModel.handleAuthResult(activityResult.data)
    }

    LaunchedEffect(uiState.pendingConsentIntentSender) {
        val intentSender = uiState.pendingConsentIntentSender ?: return@LaunchedEffect
        viewModel.consumeConsentIntentSender()
        consentLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
    }

    HifzhunaBackupSectionContent(
        uiState = uiState,
        onLinkClick = viewModel::linkGoogleDrive,
        onUnlinkClick = viewModel::unlinkAccount,
        onBackupClick = viewModel::triggerManualBackup,
        onRestoreClick = viewModel::triggerManualRestore,
        onCancelSyncClick = viewModel::cancelSync,
        modifier = modifier
    )
}

@Composable
fun HifzhunaBackupSectionContent(
    uiState: HifzhunaSyncUiState,
    onLinkClick: () -> Unit,
    onUnlinkClick: () -> Unit,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onCancelSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRestoreConfirmDialog by rememberSaveable { mutableStateOf(false) }
    val isSyncRunning = uiState.syncState is HifzhunaSyncState.Running
    val isBusy = isSyncRunning || uiState.isAuthorizing

    Card(
        modifier = modifier.fillMaxWidth(),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Cadangan Google Drive",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "Simpan profil, preferensi, bookmark, bacaan terakhir, target hafalan, dan rekaman audio (.m4a) secara privat ke appDataFolder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }

            // Status Akun Tertaut
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.isAccountLinked) {
                    HifzhunaTheme.colors.highlightSurface
                } else {
                    MaterialTheme.colorScheme.background
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (uiState.isAccountLinked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        HifzhunaTheme.colors.cardBorder
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (uiState.isAccountLinked) {
                            Icons.Outlined.CloudDone
                        } else {
                            Icons.Outlined.CloudOff
                        },
                        contentDescription = null,
                        tint = if (uiState.isAccountLinked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            HifzhunaTheme.colors.textSecondary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.isAccountLinked) "Akun Tertaut" else "Belum Tertaut",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )
                        if (uiState.isAccountLinked && !uiState.accountEmail.isNullOrBlank()) {
                            Text(
                                text = uiState.accountEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = HifzhunaTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!uiState.lastBackupLabel.isNullOrBlank()) {
                            Text(
                                text = "Sinkronisasi terakhir: ${uiState.lastBackupLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HifzhunaTheme.colors.textSecondary
                            )
                        }
                    }

                    if (uiState.isAccountLinked) {
                        TextButton(
                            onClick = onUnlinkClick,
                            enabled = !isBusy
                        ) {
                            Text(
                                text = "Putuskan",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (uiState.isAuthorizing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = HifzhunaTheme.colors.cardBorder
                )
            }

            if (!uiState.authErrorMessage.isNullOrBlank()) {
                SyncStatusBanner(
                    isError = true,
                    message = uiState.authErrorMessage,
                    actionLabel = null,
                    onActionClick = null
                )
            }

            // Status & Progres Sinkronisasi
            when (val syncState = uiState.syncState) {
                is HifzhunaSyncState.Idle -> Unit

                is HifzhunaSyncState.Running -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = syncState.tahap,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = HifzhunaTheme.colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${syncState.persen}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { (syncState.persen / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = HifzhunaTheme.colors.cardBorder
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (syncState.totalItem > 0) {
                                        "Item ${syncState.itemSaatIni} dari ${syncState.totalItem}"
                                    } else {
                                        "Memproses..."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HifzhunaTheme.colors.textSecondary
                                )
                                TextButton(
                                    onClick = onCancelSyncClick
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Batal",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                is HifzhunaSyncState.Success -> {
                    SyncStatusBanner(
                        isError = false,
                        message = syncState.pesan,
                        actionLabel = null,
                        onActionClick = null
                    )
                }

                is HifzhunaSyncState.Error -> {
                    SyncStatusBanner(
                        isError = true,
                        message = syncState.pesan,
                        actionLabel = if (syncState.butuhLoginUlang) "Tautkan Ulang" else null,
                        onActionClick = if (syncState.butuhLoginUlang) onLinkClick else null
                    )
                }
            }

            // Tombol Aksi Utama
            if (!uiState.isAccountLinked) {
                Button(
                    onClick = onLinkClick,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Tautkan Google Drive")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBackupClick,
                        enabled = !isBusy,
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
                        Text("Cadangkan Sekarang")
                    }

                    OutlinedButton(
                        onClick = { showRestoreConfirmDialog = true },
                        enabled = !isBusy,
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

    if (showRestoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog = false },
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Pulihkan Data dari Google Drive?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Profil, preferensi, bacaan terakhir, penanda, dan riwayat hafalan di perangkat akan digantikan oleh data cadangan terakhir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirmDialog = false
                        onRestoreClick()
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
}

@Composable
private fun SyncStatusBanner(
    isError: Boolean,
    message: String,
    actionLabel: String?,
    onActionClick: (() -> Unit)?
) {
    val accentColor = if (isError) {
        MaterialTheme.colorScheme.error
    } else {
        HifzhunaTheme.colors.statusLulus
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) {
                    Icons.Outlined.ErrorOutline
                } else {
                    Icons.Outlined.CheckCircleOutline
                },
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onActionClick != null) {
                TextButton(onClick = onActionClick) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Backup Section Running")
@Composable
private fun HifzhunaBackupSectionRunningPreview() {
    HifzhunaTheme(darkTheme = false) {
        HifzhunaBackupSectionContent(
            uiState = HifzhunaSyncUiState(
                isAccountLinked = true,
                accountEmail = "pengguna@contoh.id",
                lastBackupLabel = "30 Des 2026, 09:15",
                syncState = HifzhunaSyncState.Running(
                    tahap = "Mengunggah rekaman setoran_1.m4a...",
                    itemSaatIni = 2,
                    totalItem = 5,
                    persen = 53
                )
            ),
            onLinkClick = {},
            onUnlinkClick = {},
            onBackupClick = {},
            onRestoreClick = {},
            onCancelSyncClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Backup Section Unlinked Dark")
@Composable
private fun HifzhunaBackupSectionUnlinkedDarkPreview() {
    HifzhunaTheme(darkTheme = true) {
        HifzhunaBackupSectionContent(
            uiState = HifzhunaSyncUiState(
                isAccountLinked = false,
                syncState = HifzhunaSyncState.Error(
                    pesan = "Izin akses Google Drive kedaluwarsa.",
                    butuhLoginUlang = true
                )
            ),
            onLinkClick = {},
            onUnlinkClick = {},
            onBackupClick = {},
            onRestoreClick = {},
            onCancelSyncClick = {}
        )
    }
}