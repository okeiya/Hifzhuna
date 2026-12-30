package com.hifzhuna.app.data.remote.audio

import com.hifzhuna.app.data.local.storage.LocalMediaStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MurottalDownloader @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val localMediaStorage: LocalMediaStorage
) {
    companion object {
        private const val AUDIO_BASE_URL = "https://everyayah.com/data/Husary_128kbps"
        private const val BUFFER_SIZE = 32 * 1024
    }

    fun buildAyahRemoteUrl(surahId: Int, ayahNumber: Int): String {
        val surahCode = String.format(Locale.US, "%03d", surahId)
        val ayahCode = String.format(Locale.US, "%03d", ayahNumber)
        return "$AUDIO_BASE_URL/$surahCode$ayahCode.mp3"
    }

    /**
     * Mengunduh file audio satu ayat ke /audio/{surah}/{ayah}.mp3 melalui file sementara .part.
     * Mendukung resume otomatis jika file .part sudah ada sebelumnya.
     */
    suspend fun downloadAyah(surahId: Int, ayahNumber: Int): Long = withContext(Dispatchers.IO) {
        val finalFile = localMediaStorage.getAyahAudioFile(surahId, ayahNumber)
        if (finalFile.exists() && finalFile.length() > 0L) {
            return@withContext finalFile.length()
        }

        val partFile = localMediaStorage.getAyahTempPartFile(surahId, ayahNumber)
        val existingBytes = if (partFile.exists()) partFile.length() else 0L

        val requestBuilder = Request.Builder()
            .url(buildAyahRemoteUrl(surahId, ayahNumber))
        if (existingBytes > 0L) {
            requestBuilder.addHeader("Range", "bytes=$existingBytes-")
        }

        okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
            if (!response.isSuccessful && response.code != 206) {
                throw IOException("Gagal mengunduh audio ($surahId:$ayahNumber), HTTP ${response.code}")
            }

            val body = response.body ?: throw IOException("Response body kosong untuk $surahId:$ayahNumber")
            val isAppend = response.code == 206 && existingBytes > 0L
            if (!isAppend && partFile.exists()) {
                partFile.delete()
            }

            body.byteStream().use { input ->
                FileOutputStream(partFile, isAppend).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
        }

        if (partFile.length() <= 0L) {
            partFile.delete()
            throw IOException("File unduhan kosong untuk $surahId:$ayahNumber")
        }

        if (finalFile.exists()) {
            finalFile.delete()
        }
        if (!partFile.renameTo(finalFile)) {
            partFile.copyTo(finalFile, overwrite = true)
            partFile.delete()
        }
        finalFile.length()
    }
}