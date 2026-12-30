package com.hifzhuna.app.ui.screen.about

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutTanzilScreen(
    onBackClick: () -> Unit,
    appVersion: String = BuildConfig.VERSION_NAME,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tentang Aplikasi",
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
            item(key = "app_info") {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Hifzhuna",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HifzhunaTheme.colors.textPrimary
                                )
                                Text(
                                    text = "Versi $appVersion",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HifzhunaTheme.colors.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = HifzhunaTheme.colors.cardBorder)

                        Text(
                            text = "Aplikasi Al-Quran dan pendamping hafalan offline dengan dukungan multi-profil, pewarnaan hukum tajwid, mode latihan tahfidz/muroja'ah, perekaman setoran audio, dan pencadangan privat Google Drive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )
                    }
                }
            }

            item(key = "tanzil_attribution") {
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
                        Text(
                            text = "Atribusi Sumber Data Al-Quran",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HifzhunaTheme.colors.textPrimary
                        )

                        Text(
                            text = "Teks Al-Quran Uthmani, metadata surah/juz, serta terjemahan Bahasa Indonesia pada aplikasi Hifzhuna bersumber dari proyek resmi Tanzil (tanzil.net).",
                            style = MaterialTheme.typography.bodySmall,
                            color = HifzhunaTheme.colors.textPrimary
                        )

                        Text(
                            text = "Seluruh huruf, harakat, dan tanda baca teks Al-Quran dari Tanzil dipertahankan persis sebagaimana aslinya tanpa modifikasi. Penandaan warna tajwid diterapkan melalui pemetaan indeks karakter terpisah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HifzhunaTheme.colors.textSecondary
                        )

                        Text(
                            text = "Lisensi teks Tanzil: Creative Commons Attribution 3.0 (CC BY 3.0).",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://tanzil.net")
                                )
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kunjungi tanzil.net")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Tentang Aplikasi")
@Composable
private fun AboutTanzilPreview() {
    HifzhunaTheme(darkTheme = false) {
        AboutTanzilScreen(onBackClick = {})
    }
}