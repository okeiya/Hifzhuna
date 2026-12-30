package com.hifzhuna.app.data.local.storage

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalMediaStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val audioRootDir: File
        get() = File(context.filesDir, "audio").apply { mkdirs() }

    fun getAyahAudioFile(surahId: Int, ayahNumber: Int): File {
        val surahDir = File(audioRootDir, surahId.toString()).apply { mkdirs() }
        return File(surahDir, "$ayahNumber.mp3")
    }

    fun getAyahTempPartFile(surahId: Int, ayahNumber: Int): File {
        val surahDir = File(audioRootDir, surahId.toString()).apply { mkdirs() }
        return File(surahDir, "$ayahNumber.mp3.part")
    }

    fun isAyahAudioReady(surahId: Int, ayahNumber: Int): Boolean {
        val file = getAyahAudioFile(surahId, ayahNumber)
        return file.exists() && file.isFile && file.length() > 0L
    }

    fun deleteSurahAudioFiles(surahId: Int): Boolean {
        val surahDir = File(audioRootDir, surahId.toString())
        return if (surahDir.exists()) surahDir.deleteRecursively() else true
    }

    fun deleteAllAudioFiles(): Boolean {
        val root = File(context.filesDir, "audio")
        return if (root.exists()) root.deleteRecursively() else true
    }

    fun calculateTotalDownloadedBytes(): Long {
        val root = File(context.filesDir, "audio")
        if (!root.exists()) return 0L
        return root.walkTopDown()
            .filter { it.isFile && it.extension == "mp3" }
            .sumOf { it.length() }
    }
}