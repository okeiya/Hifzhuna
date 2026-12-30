package com.hifzhuna.app.ui.screen.mushaf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.local.db.dao.AyahDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.dao.SurahDao
import com.hifzhuna.app.data.local.db.entity.BookmarkEntity
import com.hifzhuna.app.data.local.db.entity.LastReadEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.data.local.storage.LocalMediaStorage
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.repository.AudioRepository
import com.hifzhuna.app.domain.usecase.BuildAyahAnnotatedStringUseCase
import com.hifzhuna.app.domain.usecase.TajwidColorRange
import com.hifzhuna.app.service.audio.PlayAudioRequestResult
import com.hifzhuna.app.service.audio.QuranAudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MushafReaderViewModel @Inject constructor(
    private val surahDao: SurahDao,
    private val ayahDao: AyahDao,
    private val profileDao: ProfileDao,
    private val audioRepository: AudioRepository,
    private val localMediaStorage: LocalMediaStorage,
    private val quranAudioPlayer: QuranAudioPlayer,
    private val annotatedStringUseCase: BuildAyahAnnotatedStringUseCase
) : ViewModel() {

    private val loadedSurahIdsFlow = MutableStateFlow<List<Int>>(listOf(1))
    private val initialTargetFlow = MutableStateFlow(1 to 1)
    private val basmalahTextFlow = MutableStateFlow("")
    private val selectedModeFlow = MutableStateFlow<MushafMode?>(null)
    private val lastTahfidzModeFlow = MutableStateFlow(MushafMode.TAHFIDZ_1)
    private val peekedWordsFlow = MutableStateFlow<Set<Pair<Int, Int>>>(emptySet())
    private val selectedAyahMenuFlow = MutableStateFlow<MushafAyahItem?>(null)
    private val downloadOfferFlow = MutableStateFlow<AudioDownloadOffer?>(null)

    init {
        viewModelScope.launch {
            basmalahTextFlow.value = ayahDao.getAyahBySurahAndNumber(1, 1)?.textArabic.orEmpty()
        }
    }

    fun loadSurah(surahId: Int, initialAyah: Int) {
        val clampedSurah = surahId.coerceIn(1, 114)
        val currentIds = loadedSurahIdsFlow.value
        if (currentIds.firstOrNull() != clampedSurah) {
            peekedWordsFlow.value = emptySet()
            loadedSurahIdsFlow.value = listOf(clampedSurah)
        }
        initialTargetFlow.value = clampedSurah to initialAyah.coerceAtLeast(1)
    }

    fun loadNextSurah() {
        loadedSurahIdsFlow.update { current ->
            val lastSurahId = current.lastOrNull() ?: return@update current
            val nextId = lastSurahId + 1
            if (nextId <= 114 && nextId !in current) {
                current + nextId
            } else {
                current
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val profileDataFlow = profileDao.observeActiveProfile().flatMapLatest { active ->
        val profileId = active?.profile?.id
        if (profileId == null) {
            flowOf(Triple(null, null, emptySet<Int>()))
        } else {
            combine(
                profileDao.observePreference(profileId),
                profileDao.observeLastRead(profileId),
                profileDao.observeBookmarkedAyahIds(profileId)
            ) { pref, lastRead, bookmarkIds ->
                Triple(pref, lastRead?.ayahId, bookmarkIds.toSet())
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val loadedSurahsFlow = loadedSurahIdsFlow.flatMapLatest { surahIds ->
        if (surahIds.isEmpty()) {
            flowOf(emptyList())
        } else {
            val perSurahFlows = surahIds.map { sId ->
                combine(
                    surahDao.observeSurahById(sId),
                    ayahDao.observeAyahsBySurah(sId)
                ) { surah, ayahs ->
                    surah to ayahs
                }
            }
            combine(perSurahFlows) { array -> array.toList() }
        }
    }

    private val interactionStateFlow = combine(
        selectedModeFlow,
        lastTahfidzModeFlow,
        peekedWordsFlow,
        selectedAyahMenuFlow,
        downloadOfferFlow,
        quranAudioPlayer.playbackState
    ) { values ->
        InteractionSnapshot(
            selectedMode = values[0] as MushafMode?,
            lastTahfidzMode = values[1] as MushafMode,
            peekedWords = @Suppress("UNCHECKED_CAST") (values[2] as Set<Pair<Int, Int>>),
            menuAyah = values[3] as MushafAyahItem?,
            downloadOffer = values[4] as AudioDownloadOffer?,
            playingAyahId = (values[5] as com.hifzhuna.app.service.audio.QuranPlaybackState).currentAyahId
        )
    }

    val uiState: StateFlow<MushafReaderUiState> = combine(
        loadedSurahsFlow,
        profileDataFlow,
        interactionStateFlow,
        basmalahTextFlow,
        initialTargetFlow
    ) { surahPairs, (pref, lastReadAyahId, bookmarkedIds), interaction, basmalah, initialTarget ->
        val activeMode = interaction.selectedMode ?: pref?.lastMushafMode ?: MushafMode.NORMAL
        val effectiveLastTahfidz = if (activeMode.isTahfidzCategory()) {
            activeMode
        } else {
            interaction.lastTahfidzMode
        }

        val sections = surahPairs.mapNotNull { (surahEntity, ayahList) ->
            val surahHeader = surahEntity?.let {
                MushafSurahHeader(
                    id = it.id,
                    nameLatin = it.nameLatin,
                    nameArabic = it.nameArabic,
                    nameIndonesian = it.nameIndonesian,
                    revelationType = it.revelationType,
                    ayahCount = it.ayahCount
                )
            } ?: return@mapNotNull null

            MushafSurahSection(
                surah = surahHeader,
                ayahs = ayahList.map { rel ->
                    val a = rel.ayah
                    MushafAyahItem(
                        ayahId = a.id,
                        surahId = a.surahId,
                        ayahNumber = a.ayahNumber,
                        page = a.page,
                        juz = a.juz,
                        textArabic = a.textArabic,
                        textIndonesian = a.textIndonesian,
                        wordBoundaries = annotatedStringUseCase.parseWordRangesString(a.wordRanges),
                        tajwidSpans = rel.tajwidSpans.map { sp ->
                            TajwidColorRange(sp.startIndex, sp.endIndex, sp.ruleType)
                        },
                        isBookmarked = a.id in bookmarkedIds,
                        isLastRead = a.id == lastReadAyahId,
                        isAudioDownloaded = localMediaStorage.isAyahAudioReady(a.surahId, a.ayahNumber)
                    )
                }
            )
        }

        val lastLoadedId = sections.lastOrNull()?.surah?.id ?: initialTarget.first
        MushafReaderUiState(
            isLoading = sections.isEmpty(),
            sections = sections,
            basmalahText = basmalah,
            selectedMode = activeMode,
            lastTahfidzMode = effectiveLastTahfidz,
            showTranslationSetting = pref?.showTranslation ?: false,
            arabicFontSizeSp = pref?.arabicFontSizeSp ?: 26f,
            translationFontSizeSp = pref?.translationFontSizeSp ?: 14f,
            initialSurahId = initialTarget.first,
            initialScrollAyahNumber = initialTarget.second,
            hasMoreNextSurahs = lastLoadedId < 114,
            peekedWords = interaction.peekedWords,
            activePlayingAyahId = interaction.playingAyahId,
            selectedAyahForMenu = interaction.menuAyah,
            audioDownloadOffer = interaction.downloadOffer
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MushafReaderUiState(isLoading = true)
    )

    fun selectMode(mode: MushafMode) {
        selectedModeFlow.value = mode
        if (mode.isTahfidzCategory()) {
            lastTahfidzModeFlow.value = mode
        }
        peekedWordsFlow.value = emptySet()
        viewModelScope.launch {
            val active = profileDao.getActiveProfile() ?: return@launch
            val updatedRows = profileDao.updateLastMushafMode(
                profileId = active.id,
                mode = mode
            )
            if (updatedRows == 0) {
                profileDao.upsertPreference(
                    ProfilePreferenceEntity(
                        profileId = active.id,
                        lastMushafMode = mode
                    )
                )
            }
        }
    }

    fun togglePeekWord(ayahId: Int, wordIndex: Int) {
        val key = ayahId to wordIndex
        peekedWordsFlow.update { current ->
            if (key in current) current - key else current + key
        }
    }

    fun resetPeekWords() {
        peekedWordsFlow.value = emptySet()
    }

    fun openAyahMenu(ayah: MushafAyahItem) {
        selectedAyahMenuFlow.value = ayah
    }

    fun dismissAyahMenu() {
        selectedAyahMenuFlow.value = null
    }

    fun markLastRead(ayah: MushafAyahItem) {
        viewModelScope.launch {
            val active = profileDao.getActiveProfile() ?: return@launch
            profileDao.upsertLastRead(
                LastReadEntity(
                    profileId = active.id,
                    surahId = ayah.surahId,
                    ayahId = ayah.ayahId,
                    ayahNumber = ayah.ayahNumber,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleBookmark(ayah: MushafAyahItem) {
        viewModelScope.launch {
            val active = profileDao.getActiveProfile() ?: return@launch
            val exists = profileDao.isAyahBookmarked(active.id, ayah.ayahId)
            if (exists) {
                profileDao.deleteBookmark(active.id, ayah.ayahId)
            } else {
                profileDao.insertBookmark(
                    BookmarkEntity(
                        profileId = active.id,
                        surahId = ayah.surahId,
                        ayahId = ayah.ayahId,
                        ayahNumber = ayah.ayahNumber,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun playOrOfferAudio(ayah: MushafAyahItem) {
        viewModelScope.launch {
            when (quranAudioPlayer.playSingleAyah(ayah.surahId, ayah.ayahNumber)) {
                PlayAudioRequestResult.Started -> Unit
                is PlayAudioRequestResult.MissingOfflineFiles -> {
                    val surahName = uiState.value.sections
                        .firstOrNull { it.surah.id == ayah.surahId }
                        ?.surah?.nameLatin
                        .orEmpty()
                    downloadOfferFlow.value = AudioDownloadOffer(
                        surahId = ayah.surahId,
                        ayahId = ayah.ayahId,
                        ayahNumber = ayah.ayahNumber,
                        surahNameLatin = surahName
                    )
                }
            }
        }
    }

    fun stopAudio() {
        viewModelScope.launch { quranAudioPlayer.stop() }
    }

    fun confirmDownloadAyahAudio(offer: AudioDownloadOffer) {
        downloadOfferFlow.value = null
        audioRepository.enqueueAyahRangeDownload(
            surahId = offer.surahId,
            startAyah = offer.ayahNumber,
            endAyah = offer.ayahNumber
        )
    }

    fun dismissDownloadOffer() {
        downloadOfferFlow.value = null
    }

    private fun MushafMode.isTahfidzCategory(): Boolean =
        this == MushafMode.TAHFIDZ_1 || this == MushafMode.TAHFIDZ_2 || this == MushafMode.MUROJAAH

    private data class InteractionSnapshot(
        val selectedMode: MushafMode?,
        val lastTahfidzMode: MushafMode,
        val peekedWords: Set<Pair<Int, Int>>,
        val menuAyah: MushafAyahItem?,
        val downloadOffer: AudioDownloadOffer?,
        val playingAyahId: Int?
    )
}