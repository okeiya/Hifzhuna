package com.hifzhuna.app.ui.screen.hafalan

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

@Composable
fun TambahTargetScreen(
    uiStateFlow: StateFlow<TambahTargetUiState>,
    onBackClick: () -> Unit,
    onSelectSurah: (TargetSurahOption) -> Unit,
    onStartAyahChange: (String) -> Unit,
    onEndAyahChange: (String) -> Unit,
    onDurationOptionSelect: (TargetDurationOption) -> Unit,
    onCustomDaysChange: (String) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onSaveTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    TambahTargetScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSelectSurah = onSelectSurah,
        onStartAyahChange = onStartAyahChange,
        onEndAyahChange = onEndAyahChange,
        onDurationOptionSelect = onDurationOptionSelect,
        onCustomDaysChange = onCustomDaysChange,
        onReminderEnabledChange = onReminderEnabledChange,
        onReminderTimeChange = onReminderTimeChange,
        onSaveTarget = onSaveTarget,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TambahTargetScreenContent(
    uiState: TambahTargetUiState,
    onBackClick: () -> Unit,
    onSelectSurah: (TargetSurahOption) -> Unit,
    onStartAyahChange: (String) -> Unit,
    onEndAyahChange: (String) -> Unit,
    onDurationOptionSelect: (TargetDurationOption) -> Unit,
    onCustomDaysChange: (String) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onSaveTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSurahPicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var permissionDeniedWarning by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedWarning = false
            onReminderEnabledChange(true)
        } else {
            permissionDeniedWarning = true
            onReminderEnabledChange(false)
        }
    }

    val canScheduleExact = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tambah Target Hafalan",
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
            // 1. Pilih Surat & Rentang Ayat
            item(key = "surah_range_section") {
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
                            text = "Surat & Rentang Ayat",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSurahPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Pilih Surat",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HifzhunaTheme.colors.textSecondary
                                    )
                                    Text(
                                        text = uiState.selectedSurah?.let {
                                            "${it.id}. ${it.nameLatin} (${it.ayahCount} ayat)"
                                        } ?: "Ketuk untuk memilih surat",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HifzhunaTheme.colors.textPrimary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = "Pilih Surat",
                                    tint = HifzhunaTheme.colors.textSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.startAyahInput,
                                onValueChange = onStartAyahChange,
                                label = { Text("Dari Ayat") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = uiState.endAyahInput,
                                onValueChange = onEndAyahChange,
                                label = { Text("Sampai Ayat") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Periode Target
            item(key = "period_section") {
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
                        Text(
                            text = "Periode Target",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TargetDurationOption.entries.forEach { option ->
                                val isSelected = uiState.selectedDurationOption == option
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onDurationOptionSelect(option) },
                                    label = { Text(option.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }

                        if (uiState.selectedDurationOption == TargetDurationOption.CUSTOM) {
                            OutlinedTextField(
                                value = uiState.customDaysInput,
                                onValueChange = onCustomDaysChange,
                                label = { Text("Jumlah Hari Target") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 3. Pengingat Notifikasi Harian
            item(key = "reminder_section") {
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Pengingat Hafalan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HifzhunaTheme.colors.textPrimary
                                    )
                                    Text(
                                        text = "Kirim notifikasi harian sesuai jam pilihan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HifzhunaTheme.colors.textSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.reminderEnabled,
                                onCheckedChange = { checked ->
                                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            onReminderEnabledChange(true)
                                        } else {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        }
                                    } else {
                                        onReminderEnabledChange(checked)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        if (permissionDeniedWarning) {
                            Text(
                                text = "Izin notifikasi ditolak. Aktifkan izin notifikasi di pengaturan perangkat agar pengingat dapat tampil.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (uiState.reminderEnabled) {
                            val formattedTime = String.format(
                                Locale.US,
                                "%02d:%02d",
                                uiState.reminderHour,
                                uiState.reminderMinute
                            )
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Jam Pengingat: $formattedTime")
                            }

                            if (!canScheduleExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        runCatching { context.startActivity(intent) }
                                    }
                                ) {
                                    Text(
                                        text = "Alarm berjalan dengan mode hemat daya (ketuk untuk izin alarm tepat waktu)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!uiState.validationError.isNullOrBlank()) {
                item(key = "validation_error") {
                    Text(
                        text = uiState.validationError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item(key = "save_button") {
                Button(
                    onClick = onSaveTarget,
                    enabled = !uiState.isSubmitting && uiState.selectedSurah != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Menyimpan..." else "Simpan Target Hafalan",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showSurahPicker) {
        SurahPickerDialog(
            surahs = uiState.surahOptions,
            onSelect = {
                onSelectSurah(it)
                showSurahPicker = false
            },
            onDismiss = { showSurahPicker = false }
        )
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = uiState.reminderHour,
            initialMinute = uiState.reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Pilih Jam Pengingat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                TimePicker(state = timeState)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReminderTimeChange(timeState.hour, timeState.minute)
                        showTimePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun SurahPickerDialog(
    surahs: List<TargetSurahOption>,
    onSelect: (TargetSurahOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(surahs, query) {
        val q = query.trim()
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.nameLatin.contains(q, ignoreCase = true) || it.id.toString() == q
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HifzhunaTheme.colors.cardBackground,
        title = {
            Text(
                text = "Pilih Surat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari nama atau nomor surat...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    items(items = filtered, key = { it.id }) { surah ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(surah) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${surah.id}. ${surah.nameLatin}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = HifzhunaTheme.colors.textPrimary
                            )
                            Text(
                                text = "${surah.ayahCount} ayat",
                                style = MaterialTheme.typography.labelSmall,
                                color = HifzhunaTheme.colors.textSecondary
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Preview(showBackground = true, name = "Tambah Target")
@Composable
private fun TambahTargetPreview() {
    HifzhunaTheme(darkTheme = false) {
        TambahTargetScreenContent(
            uiState = TambahTargetUiState(
                surahOptions = listOf(
                    TargetSurahOption(1, "Surah Contoh 1", 7),
                    TargetSurahOption(2, "Surah Contoh 2", 286)
                ),
                selectedSurah = TargetSurahOption(1, "Surah Contoh 1", 7)
            ),
            onBackClick = {},
            onSelectSurah = {},
            onStartAyahChange = {},
            onEndAyahChange = {},
            onDurationOptionSelect = {},
            onCustomDaysChange = {},
            onReminderEnabledChange = {},
            onReminderTimeChange = { _, _ -> },
            onSaveTarget = {}
        )
    }
}