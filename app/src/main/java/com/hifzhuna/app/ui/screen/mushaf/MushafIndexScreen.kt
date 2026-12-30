package com.hifzhuna.app.ui.screen.mushaf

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.domain.model.RevelationType
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MushafIndexScreen(
    uiStateFlow: StateFlow<MushafIndexUiState>,
    onTabSelected: (MushafIndexTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSurahClick: (surahId: Int) -> Unit,
    onJuzClick: (startSurahId: Int, startAyahNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    MushafIndexScreenContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onSearchQueryChange = onSearchQueryChange,
        onSurahClick = onSurahClick,
        onJuzClick = onJuzClick,
        modifier = modifier
    )
}

@Composable
fun MushafIndexScreenContent(
    uiState: MushafIndexUiState,
    onTabSelected: (MushafIndexTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSurahClick: (surahId: Int) -> Unit,
    onJuzClick: (startSurahId: Int, startAyahNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredSurahs = remember(uiState.surahs, uiState.searchQuery) {
        uiState.filteredSurahs
    }
    val filteredJuzs = remember(uiState.juzs, uiState.searchQuery) {
        uiState.filteredJuzs
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Mushaf Al-Quran",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HifzhunaTheme.colors.textPrimary
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                MushafIndexTab.entries.forEachIndexed { index, tab ->
                    val isSelected = uiState.selectedTab == tab
                    SegmentedButton(
                        selected = isSelected,
                        onClick = { onTabSelected(tab) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MushafIndexTab.entries.size
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.primary,
                            activeBorderColor = MaterialTheme.colorScheme.primary,
                            inactiveContainerColor = HifzhunaTheme.colors.cardBackground,
                            inactiveContentColor = HifzhunaTheme.colors.textSecondary,
                            inactiveBorderColor = HifzhunaTheme.colors.cardBorder
                        )
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = {
                    val hint = if (uiState.selectedTab == MushafIndexTab.SURAH) {
                        "Cari nama atau nomor surah..."
                    } else {
                        "Cari nomor juz atau nama surah..."
                    }
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HifzhunaTheme.colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = HifzhunaTheme.colors.textSecondary
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus Pencarian",
                                tint = HifzhunaTheme.colors.textSecondary
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = HifzhunaTheme.colors.cardBackground,
                    unfocusedContainerColor = HifzhunaTheme.colors.cardBackground,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = HifzhunaTheme.colors.cardBorder,
                    focusedTextColor = HifzhunaTheme.colors.textPrimary,
                    unfocusedTextColor = HifzhunaTheme.colors.textPrimary
                )
            )
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }

        when (uiState.selectedTab) {
            MushafIndexTab.SURAH -> {
                if (filteredSurahs.isEmpty() && !uiState.isLoading) {
                    EmptyIndexState(
                        message = if (uiState.searchQuery.isBlank()) {
                            "Daftar surah belum tersedia."
                        } else {
                            "Surah tidak ditemukan untuk kata kunci \"${uiState.searchQuery}\"."
                        }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredSurahs,
                            key = { it.id }
                        ) { surah ->
                            SurahIndexRowCard(
                                surah = surah,
                                onClick = { onSurahClick(surah.id) }
                            )
                        }
                    }
                }
            }

            MushafIndexTab.JUZ -> {
                if (filteredJuzs.isEmpty() && !uiState.isLoading) {
                    EmptyIndexState(
                        message = if (uiState.searchQuery.isBlank()) {
                            "Daftar juz belum tersedia."
                        } else {
                            "Juz tidak ditemukan untuk kata kunci \"${uiState.searchQuery}\"."
                        }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredJuzs,
                            key = { it.juzNumber }
                        ) { juz ->
                            JuzIndexRowCard(
                                juz = juz,
                                onClick = {
                                    onJuzClick(juz.startSurahId, juz.startAyahNumber)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahIndexRowCard(
    surah: SurahItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = HifzhunaTheme.colors.cardBackground
        ),
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberBadge(number = surah.id)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.nameLatin,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${surah.nameIndonesian} • ${revelationLabel(surah.revelationType)} • ${surah.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (surah.nameArabic.isNotBlank()) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = surah.nameArabic,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka Surah",
                    tint = HifzhunaTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun JuzIndexRowCard(
    juz: JuzItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = HifzhunaTheme.colors.cardBackground
        ),
        border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberBadge(number = juz.juzNumber)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Juz ${juz.juzNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                val rangeText = juz.surahRangeLabel.ifBlank {
                    "Mulai ${juz.startSurahName} Ayat ${juz.startAyahNumber}"
                }
                Text(
                    text = "$rangeText • ${juz.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buka Juz",
                tint = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Composable
private fun NumberBadge(number: Int) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EmptyIndexState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = HifzhunaTheme.colors.textSecondary
        )
    }
}

private fun revelationLabel(type: RevelationType): String = when (type) {
    RevelationType.MAKKIYAH -> "Makkiyah"
    RevelationType.MADANIYAH -> "Madaniyah"
}

@Preview(showBackground = true, name = "Mushaf Index Tab Surah")
@Composable
private fun MushafIndexSurahPreview() {
    HifzhunaTheme(darkTheme = false) {
        MushafIndexScreenContent(
            uiState = MushafIndexUiState(
                selectedTab = MushafIndexTab.SURAH,
                surahs = listOf(
                    SurahItem(1, "Surah Contoh 1", "", "Arti Contoh 1", RevelationType.MAKKIYAH, 7),
                    SurahItem(2, "Surah Contoh 2", "", "Arti Contoh 2", RevelationType.MADANIYAH, 286),
                    SurahItem(3, "Surah Contoh 3", "", "Arti Contoh 3", RevelationType.MADANIYAH, 200)
                )
            ),
            onTabSelected = {},
            onSearchQueryChange = {},
            onSurahClick = {},
            onJuzClick = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Mushaf Index Dark Tab Juz")
@Composable
private fun MushafIndexJuzDarkPreview() {
    HifzhunaTheme(darkTheme = true) {
        MushafIndexScreenContent(
            uiState = MushafIndexUiState(
                selectedTab = MushafIndexTab.JUZ,
                juzs = listOf(
                    JuzItem(1, 1, 1, "Surah Contoh 1", "Surah Contoh 1 - Surah Contoh 2", 148),
                    JuzItem(2, 2, 142, "Surah Contoh 2", "Surah Contoh 2 (Ayat 142 - 252)", 111),
                    JuzItem(3, 2, 253, "Surah Contoh 2", "Surah Contoh 2 - Surah Contoh 3", 126)
                )
            ),
            onTabSelected = {},
            onSearchQueryChange = {},
            onSurahClick = {},
            onJuzClick = { _, _ -> }
        )
    }
}