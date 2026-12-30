package com.hifzhuna.app.ui.screen.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.entity.ProfileEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.service.notification.HafalanAlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileDao: ProfileDao,
    private val hafalanDao: HafalanDao,
    private val alarmScheduler: HafalanAlarmScheduler
) : ViewModel() {

    private val dialogState = MutableStateFlow(ProfileDialogsState())
    private val dateFormatter = DateTimeFormatter.ofPattern(
        "dd MMM, HH:mm",
        Locale.forLanguageTag("id-ID")
    )

    private val avatarColors = listOf("#0D9488", "#0284C7", "#475569", "#059669", "#7C3AED")

    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeProfileScopedData = profileDao.observeActiveProfile().flatMapLatest { active ->
        val activeId = active?.profile?.id
        if (activeId == null) {
            flowOf(Triple(emptyList(), null, emptyList()))
        } else {
            combine(
                hafalanDao.observeTargetsByProfile(activeId),
                profileDao.observeLastRead(activeId),
                profileDao.observeBookmarks(activeId)
            ) { targets, lastRead, bookmarks ->
                Triple(targets, lastRead, bookmarks)
            }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        profileDao.observeAllProfiles(),
        activeProfileScopedData,
        dialogState
    ) { allProfiles, scoped, dialogs ->
        val activeProfile = allProfiles.firstOrNull { it.profile.isActive }?.profile
            ?: allProfiles.firstOrNull()?.profile

        val targets = scoped.first
        val lastRead = scoped.second
        val bookmarks = scoped.third

        val scoredList = targets.mapNotNull { it.target.lastScore }
        val avgScore = if (scoredList.isNotEmpty()) scoredList.average().toInt() else null
        val firstTarget = targets.firstOrNull()

        HomeUiState(
            isLoading = false,
            profiles = allProfiles.map {
                HomeProfileItem(
                    id = it.profile.id,
                    name = it.profile.name,
                    avatarColorHex = it.profile.avatarColorHex,
                    isActive = it.profile.isActive
                )
            },
            activeProfileName = activeProfile?.name.orEmpty(),
            targetSummary = HomeTargetSummary(
                totalTargets = targets.size,
                belumDicekCount = targets.count { it.target.status == HafalanStatus.BELUM_DICEK },
                ulangiCount = targets.count { it.target.status == HafalanStatus.ULANGI },
                murojaahCount = targets.count { it.target.status == HafalanStatus.MUROJAAH },
                lulusCount = targets.count { it.target.status == HafalanStatus.LULUS },
                averageScore = avgScore,
                highlightedTarget = firstTarget?.let {
                    HomeActiveTargetPreview(
                        targetId = it.target.id,
                        surahName = it.surah.nameLatin,
                        startAyah = it.target.startAyah,
                        endAyah = it.target.endAyah,
                        status = it.target.status
                    )
                }
            ),
            lastRead = lastRead?.let {
                HomeLastReadItem(
                    surahId = it.surahId,
                    surahName = it.surahNameLatin,
                    ayahNumber = it.ayahNumber,
                    updatedAtLabel = dateFormatter.format(
                        Instant.ofEpochMilli(it.updatedAt).atZone(ZoneId.systemDefault())
                    )
                )
            },
            bookmarks = bookmarks.map {
                HomeBookmarkItem(
                    id = it.id,
                    surahId = it.surahId,
                    ayahId = it.ayahId,
                    surahName = it.surahNameLatin,
                    ayahNumber = it.ayahNumber
                )
            },
            isAddProfileDialogVisible = dialogs.isAddVisible,
            newProfileNameInput = dialogs.addNameInput,
            addProfileError = dialogs.addError,
            editingProfile = dialogs.editingProfile,
            editProfileNameInput = dialogs.editNameInput,
            editProfileError = dialogs.editError,
            deletingProfile = dialogs.deletingProfile
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(isLoading = true)
    )

    fun selectProfile(profileId: Long) {
        viewModelScope.launch {
            profileDao.setActiveProfile(profileId, System.currentTimeMillis())
        }
    }

    fun openAddProfileDialog() {
        dialogState.update {
            it.copy(isAddVisible = true, addNameInput = "", addError = null)
        }
    }

    fun dismissAddProfileDialog() {
        dialogState.update {
            it.copy(isAddVisible = false, addNameInput = "", addError = null)
        }
    }

    fun updateNewProfileName(name: String) {
        dialogState.update { it.copy(addNameInput = name, addError = null) }
    }

    fun confirmAddProfile() {
        val trimmed = dialogState.value.addNameInput.trim()
        if (trimmed.isEmpty()) {
            dialogState.update { it.copy(addError = "Nama profil tidak boleh kosong.") }
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val count = profileDao.getProfileCount()
            val newId = profileDao.insertProfile(
                ProfileEntity(
                    name = trimmed,
                    avatarColorHex = avatarColors[count % avatarColors.size],
                    isActive = false,
                    createdAt = now,
                    updatedAt = now
                )
            )
            profileDao.upsertPreference(ProfilePreferenceEntity(profileId = newId))
            profileDao.setActiveProfile(newId, now)
            dismissAddProfileDialog()
        }
    }

    fun openEditProfileDialog(profile: HomeProfileItem) {
        dialogState.update {
            it.copy(
                editingProfile = profile,
                editNameInput = profile.name,
                editError = null
            )
        }
    }

    fun dismissEditProfileDialog() {
        dialogState.update {
            it.copy(editingProfile = null, editNameInput = "", editError = null)
        }
    }

    fun updateEditProfileName(name: String) {
        dialogState.update { it.copy(editNameInput = name, editError = null) }
    }

    fun confirmEditProfile() {
        val target = dialogState.value.editingProfile ?: return
        val trimmed = dialogState.value.editNameInput.trim()
        if (trimmed.isEmpty()) {
            dialogState.update { it.copy(editError = "Nama profil tidak boleh kosong.") }
            return
        }
        viewModelScope.launch {
            profileDao.updateProfileName(
                profileId = target.id,
                name = trimmed,
                updatedAt = System.currentTimeMillis()
            )
            dismissEditProfileDialog()
        }
    }

    fun openDeleteProfileDialog(profile: HomeProfileItem) {
        if (uiState.value.profiles.size <= 1) return
        dialogState.update { it.copy(deletingProfile = profile) }
    }

    fun dismissDeleteProfileDialog() {
        dialogState.update { it.copy(deletingProfile = null) }
    }

    fun confirmDeleteProfile() {
        val target = dialogState.value.deletingProfile ?: return
        viewModelScope.launch {
            val totalProfiles = profileDao.getProfileCount()
            if (totalProfiles <= 1) {
                dismissDeleteProfileDialog()
                return@launch
            }

            // Batalkan alarm pengingat milik target hafalan pada profil yang akan dihapus
            val targets = hafalanDao.observeTargetsByProfile(target.id).firstOrNull().orEmpty()
            targets.forEach { rel ->
                if (rel.target.reminderEnabled) {
                    alarmScheduler.cancelReminder(rel.target.id)
                }
            }

            profileDao.deleteProfileById(target.id)

            // Hapus file rekaman .m4a profil terkait
            withContext(Dispatchers.IO) {
                val recDir = File(context.filesDir, "recordings/${target.id}")
                if (recDir.exists()) recDir.deleteRecursively()
            }

            // Jika profil yang dihapus adalah profil aktif, aktifkan profil pertama yang tersisa
            if (target.isActive) {
                val remaining = profileDao.getAllProfilesSnapshot().firstOrNull()
                if (remaining != null) {
                    profileDao.setActiveProfile(remaining.id, System.currentTimeMillis())
                }
            }

            dismissDeleteProfileDialog()
        }
    }

    fun removeBookmark(ayahId: Int) {
        viewModelScope.launch {
            val active = profileDao.getActiveProfile() ?: return@launch
            profileDao.deleteBookmark(active.id, ayahId)
        }
    }

    private data class ProfileDialogsState(
        val isAddVisible: Boolean = false,
        val addNameInput: String = "",
        val addError: String? = null,
        val editingProfile: HomeProfileItem? = null,
        val editNameInput: String = "",
        val editError: String? = null,
        val deletingProfile: HomeProfileItem? = null
    )
}