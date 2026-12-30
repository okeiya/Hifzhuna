package com.hifzhuna.app.data.local.backup

import android.content.Context
import androidx.room.withTransaction
import com.hifzhuna.app.data.local.db.AppDatabase
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.entity.BookmarkEntity
import com.hifzhuna.app.data.local.db.entity.HafalanSubmissionEntity
import com.hifzhuna.app.data.local.db.entity.HafalanTargetEntity
import com.hifzhuna.app.data.local.db.entity.LastReadEntity
import com.hifzhuna.app.data.local.db.entity.ProfileEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HifzhunaLocalBackupStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val profileDao: ProfileDao,
    private val hafalanDao: HafalanDao
) {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val recordingsRootDir: File
        get() = File(context.filesDir, "recordings").apply { mkdirs() }

    suspend fun exportSnapshotJson(): String = withContext(Dispatchers.IO) {
        val snapshot = database.withTransaction {
            val profiles = profileDao.getAllProfilesSnapshot().map {
                BackupProfile(
                    id = it.id,
                    name = it.name,
                    avatarColorHex = it.avatarColorHex,
                    isActive = it.isActive,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
            val preferences = profileDao.getAllPreferencesSnapshot().map {
                BackupProfilePreference(
                    profileId = it.profileId,
                    isDarkMode = it.isDarkMode,
                    showTranslation = it.showTranslation,
                    arabicFontSizeSp = it.arabicFontSizeSp,
                    translationFontSizeSp = it.translationFontSizeSp,
                    lastMushafMode = it.lastMushafMode
                )
            }
            val lastReads = profileDao.getAllLastReadsSnapshot().map {
                BackupLastRead(
                    profileId = it.profileId,
                    surahId = it.surahId,
                    ayahId = it.ayahId,
                    ayahNumber = it.ayahNumber,
                    updatedAt = it.updatedAt
                )
            }
            val bookmarks = profileDao.getAllBookmarksSnapshot().map {
                BackupBookmark(
                    id = it.id,
                    profileId = it.profileId,
                    surahId = it.surahId,
                    ayahId = it.ayahId,
                    ayahNumber = it.ayahNumber,
                    createdAt = it.createdAt
                )
            }
            val targets = hafalanDao.getAllTargetsSnapshot().map {
                BackupHafalanTarget(
                    id = it.id,
                    profileId = it.profileId,
                    surahId = it.surahId,
                    startAyah = it.startAyah,
                    endAyah = it.endAyah,
                    durationDays = it.durationDays,
                    startEpochDay = it.startEpochDay,
                    targetEndEpochDay = it.targetEndEpochDay,
                    status = it.status,
                    lastScore = it.lastScore,
                    reminderEnabled = it.reminderEnabled,
                    reminderHour = it.reminderHour,
                    reminderMinute = it.reminderMinute,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
            val submissions = hafalanDao.getAllSubmissionsSnapshot().map {
                BackupHafalanSubmission(
                    id = it.id,
                    targetId = it.targetId,
                    profileId = it.profileId,
                    audioRelativePath = it.audioRelativePath,
                    audioDurationMs = it.audioDurationMs,
                    fluencyScore = it.fluencyScore,
                    accuracyScore = it.accuracyScore,
                    maddScore = it.maddScore,
                    tajwidScore = it.tajwidScore,
                    totalScore = it.totalScore,
                    resultStatus = it.resultStatus,
                    notes = it.notes,
                    submittedAt = it.submittedAt
                )
            }

            HifzhunaBackupSnapshot(
                schemaVersion = HifzhunaBackupSnapshot.CURRENT_SCHEMA_VERSION,
                exportedAtMillis = System.currentTimeMillis(),
                profiles = profiles,
                preferences = preferences,
                lastReads = lastReads,
                bookmarks = bookmarks,
                hafalanTargets = targets,
                hafalanSubmissions = submissions,
                recordingFiles = listRecordingFiles()
            )
        }
        json.encodeToString(snapshot)
    }

    suspend fun importSnapshotJson(rawJson: String): HifzhunaBackupSnapshot =
        withContext(Dispatchers.IO) {
            val snapshot = json.decodeFromString<HifzhunaBackupSnapshot>(rawJson)
            require(snapshot.schemaVersion in 1..HifzhunaBackupSnapshot.CURRENT_SCHEMA_VERSION) {
                "Versi skema cadangan tidak didukung: ${snapshot.schemaVersion}"
            }
            require(snapshot.profiles.isNotEmpty()) {
                "Cadangan tidak memiliki data profil."
            }

            val hasActive = snapshot.profiles.any { it.isActive }
            val normalizedProfiles = snapshot.profiles.mapIndexed { index, p ->
                ProfileEntity(
                    id = p.id,
                    name = p.name,
                    avatarColorHex = p.avatarColorHex,
                    isActive = if (hasActive) p.isActive else index == 0,
                    createdAt = p.createdAt,
                    updatedAt = p.updatedAt
                )
            }

            database.withTransaction {
                // Hapus profil lama agar ForeignKey CASCADE membersihkan tabel turunan user secara aman
                profileDao.deleteAllProfiles()

                profileDao.insertProfiles(normalizedProfiles)
                profileDao.insertPreferences(
                    snapshot.preferences.map {
                        ProfilePreferenceEntity(
                            profileId = it.profileId,
                            isDarkMode = it.isDarkMode,
                            showTranslation = it.showTranslation,
                            arabicFontSizeSp = it.arabicFontSizeSp,
                            translationFontSizeSp = it.translationFontSizeSp,
                            lastMushafMode = it.lastMushafMode
                        )
                    }
                )
                profileDao.insertLastReads(
                    snapshot.lastReads.map {
                        LastReadEntity(
                            profileId = it.profileId,
                            surahId = it.surahId,
                            ayahId = it.ayahId,
                            ayahNumber = it.ayahNumber,
                            updatedAt = it.updatedAt
                        )
                    }
                )
                profileDao.insertBookmarks(
                    snapshot.bookmarks.map {
                        BookmarkEntity(
                            id = it.id,
                            profileId = it.profileId,
                            surahId = it.surahId,
                            ayahId = it.ayahId,
                            ayahNumber = it.ayahNumber,
                            createdAt = it.createdAt
                        )
                    }
                )
                hafalanDao.insertTargets(
                    snapshot.hafalanTargets.map {
                        HafalanTargetEntity(
                            id = it.id,
                            profileId = it.profileId,
                            surahId = it.surahId,
                            startAyah = it.startAyah,
                            endAyah = it.endAyah,
                            durationDays = it.durationDays,
                            startEpochDay = it.startEpochDay,
                            targetEndEpochDay = it.targetEndEpochDay,
                            status = it.status,
                            lastScore = it.lastScore,
                            reminderEnabled = it.reminderEnabled,
                            reminderHour = it.reminderHour,
                            reminderMinute = it.reminderMinute,
                            createdAt = it.createdAt,
                            updatedAt = it.updatedAt
                        )
                    }
                )
                hafalanDao.insertSubmissions(
                    snapshot.hafalanSubmissions.map {
                        HafalanSubmissionEntity(
                            id = it.id,
                            targetId = it.targetId,
                            profileId = it.profileId,
                            audioRelativePath = it.audioRelativePath,
                            audioDurationMs = it.audioDurationMs,
                            fluencyScore = it.fluencyScore,
                            accuracyScore = it.accuracyScore,
                            maddScore = it.maddScore,
                            tajwidScore = it.tajwidScore,
                            totalScore = it.totalScore,
                            resultStatus = it.resultStatus,
                            notes = it.notes,
                            submittedAt = it.submittedAt
                        )
                    }
                )
            }
            snapshot
        }

    fun listRecordingFiles(): List<BackupRecordingMetadata> {
        val baseDir = context.filesDir.canonicalFile
        val root = recordingsRootDir
        if (!root.exists()) return emptyList()

        return root.walkTopDown()
            .filter { it.isFile && it.extension.equals("m4a", ignoreCase = true) && it.length() > 0L }
            .map { file ->
                val relPath = file.canonicalFile.relativeTo(baseDir).invariantSeparatorsPath
                BackupRecordingMetadata(
                    relativePath = relPath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = file.lastModified()
                )
            }
            .toList()
    }

    fun resolveRecordingFile(relativePath: String): File? {
        val baseDir = context.filesDir.canonicalFile
        val recordingsCanonical = recordingsRootDir.canonicalFile
        val candidate = File(baseDir, relativePath).canonicalFile
        val isInsideRecordings = candidate.path.startsWith(recordingsCanonical.path + File.separator)
        return if (isInsideRecordings && candidate.exists() && candidate.isFile) candidate else null
    }

    suspend fun saveRecordingFromStream(
        relativePath: String,
        inputStream: InputStream
    ): File = withContext(Dispatchers.IO) {
        val baseDir = context.filesDir.canonicalFile
        val recordingsCanonical = recordingsRootDir.canonicalFile
        val targetFile = File(baseDir, relativePath).canonicalFile

        require(targetFile.path.startsWith(recordingsCanonical.path + File.separator)) {
            "Path rekaman tidak valid: $relativePath"
        }

        targetFile.parentFile?.mkdirs()
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        try {
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }
}