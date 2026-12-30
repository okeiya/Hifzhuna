package com.hifzhuna.app.ui.screen.tajwid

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.hifzhuna.app.domain.model.TajwidRuleType
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TajwidListScreen(
    uiStateFlow: StateFlow<TajwidListUiState>,
    onBackClick: () -> Unit,
    onMaterialClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    TajwidListScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onMaterialClick = onMaterialClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajwidListScreenContent(
    uiState: TajwidListUiState,
    onBackClick: () -> Unit,
    onMaterialClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = remember(uiState.materials) {
        uiState.materials.groupBy { it.category }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Materi Tajwid",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (category, itemsInCategory) ->
                    item(key = "cat_$category") {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(
                        items = itemsInCategory,
                        key = { it.id }
                    ) { material ->
                        TajwidMaterialRowCard(
                            item = material,
                            onClick = { onMaterialClick(material.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TajwidMaterialRowCard(
    item: TajwidMaterialItem,
    onClick: () -> Unit
) {
    val tajwidColors = HifzhunaTheme.tajwidColors
    val indicatorColor = item.ruleType?.let { tajwidColors.colorFor(it) }
        ?: MaterialTheme.colorScheme.primary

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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HifzhunaTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = HifzhunaTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buka Materi",
                tint = HifzhunaTheme.colors.textSecondary
            )
        }
    }
}

@Preview(showBackground = true, name = "Daftar Materi Tajwid")
@Composable
private fun TajwidListPreview() {
    HifzhunaTheme(darkTheme = false) {
        TajwidListScreenContent(
            uiState = TajwidListUiState(
                materials = listOf(
                    TajwidMaterialItem(
                        id = 1,
                        category = "Kategori Contoh 1",
                        title = "Judul Materi Tajwid 1",
                        summary = "Ringkasan singkat materi tajwid contoh 1.",
                        explanation = "Penjelasan contoh materi tajwid.",
                        ruleType = TajwidRuleType.GHUNNAH,
                        exampleArabic = "Kata1 Kata2",
                        exampleHighlightStart = 0,
                        exampleHighlightEnd = 5,
                        exampleReference = "Referensi Contoh 1",
                        exampleNote = "Catatan contoh."
                    )
                )
            ),
            onBackClick = {},
            onMaterialClick = {}
        )
    }
}