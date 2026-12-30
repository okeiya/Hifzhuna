package com.hifzhuna.app.ui.screen.tajwid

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.core.designsystem.rememberQuranFontPack
import com.hifzhuna.app.domain.model.TajwidRuleType
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TajwidDetailScreen(
    uiStateFlow: StateFlow<TajwidDetailUiState>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by uiStateFlow.collectAsStateWithLifecycle()

    TajwidDetailScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajwidDetailScreenContent(
    uiState: TajwidDetailUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val naskhiFontFamily = rememberQuranFontPack().mushafFontFamily

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.material?.title ?: "Detail Tajwid",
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

            uiState.material?.let { item ->
                val highlightColor = item.ruleType?.let { HifzhunaTheme.tajwidColors.colorFor(it) }
                    ?: MaterialTheme.colorScheme.primary

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "explanation_card") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = HifzhunaTheme.colors.cardBackground
                            ),
                            border = BorderStroke(1.dp, HifzhunaTheme.colors.cardBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(highlightColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = highlightColor
                                    )
                                }

                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HifzhunaTheme.colors.textPrimary
                                )

                                HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)

                                Text(
                                    text = item.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp,
                                    color = HifzhunaTheme.colors.textPrimary
                                )
                            }
                        }
                    }

                    item(key = "example_card") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = HifzhunaTheme.colors.cardBackground
                            ),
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Contoh Penerapan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HifzhunaTheme.colors.textPrimary
                                    )
                                    if (item.exampleReference.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = item.exampleReference,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                val exampleAnnotated = remember(item, highlightColor) {
                                    buildAnnotatedString {
                                        append(item.exampleArabic)
                                        val s = item.exampleHighlightStart.coerceIn(0, item.exampleArabic.length)
                                        val e = item.exampleHighlightEnd.coerceIn(s, item.exampleArabic.length)
                                        if (s < e) {
                                            addStyle(
                                                style = SpanStyle(color = highlightColor),
                                                start = s,
                                                end = e
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = HifzhunaTheme.colors.highlightSurface
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = exampleAnnotated,
                                            fontFamily = naskhiFontFamily,
                                            fontSize = 28.sp,
                                            lineHeight = 46.sp,
                                            textAlign = TextAlign.Center,
                                            color = HifzhunaTheme.colors.textPrimary,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp, horizontal = 12.dp)
                                        )
                                    }
                                }

                                if (item.exampleNote.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.exampleNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HifzhunaTheme.colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Detail Tajwid")
@Composable
private fun TajwidDetailPreview() {
    HifzhunaTheme(darkTheme = false) {
        TajwidDetailScreenContent(
            uiState = TajwidDetailUiState(
                material = TajwidMaterialItem(
                    id = 1,
                    category = "Kategori Contoh 1",
                    title = "Judul Materi Tajwid 1",
                    summary = "Ringkasan contoh.",
                    explanation = "Penjelasan lengkap kaidah tajwid contoh yang dimuat secara offline dari database lokal.",
                    ruleType = TajwidRuleType.QALQALAH,
                    exampleArabic = "Kata1 Kata2",
                    exampleHighlightStart = 0,
                    exampleHighlightEnd = 5,
                    exampleReference = "Referensi Contoh 1",
                    exampleNote = "Penjelasan huruf yang diwarnai pada contoh di atas."
                )
            ),
            onBackClick = {}
        )
    }
}