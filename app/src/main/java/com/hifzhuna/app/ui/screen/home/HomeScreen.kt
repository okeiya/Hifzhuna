package com.hifzhuna.app.ui.screen.home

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.res.painterResource
import com.hifzhuna.app.R
import com.hifzhuna.app.core.designsystem.Teal50

@Composable
fun HomeScreen(
    uiStateFlow: StateFlow<HomeUiState>,
    onSelectProfile: (Long) -> Unit,
    onOpenAddProfileDialog: () -> Unit,
    onDismissAddProfileDialog: () -> Unit,
    onNewProfileNameChange: (String) -> Unit,
    onConfirmAddProfile: () -> Unit,
    onOpenEditProfileDialog: (HomeProfileItem) -> Unit,
    onDismissEditProfileDialog: () -> Unit,
    onEditProfileNameChange: (String) -> Unit,
    onConfirmEditProfile: () -> Unit,
    onOpenDeleteProfileDialog: (HomeProfileItem) -> Unit,
    onDismissDeleteProfileDialog: () -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    onNavigateToHafalan: () -> Unit,
    onNavigateToTargetDetail: (Long) -> Unit,
    onNavigateToMushaf: () -> Unit,
    onOpenMushafAyah: (surahId: Int, ayahNumber: Int) -> Unit,
    onRemoveBookmark: (ayahId: Int) -> Unit,
    onNavigateToTajwid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    HomeScreenContent(
        uiState = uiState,
        onSelectProfile = onSelectProfile,
        onOpenAddProfileDialog = onOpenAddProfileDialog,
        onDismissAddProfileDialog = onDismissAddProfileDialog,
        onNewProfileNameChange = onNewProfileNameChange,
        onConfirmAddProfile = onConfirmAddProfile,
        onOpenEditProfileDialog = onOpenEditProfileDialog,
        onDismissEditProfileDialog = onDismissEditProfileDialog,
        onEditProfileNameChange = onEditProfileNameChange,
        onConfirmEditProfile = onConfirmEditProfile,
        onOpenDeleteProfileDialog = onOpenDeleteProfileDialog,
        onDismissDeleteProfileDialog = onDismissDeleteProfileDialog,
        onConfirmDeleteProfile = onConfirmDeleteProfile,
        onNavigateToHafalan = onNavigateToHafalan,
        onNavigateToTargetDetail = onNavigateToTargetDetail,
        onNavigateToMushaf = onNavigateToMushaf,
        onOpenMushafAyah = onOpenMushafAyah,
        onRemoveBookmark = onRemoveBookmark,
        onNavigateToTajwid = onNavigateToTajwid,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onSelectProfile: (Long) -> Unit,
    onOpenAddProfileDialog: () -> Unit,
    onDismissAddProfileDialog: () -> Unit,
    onNewProfileNameChange: (String) -> Unit,
    onConfirmAddProfile: () -> Unit,
    onOpenEditProfileDialog: (HomeProfileItem) -> Unit,
    onDismissEditProfileDialog: () -> Unit,
    onEditProfileNameChange: (String) -> Unit,
    onConfirmEditProfile: () -> Unit,
    onOpenDeleteProfileDialog: (HomeProfileItem) -> Unit,
    onDismissDeleteProfileDialog: () -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    onNavigateToHafalan: () -> Unit,
    onNavigateToTargetDetail: (Long) -> Unit,
    onNavigateToMushaf: () -> Unit,
    onOpenMushafAyah: (surahId: Int, ayahNumber: Int) -> Unit,
    onRemoveBookmark: (ayahId: Int) -> Unit,
    onNavigateToTajwid: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.isLoading) {
            item(key = "loading_bar") {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item(key = "app_header_card") {
            AppIdentityCard()
        }

        item(key = "profiles_card") {
            ProfilesGridCard(
                profiles = uiState.profiles,
                onSelectProfile = onSelectProfile,
                onOpenAddProfileDialog = onOpenAddProfileDialog,
                onEditProfileClick = onOpenEditProfileDialog,
                onDeleteProfileClick = onOpenDeleteProfileDialog
            )
        }

        item(key = "target_summary_card") {
            TargetSummaryCard(
                activeProfileName = uiState.activeProfileName,
                summary = uiState.targetSummary,
                onNavigateToHafalan = onNavigateToHafalan,
                onNavigateToTargetDetail = onNavigateToTargetDetail
            )
        }

        item(key = "last_read_card") {
            LastReadCard(
                lastRead = uiState.lastRead,
                onOpenMushafAyah = onOpenMushafAyah,
                onNavigateToMushaf = onNavigateToMushaf
            )
        }

        if (uiState.bookmarks.isNotEmpty()) {
            item(key = "bookmarks_card") {
                BookmarksCard(
                    bookmarks = uiState.bookmarks,
                    onOpenMushafAyah = onOpenMushafAyah,
                    onRemoveBookmark = onRemoveBookmark
                )
            }
        }

        item(key = "tajwid_access_card") {
            TajwidAccessCard(onNavigateToTajwid = onNavigateToTajwid)
        }
    }

    if (uiState.isAddProfileDialogVisible) {
        ProfileNameDialog(
            title = "Tambah Profil Baru",
            description = "Penanda bacaan, target hafalan, dan preferensi tampilan akan dipisahkan untuk setiap profil.",
            nameInput = uiState.newProfileNameInput,
            errorMessage = uiState.addProfileError,
            onNameChange = onNewProfileNameChange,
            onDismiss = onDismissAddProfileDialog,
            onConfirm = onConfirmAddProfile
        )
    }

    uiState.editingProfile?.let {
        ProfileNameDialog(
            title = "Ubah Nama Profil",
            description = "Masukkan nama baru untuk profil ini.",
            nameInput = uiState.editProfileNameInput,
            errorMessage = uiState.editProfileError,
            onNameChange = onEditProfileNameChange,
            onDismiss = onDismissEditProfileDialog,
            onConfirm = onConfirmEditProfile
        )
    }

    uiState.deletingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = onDismissDeleteProfileDialog,
            containerColor = HifzhunaTheme.colors.cardBackground,
            title = {
                Text(
                    text = "Hapus Profil?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Profil \"${target.name}\" beserta bacaan terakhir, penanda ayat, dan target hafalannya akan dihapus permanen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDeleteProfile,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteProfileDialog) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun MinimalCard(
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
private fun AppIdentityCard() {
    MinimalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Teal50,
                border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_hifzhuna_logo),
                        contentDescription = "Logo Hifzhuna",
                        modifier = Modifier.requiredSize(66.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hifzhuna",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Mushaf offline dengan penanda tajwid, target hafalan terstruktur, dan rekaman setoran per profil.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ProfilesGridCard(
    profiles: List<HomeProfileItem>,
    onSelectProfile: (Long) -> Unit,
    onOpenAddProfileDialog: () -> Unit,
    onEditProfileClick: (HomeProfileItem) -> Unit,
    onDeleteProfileClick: (HomeProfileItem) -> Unit
) {
    val canDelete = profiles.size > 1
    val rows = profiles.chunked(2)

    MinimalCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil Pembaca",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                TextButton(
                    onClick = onOpenAddProfileDialog,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Profil",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tambah Profil",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (profiles.isEmpty()) {
                Text(
                    text = "Belum ada profil tersimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowProfiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowProfiles.forEach { profile ->
                                ProfileGridTile(
                                    profile = profile,
                                    canDelete = canDelete,
                                    onSelect = { onSelectProfile(profile.id) },
                                    onEdit = { onEditProfileClick(profile) },
                                    onDelete = { onDeleteProfileClick(profile) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowProfiles.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProfileGridTile(
    profile: HomeProfileItem,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val containerColor = if (profile.isActive) {
        HifzhunaTheme.colors.highlightSurface
    } else {
        MaterialTheme.colorScheme.background
    }
    val borderColor = if (profile.isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        HifzhunaTheme.colors.cardBorder
    }
    val avatarColor = parseColorOrFallback(
        hex = profile.avatarColorHex,
        fallback = MaterialTheme.colorScheme.primary
    )
    val initial = profile.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    onClick = onSelect,
                    onLongClick = { menuExpanded = true },
                    onLongClickLabel = "Opsi profil"
                ),
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    if (profile.isActive) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Profil Aktif",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (profile.isActive) FontWeight.SemiBold else FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (profile.isActive) "Aktif" else "Ketuk pilih • Tahan opsi",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (profile.isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            HifzhunaTheme.colors.textSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = HifzhunaTheme.colors.cardBackground
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Ubah Nama",
                        color = HifzhunaTheme.colors.textPrimary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = HifzhunaTheme.colors.textPrimary
                    )
                },
                onClick = {
                    menuExpanded = false
                    onEdit()
                }
            )

            if (canDelete) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Hapus Profil",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun TargetSummaryCard(
    activeProfileName: String,
    summary: HomeTargetSummary,
    onNavigateToHafalan: () -> Unit,
    onNavigateToTargetDetail: (Long) -> Unit
) {
    MinimalCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ringkasan Target Hafalan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                    if (activeProfileName.isNotBlank()) {
                        Text(
                            text = "Profil: $activeProfileName",
                            style = MaterialTheme.typography.labelSmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                }
                TextButton(
                    onClick = onNavigateToHafalan,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Kelola",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (summary.totalTargets == 0) {
                Text(
                    text = "Belum ada target hafalan untuk profil ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onNavigateToHafalan,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Buat Target Hafalan",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusMetricBox(
                        label = "Belum Dicek",
                        count = summary.belumDicekCount,
                        accentColor = HifzhunaTheme.colors.statusBelumDicek,
                        modifier = Modifier.weight(1f)
                    )
                    StatusMetricBox(
                        label = "Ulangi",
                        count = summary.ulangiCount,
                        accentColor = HifzhunaTheme.colors.statusUlangi,
                        modifier = Modifier.weight(1f)
                    )
                    StatusMetricBox(
                        label = "Muroja'ah",
                        count = summary.murojaahCount,
                        accentColor = HifzhunaTheme.colors.statusMurojaah,
                        modifier = Modifier.weight(1f)
                    )
                    StatusMetricBox(
                        label = "Lulus",
                        count = summary.lulusCount,
                        accentColor = HifzhunaTheme.colors.statusLulus,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Target: ${summary.totalTargets}",
                        style = MaterialTheme.typography.labelMedium,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                    summary.averageScore?.let { avg ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Rata-rata Skor: $avg",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                summary.highlightedTarget?.let { target ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigateToTargetDetail(target.targetId) },
                        shape = RoundedCornerShape(10.dp),
                        color = HifzhunaTheme.colors.highlightSurface,
                        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = target.surahName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HifzhunaTheme.colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Ayat ${target.startAyah} - ${target.endAyah} • ${statusLabel(target.status)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HifzhunaTheme.colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Lihat Detail Target",
                                tint = HifzhunaTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusMetricBox(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HifzhunaTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LastReadCard(
    lastRead: HomeLastReadItem?,
    onOpenMushafAyah: (surahId: Int, ayahNumber: Int) -> Unit,
    onNavigateToMushaf: () -> Unit
) {
    MinimalCard(
        onClick = if (lastRead != null) {
            { onOpenMushafAyah(lastRead.surahId, lastRead.ayahNumber) }
        } else {
            onNavigateToMushaf
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Bacaan Terakhir",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bacaan Terakhir",
                    style = MaterialTheme.typography.labelMedium,
                    color = HifzhunaTheme.colors.textSecondary
                )
                if (lastRead != null) {
                    Text(
                        text = "${lastRead.surahName} • Ayat ke-${lastRead.ayahNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = HifzhunaTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (lastRead.updatedAtLabel.isNotBlank()) {
                        Text(
                            text = lastRead.updatedAtLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                } else {
                    Text(
                        text = "Belum ada bacaan terakhir",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buka Bacaan",
                tint = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Composable
private fun BookmarksCard(
    bookmarks: List<HomeBookmarkItem>,
    onOpenMushafAyah: (surahId: Int, ayahNumber: Int) -> Unit,
    onRemoveBookmark: (ayahId: Int) -> Unit
) {
    MinimalCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Penanda Bacaan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HifzhunaTheme.colors.textPrimary
                    )
                }
                Text(
                    text = "${bookmarks.size} ayat",
                    style = MaterialTheme.typography.labelSmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            bookmarks.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenMushafAyah(item.surahId, item.ayahNumber) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.surahName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Ayat ke-${item.ayahNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onRemoveBookmark(item.ayahId) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Penanda",
                                tint = HifzhunaTheme.colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Lompat ke Ayat",
                            tint = HifzhunaTheme.colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (index < bookmarks.lastIndex) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = HifzhunaTheme.colors.cardBorder
                    )
                }
            }
        }
    }
}

@Composable
private fun TajwidAccessCard(
    onNavigateToTajwid: () -> Unit
) {
    MinimalCard(onClick = onNavigateToTajwid) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = "Materi Tajwid",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Materi Tajwid",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Text(
                    text = "Pelajari hukum bacaan dan panduan warna tajwid offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buka Materi Tajwid",
                tint = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Composable
private fun ProfileNameDialog(
    title: String,
    description: String,
    nameInput: String,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HifzhunaTheme.colors.cardBackground,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HifzhunaTheme.colors.textPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = onNameChange,
                    label = { Text("Nama Profil") },
                    placeholder = { Text("Contoh: Profil Kedua") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg ->
                        { Text(text = msg) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = nameInput.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun statusLabel(status: HafalanStatus): String = when (status) {
    HafalanStatus.BELUM_DICEK -> "Belum dicek"
    HafalanStatus.ULANGI -> "Ulangi"
    HafalanStatus.MUROJAAH -> "Muroja'ah"
    HafalanStatus.LULUS -> "Lulus"
}

private fun parseColorOrFallback(hex: String, fallback: Color): Color {
    val cleaned = hex.trim().removePrefix("#")
    return try {
        when (cleaned.length) {
            6 -> Color(0xFF000000 or cleaned.toLong(16))
            8 -> Color(cleaned.toLong(16))
            else -> fallback
        }
    } catch (_: NumberFormatException) {
        fallback
    }
}

@Preview(showBackground = true, name = "Home Grid Profil Normal")
@Composable
private fun HomeScreenNormalPreview() {
    HifzhunaTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = HomeUiState(
                profiles = listOf(
                    HomeProfileItem(1L, "Profil Utama", "#0D9488", true),
                    HomeProfileItem(2L, "Profil Kedua", "#475569", false),
                    HomeProfileItem(3L, "Profil Ketiga", "#0284C7", false)
                ),
                activeProfileName = "Profil Utama",
                targetSummary = HomeTargetSummary(
                    totalTargets = 4,
                    belumDicekCount = 1,
                    ulangiCount = 1,
                    murojaahCount = 1,
                    lulusCount = 1,
                    averageScore = 84,
                    highlightedTarget = HomeActiveTargetPreview(
                        targetId = 10L,
                        surahName = "Surah Contoh 1",
                        startAyah = 1,
                        endAyah = 7,
                        status = HafalanStatus.MUROJAAH
                    )
                ),
                lastRead = HomeLastReadItem(
                    surahId = 1,
                    surahName = "Surah Contoh 1",
                    ayahNumber = 3,
                    updatedAtLabel = "Hari ini"
                ),
                bookmarks = listOf(
                    HomeBookmarkItem(1L, 1, 5, "Surah Contoh 1", 5),
                    HomeBookmarkItem(2L, 2, 12, "Surah Contoh 2", 12)
                )
            ),
            onSelectProfile = {},
            onOpenAddProfileDialog = {},
            onDismissAddProfileDialog = {},
            onNewProfileNameChange = {},
            onConfirmAddProfile = {},
            onOpenEditProfileDialog = {},
            onDismissEditProfileDialog = {},
            onEditProfileNameChange = {},
            onConfirmEditProfile = {},
            onOpenDeleteProfileDialog = {},
            onDismissDeleteProfileDialog = {},
            onConfirmDeleteProfile = {},
            onNavigateToHafalan = {},
            onNavigateToTargetDetail = {},
            onNavigateToMushaf = {},
            onOpenMushafAyah = { _, _ -> },
            onRemoveBookmark = {},
            onNavigateToTajwid = {}
        )
    }
}