package com.hifzhuna.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.hifzhuna.app.core.designsystem.HifzhunaTheme
import com.hifzhuna.app.service.notification.NotificationHelper
import com.hifzhuna.app.ui.MainThemeViewModel
import com.hifzhuna.app.ui.components.HifzhunaSplashScreen
import com.hifzhuna.app.ui.navigation.HifzhunaAppShell
import com.hifzhuna.app.ui.navigation.HifzhunaRoute
import com.hifzhuna.app.ui.navigation.HifzhunaScreenSlots
import com.hifzhuna.app.ui.screen.about.AboutTanzilScreen
import com.hifzhuna.app.ui.screen.hafalan.HafalanDetailScreen
import com.hifzhuna.app.ui.screen.hafalan.HafalanDetailViewModel
import com.hifzhuna.app.ui.screen.hafalan.HafalanListScreen
import com.hifzhuna.app.ui.screen.hafalan.HafalanListViewModel
import com.hifzhuna.app.ui.screen.hafalan.SetorHafalanScreen
import com.hifzhuna.app.ui.screen.hafalan.SetorHafalanViewModel
import com.hifzhuna.app.ui.screen.hafalan.TambahTargetScreen
import com.hifzhuna.app.ui.screen.hafalan.TambahTargetViewModel
import com.hifzhuna.app.ui.screen.home.HomeScreen
import com.hifzhuna.app.ui.screen.home.HomeViewModel
import com.hifzhuna.app.ui.screen.mushaf.MushafIndexScreen
import com.hifzhuna.app.ui.screen.mushaf.MushafIndexViewModel
import com.hifzhuna.app.ui.screen.mushaf.MushafReaderScreen
import com.hifzhuna.app.ui.screen.mushaf.MushafReaderViewModel
import com.hifzhuna.app.ui.screen.settings.HifzhunaSyncViewModel
import com.hifzhuna.app.ui.screen.settings.SettingsScreenContent
import com.hifzhuna.app.ui.screen.settings.SettingsViewModel
import com.hifzhuna.app.ui.screen.tajwid.TajwidDetailScreen
import com.hifzhuna.app.ui.screen.tajwid.TajwidListScreen
import com.hifzhuna.app.ui.screen.tajwid.TajwidViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialTargetId = intent?.getLongExtra(NotificationHelper.EXTRA_TARGET_ID, -1L) ?: -1L

        setContent {
            val themeViewModel: MainThemeViewModel = hiltViewModel()
            val themeState by themeViewModel.themeState.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            HifzhunaTheme(darkTheme = themeState.isDarkMode, dynamicColor = false) {
                val navController = rememberNavController()

                LaunchedEffect(initialTargetId) {
                    if (initialTargetId > 0L) {
                        navController.navigate(HifzhunaRoute.HafalanDetail(initialTargetId))
                    }
                }

                val slots = remember {
                    HifzhunaScreenSlots(
                        homeScreen = { nav ->
                            val vm: HomeViewModel = hiltViewModel()
                            HomeScreen(
                                uiStateFlow = vm.uiState,
                                onSelectProfile = vm::selectProfile,
                                onOpenAddProfileDialog = vm::openAddProfileDialog,
                                onDismissAddProfileDialog = vm::dismissAddProfileDialog,
                                onNewProfileNameChange = vm::updateNewProfileName,
                                onConfirmAddProfile = vm::confirmAddProfile,
                                onOpenEditProfileDialog = vm::openEditProfileDialog,
                                onDismissEditProfileDialog = vm::dismissEditProfileDialog,
                                onEditProfileNameChange = vm::updateEditProfileName,
                                onConfirmEditProfile = vm::confirmEditProfile,
                                onOpenDeleteProfileDialog = vm::openDeleteProfileDialog,
                                onDismissDeleteProfileDialog = vm::dismissDeleteProfileDialog,
                                onConfirmDeleteProfile = vm::confirmDeleteProfile,
                                onNavigateToHafalan = { nav.navigate(HifzhunaRoute.HafalanList) },
                                onNavigateToTargetDetail = { targetId ->
                                    nav.navigate(HifzhunaRoute.HafalanDetail(targetId))
                                },
                                onNavigateToMushaf = { nav.navigate(HifzhunaRoute.MushafIndex) },
                                onOpenMushafAyah = { surahId, ayahNum ->
                                    nav.navigate(HifzhunaRoute.MushafReader(surahId, ayahNum))
                                },
                                onRemoveBookmark = vm::removeBookmark,
                                onNavigateToTajwid = { nav.navigate(HifzhunaRoute.TajwidList) }
                            )
                        },
                        mushafIndexScreen = { nav ->
                            val vm: MushafIndexViewModel = hiltViewModel()
                            MushafIndexScreen(
                                uiStateFlow = vm.uiState,
                                onTabSelected = vm::selectTab,
                                onSearchQueryChange = vm::updateSearchQuery,
                                onSurahClick = { surahId ->
                                    nav.navigate(HifzhunaRoute.MushafReader(surahId, 1))
                                },
                                onJuzClick = { surahId, ayahNum ->
                                    nav.navigate(HifzhunaRoute.MushafReader(surahId, ayahNum))
                                }
                            )
                        },
                        hafalanListScreen = { nav ->
                            val vm: HafalanListViewModel = hiltViewModel()
                            HafalanListScreen(
                                uiStateFlow = vm.uiState,
                                onAddTargetClick = { nav.navigate(HifzhunaRoute.TambahTarget) },
                                onTargetClick = { targetId ->
                                    nav.navigate(HifzhunaRoute.HafalanDetail(targetId))
                                },
                                onPlayTargetAudio = vm::playTargetAudio,
                                onStopTargetAudio = vm::stopTargetAudio,
                                onToggleLoopForTarget = vm::toggleLoop,
                                onConfirmDownloadMissingAudio = vm::confirmDownloadMissingAudio,
                                onDismissMissingAudioDialog = vm::dismissMissingAudioDialog
                            )
                        },
                        pengaturanScreen = { nav ->
                            val settingsVm: SettingsViewModel = hiltViewModel()
                            val syncVm: HifzhunaSyncViewModel = hiltViewModel()

                            val displayState by settingsVm.displayState.collectAsStateWithLifecycle()
                            val audioState by settingsVm.offlineAudioState.collectAsStateWithLifecycle()
                            val syncState by syncVm.uiState.collectAsStateWithLifecycle()

                            val consentLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.StartIntentSenderForResult()
                            ) { activityResult ->
                                syncVm.handleAuthResult(activityResult.data)
                            }

                            LaunchedEffect(syncState.pendingConsentIntentSender) {
                                val sender = syncState.pendingConsentIntentSender ?: return@LaunchedEffect
                                syncVm.consumeConsentIntentSender()
                                consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
                            }

                            val mergedState = remember(displayState, audioState, syncState) {
                                SettingsViewModel.mergeSettingsUiState(displayState, audioState, syncState)
                            }

                            SettingsScreenContent(
                                uiState = mergedState,
                                onLinkGoogleDrive = syncVm::linkGoogleDrive,
                                onUnlinkGoogleDrive = syncVm::unlinkAccount,
                                onBackupToDrive = syncVm::triggerManualBackup,
                                onRestoreFromDrive = syncVm::triggerManualRestore,
                                onDarkModeChange = settingsVm::setDarkMode,
                                onShowTranslationChange = settingsVm::setShowTranslation,
                                onArabicFontSizeChange = settingsVm::setArabicFontSize,
                                onTranslationFontSizeChange = settingsVm::setTranslationFontSize,
                                onStartAudioDownload = settingsVm::startAllAudioDownload,
                                onPauseAudioDownload = settingsVm::pauseAllAudioDownload,
                                onDeleteOfflineAudio = settingsVm::deleteAllOfflineAudio,
                                onNavigateToAbout = { nav.navigate(HifzhunaRoute.AboutTanzil) }
                            )
                        },
                        mushafReaderScreen = { nav, route ->
                            val vm: MushafReaderViewModel = hiltViewModel()
                            LaunchedEffect(route.surahId, route.initialAyah) {
                                vm.loadSurah(route.surahId, route.initialAyah)
                            }
                            MushafReaderScreen(
                                uiStateFlow = vm.uiState,
                                onBackClick = { nav.popBackStack() },
                                onSelectMode = vm::selectMode,
                                onLoadNextSurah = vm::loadNextSurah,
                                onTogglePeekWord = vm::togglePeekWord,
                                onResetPeekWords = vm::resetPeekWords,
                                onOpenAyahMenu = vm::openAyahMenu,
                                onDismissAyahMenu = vm::dismissAyahMenu,
                                onMarkLastRead = vm::markLastRead,
                                onToggleBookmark = vm::toggleBookmark,
                                onPlayOrOfferAudio = vm::playOrOfferAudio,
                                onStopAudio = vm::stopAudio,
                                onConfirmDownloadAyahAudio = vm::confirmDownloadAyahAudio,
                                onDismissDownloadOffer = vm::dismissDownloadOffer
                            )
                        },
                        tajwidListScreen = { nav ->
                            val vm: TajwidViewModel = hiltViewModel()
                            TajwidListScreen(
                                uiStateFlow = vm.listUiState,
                                onBackClick = { nav.popBackStack() },
                                onMaterialClick = { materialId ->
                                    nav.navigate(HifzhunaRoute.TajwidDetail(materialId))
                                }
                            )
                        },
                        tajwidDetailScreen = { nav, route ->
                            val vm: TajwidViewModel = hiltViewModel()
                            LaunchedEffect(route.materialId) {
                                vm.loadMaterialDetail(route.materialId)
                            }
                            TajwidDetailScreen(
                                uiStateFlow = vm.detailUiState,
                                onBackClick = { nav.popBackStack() }
                            )
                        },
                        hafalanDetailScreen = { nav, route ->
                            val vm: HafalanDetailViewModel = hiltViewModel()
                            LaunchedEffect(route.targetId) {
                                vm.loadTarget(route.targetId)
                            }
                            HafalanDetailScreen(
                                uiStateFlow = vm.uiState,
                                onBackClick = { nav.popBackStack() },
                                onSetorHafalanClick = { targetId ->
                                    nav.navigate(HifzhunaRoute.SetorHafalan(targetId))
                                },
                                onShowMushafClick = { surahId, startAyah ->
                                    nav.navigate(HifzhunaRoute.MushafReader(surahId, startAyah))
                                },
                                onToggleSubmissionAudio = vm::toggleSubmissionAudio,
                                onDeleteTarget = { targetId ->
                                    vm.deleteTarget(targetId) { nav.popBackStack() }
                                }
                            )
                        },
                        setorHafalanScreen = { nav, route ->
                            val vm: SetorHafalanViewModel = hiltViewModel()
                            LaunchedEffect(route.targetId) {
                                vm.loadTarget(route.targetId)
                            }
                            SetorHafalanScreen(
                                uiStateFlow = vm.uiState,
                                onBackClick = { nav.popBackStack() },
                                onStartRecording = vm::startRecording,
                                onStopRecording = vm::stopRecording,
                                onDiscardRecording = vm::discardRecording,
                                onTogglePreviewPlayback = vm::togglePreviewPlayback,
                                onFluencyScoreChange = vm::setFluencyScore,
                                onAccuracyScoreChange = vm::setAccuracyScore,
                                onMaddScoreChange = vm::setMaddScore,
                                onTajwidScoreChange = vm::setTajwidScore,
                                onStatusChange = vm::setStatus,
                                onNotesChange = vm::setNotes,
                                onSaveSubmission = {
                                    vm.saveSubmission { nav.popBackStack() }
                                }
                            )
                        },
                        tambahTargetScreen = { nav ->
                            val vm: TambahTargetViewModel = hiltViewModel()
                            TambahTargetScreen(
                                uiStateFlow = vm.uiState,
                                onBackClick = { nav.popBackStack() },
                                onSelectSurah = vm::selectSurah,
                                onStartAyahChange = vm::onStartAyahChange,
                                onEndAyahChange = vm::onEndAyahChange,
                                onDurationOptionSelect = vm::onDurationOptionSelect,
                                onCustomDaysChange = vm::onCustomDaysChange,
                                onReminderEnabledChange = vm::onReminderEnabledChange,
                                onReminderTimeChange = vm::onReminderTimeChange,
                                onSaveTarget = {
                                    vm.saveTarget { nav.popBackStack() }
                                }
                            )
                        },
                        aboutTanzilScreen = { nav ->
                            AboutTanzilScreen(onBackClick = { nav.popBackStack() })
                        }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    HifzhunaAppShell(
                        screenSlots = slots,
                        navController = navController
                    )

                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 400))
                    ) {
                        HifzhunaSplashScreen(
                            isAppReady = themeState.isLoaded,
                            onSplashFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}