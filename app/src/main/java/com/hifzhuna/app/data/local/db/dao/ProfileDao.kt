package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.hifzhuna.app.data.local.db.entity.BookmarkEntity
import com.hifzhuna.app.data.local.db.entity.LastReadEntity
import com.hifzhuna.app.data.local.db.entity.ProfileEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.data.local.db.relation.BookmarkWithSurahTuple
import com.hifzhuna.app.data.local.db.relation.LastReadWithSurahTuple
import com.hifzhuna.app.data.local.db.relation.ProfileWithPreferences
import com.hifzhuna.app.domain.model.MushafMode
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Transaction
    @Query("SELECT * FROM profiles ORDER BY created_at ASC")
    fun observeAllProfiles(): Flow<List<ProfileWithPreferences>>

    @Transaction
    @Query("SELECT * FROM profiles WHERE is_active = 1 LIMIT 1")
    fun observeActiveProfile(): Flow<ProfileWithPreferences?>

    @Query("SELECT * FROM profiles WHERE is_active = 1 LIMIT 1")
    suspend fun getActiveProfile(): ProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("UPDATE profiles SET is_active = 0")
    suspend fun clearAllActiveFlags()

    @Query("UPDATE profiles SET name = :name, updated_at = :updatedAt WHERE id = :profileId")
    suspend fun updateProfileName(profileId: Long, name: String, updatedAt: Long)

    @Query("UPDATE profiles SET is_active = 1, updated_at = :updatedAt WHERE id = :profileId")
    suspend fun markProfileActive(profileId: Long, updatedAt: Long)

    @Query("UPDATE profile_preferences SET last_mushaf_mode = :mode WHERE profile_id = :profileId")
    suspend fun updateLastMushafMode(profileId: Long, mode: MushafMode): Int

    @Transaction
    suspend fun setActiveProfile(profileId: Long, updatedAt: Long) {
        clearAllActiveFlags()
        markProfileActive(profileId, updatedAt)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(preference: ProfilePreferenceEntity)

    @Query("SELECT * FROM profile_preferences WHERE profile_id = :profileId LIMIT 1")
    fun observePreference(profileId: Long): Flow<ProfilePreferenceEntity?>

    // Last Read (1 baris per profileId; upsert otomatis menggantikan tanda lama)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLastRead(lastRead: LastReadEntity)

    @Query(
        """
        SELECT lr.profile_id AS profile_id,
               lr.surah_id AS surah_id,
               lr.ayah_id AS ayah_id,
               lr.ayah_number AS ayah_number,
               s.name_latin AS surah_name_latin,
               s.name_arabic AS surah_name_arabic,
               lr.updated_at AS updated_at
        FROM last_reads lr
        INNER JOIN surahs s ON s.id = lr.surah_id
        WHERE lr.profile_id = :profileId
        LIMIT 1
        """
    )
    fun observeLastRead(profileId: Long): Flow<LastReadWithSurahTuple?>

    // Bookmarks
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE profile_id = :profileId AND ayah_id = :ayahId")
    suspend fun deleteBookmark(profileId: Long, ayahId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE profile_id = :profileId AND ayah_id = :ayahId)")
    suspend fun isAyahBookmarked(profileId: Long, ayahId: Int): Boolean

    @Query("SELECT ayah_id FROM bookmarks WHERE profile_id = :profileId")
    fun observeBookmarkedAyahIds(profileId: Long): Flow<List<Int>>

    @Query(
        """
        SELECT b.id AS id,
               b.profile_id AS profile_id,
               b.surah_id AS surah_id,
               b.ayah_id AS ayah_id,
               b.ayah_number AS ayah_number,
               s.name_latin AS surah_name_latin,
               b.created_at AS created_at
        FROM bookmarks b
        INNER JOIN surahs s ON s.id = b.surah_id
        WHERE b.profile_id = :profileId
        ORDER BY b.created_at DESC
        """
    )
    fun observeBookmarks(profileId: Long): Flow<List<BookmarkWithSurahTuple>>

    // Keperluan Backup & Restore Google Drive
    @Query("SELECT * FROM profiles")
    suspend fun getAllProfilesSnapshot(): List<ProfileEntity>

    @Query("SELECT * FROM profile_preferences")
    suspend fun getAllPreferencesSnapshot(): List<ProfilePreferenceEntity>

    @Query("SELECT * FROM last_reads")
    suspend fun getAllLastReadsSnapshot(): List<LastReadEntity>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarksSnapshot(): List<BookmarkEntity>

    @Query("DELETE FROM profiles")
    suspend fun deleteAllProfiles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(items: List<ProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreferences(items: List<ProfilePreferenceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLastReads(items: List<LastReadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(items: List<BookmarkEntity>)
}