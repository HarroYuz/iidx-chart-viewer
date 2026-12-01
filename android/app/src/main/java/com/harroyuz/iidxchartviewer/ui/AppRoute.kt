package com.harroyuz.iidxchartviewer.ui

import androidx.compose.runtime.Composable
import com.harroyuz.iidxchartviewer.app.AppViewModel

@Composable
internal fun AppRoute(viewModel: AppViewModel) {
    with(viewModel) {
        IidxApp(
            state = appState,
            favoriteSongKeys = favoriteSongKeys,
            onToggleFavoriteSong = ::toggleFavoriteSong,
            bjmHistory = bjmHistory,
            bjmIndex = bjmIndex,
            textageSyncing = textageSyncing,
            textageProgress = textageProgress,
            textageError = textageError,
            textageLastSyncAt = textageLastSyncAt,
            bjmMusicLastSyncAt = bjmMusicLastSyncAt,
            bjmScoresLastSyncAt = bjmScoresLastSyncAt,
            selectedSong = selectedSong,
            initialRadarDifficulty = initialRadarDifficulty,
            selectedChart = selectedChart,
            chartData = selectedChartData,
            chartLoading = chartLoading,
            spPlayerSettings = spPlayerSettings,
            dpPlayerSettings = dpPlayerSettings,
            message = message,
            localCatalogPresent = localCatalogPresent,
            localDataLoading = localDataLoading,
            localDataProgress = localDataProgress,
            localDataStage = localDataStage,
            visualEffectsDisabled = visualEffectsDisabled,
            onVisualEffectsDisabledChange = ::changeVisualEffectsDisabled,
            autoUpdateEnabled = autoUpdateEnabled,
            updateChecking = updateChecking,
            updateInfo = updateInfo,
            updateDownloadProgress = updateDownloadProgress,
            updateInstalling = updateInstalling,
            syncTarget = syncTarget,
            syncStage = syncStage,
            syncProgress = syncProgress,
            onDismissMessage = ::dismissMessage,
            destination = destination,
            onNavigate = ::navigate,
            onLogin = ::openBjmLogin,
            onLogoutBjm = ::logoutBjm,
            onRefreshTextage = ::syncTextageOnly,
            onFullDataSync = { syncAllData() },
            onSyncTextage = ::syncTextageOnly,
            onSyncBjmMusic = ::syncBjmMusicOnly,
            onSyncBjmScores = ::syncBjmScoresOnly,
            onOpenGithub = ::openGithub,
            onCheckForUpdates = { checkForUpdates(manual = true) },
            onAutoUpdateEnabledChange = ::changeAutoUpdate,
            onClearChartCache = ::clearChartCache,
            onDismissUpdate = ::dismissUpdate,
            onDownloadUpdate = ::downloadUpdate,
            onOpenChart = ::openChart,
            onOpenSong = ::openSong,
            onOpenSongFromRecord = { chart ->
                openSong(chart, selectDifficulty = true)
            },
            onCopyText = ::copyText,
            onBack = ::handleBack,
            onRequestExit = ::requestExit,
            onRetryChart = { selectedChart?.let(::openChart) },
            onPlayerSettingsChange = ::savePlayerSettings,
        )
    }
}
