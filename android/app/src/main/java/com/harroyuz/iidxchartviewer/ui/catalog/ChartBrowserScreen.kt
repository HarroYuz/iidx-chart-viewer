package com.harroyuz.iidxchartviewer.ui.catalog

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.harroyuz.iidxchartviewer.app.AppDestination
import com.harroyuz.iidxchartviewer.domain.catalog.FavoriteFilter
import com.harroyuz.iidxchartviewer.domain.catalog.preferredChartOrder
import com.harroyuz.iidxchartviewer.ui.components.RetainedPage
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.ui.platform.LocalContext
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository
import com.harroyuz.iidxchartviewer.ui.components.ScoreSource
import com.harroyuz.iidxchartviewer.ui.components.BrowseScores
import com.harroyuz.iidxchartviewer.ui.components.ScoreSourceButton
import com.harroyuz.iidxchartviewer.ui.history.PlayerRadarScreen
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import com.harroyuz.iidxchartviewer.domain.catalog.buildCatalogVersionOptions
import com.harroyuz.iidxchartviewer.domain.catalog.catalogSongTypes
import com.harroyuz.iidxchartviewer.domain.catalog.CatalogSortOrder
import com.harroyuz.iidxchartviewer.domain.catalog.CatalogSortDimension
import com.harroyuz.iidxchartviewer.domain.catalog.sortCatalogSongs
import com.harroyuz.iidxchartviewer.domain.catalog.toggleCatalogSongType
import com.harroyuz.iidxchartviewer.domain.model.ArcadeStatus
import com.harroyuz.iidxchartviewer.domain.catalog.matchesCatalogFilters
import com.harroyuz.iidxchartviewer.ui.motion.LocalBrowseMotion
import com.harroyuz.iidxchartviewer.ui.motion.browseCatalogItem
import com.harroyuz.iidxchartviewer.ui.motion.browseCatalogChrome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.harroyuz.iidxchartviewer.ui.components.AppTopBar
import com.harroyuz.iidxchartviewer.ui.components.PlayStyleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import com.harroyuz.iidxchartviewer.ui.components.InlineStatus
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.harroyuz.iidxchartviewer.domain.score.djRate
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.domain.catalog.difficultyOrder
import com.harroyuz.iidxchartviewer.domain.model.BjmIndex
import com.harroyuz.iidxchartviewer.domain.model.BjmScore
import com.harroyuz.iidxchartviewer.domain.model.IidxAppState
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.TextageSyncProgress
import com.harroyuz.iidxchartviewer.domain.sync.DataSyncTarget
import com.harroyuz.iidxchartviewer.ui.components.HomeSyncProgressBanner
import com.harroyuz.iidxchartviewer.ui.history.ScoreHistoryScreen
import com.harroyuz.iidxchartviewer.ui.settings.UpdateSettingsScreen
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import com.harroyuz.iidxchartviewer.ui.theme.Purple

@Composable
internal fun ChartBrowserScreen(
    state: IidxAppState,
    favoriteSongKeys: Set<String>,
    onToggleFavoriteSong: (String) -> Unit,
    bjmHistory: List<BjmScore>,
    bjmIndex: BjmIndex,
    scores: BrowseScores,
    onSourceChange: (ScoreSource) -> Unit,
    mode: String,
    onModeChange: (String) -> Unit,
    textageSyncing: Boolean,
    textageProgress: TextageSyncProgress?,
    textageError: String?,
    textageLastSyncAt: Long,
    bjmMusicLastSyncAt: Long,
    bjmScoresLastSyncAt: Long,
    destination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onLogin: () -> Unit,
    onFullDataSync: () -> Unit,
    onSyncTextage: () -> Unit,
    onSyncBjmMusic: () -> Unit,
    onSyncBjmScores: () -> Unit,
    onOpenGithub: () -> Unit,
    onCheckForUpdates: () -> Unit,
    updateChecking: Boolean,
    syncTarget: DataSyncTarget?,
    syncStage: String?,
    syncProgress: Float?,
    onOpenSongFromRecord: (IidxChart, ScoreSource) -> Unit,
    onLogoutBjm: () -> Unit,
    visualEffectsDisabled: Boolean,
    onVisualEffectsDisabledChange: (Boolean) -> Unit,
    autoUpdateEnabled: Boolean,
    onAutoUpdateEnabledChange: (Boolean) -> Unit,
    onClearChartCache: () -> Unit,
    onOpenChart: (IidxChart) -> Unit,
    onOpenSong: (IidxChart) -> Unit,
    onCopyText: (String) -> Unit,
    showingDetail: Boolean,
    onBack: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterExpanded by rememberSaveable { mutableStateOf(false) }
    var results by rememberSaveable { mutableStateOf(ResultFilters()) }
    var favoriteFilter by rememberSaveable { mutableStateOf(FavoriteFilter.ALL) }
    var selectedVersions by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var selectedLevels by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var sortOrder by rememberSaveable { mutableStateOf(CatalogSortOrder.TITLE_ASCENDING) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var includeDeleted by rememberSaveable { mutableStateOf(true) }
    var includeConsumer by rememberSaveable { mutableStateOf(true) }
    var includeCurrent by rememberSaveable { mutableStateOf(true) }
    val selectedTypes = buildSet {
        if (includeDeleted) add(ArcadeStatus.DELETED)
        if (includeConsumer) add(ArcadeStatus.CONSUMER_ONLY)
        if (includeCurrent) add(ArcadeStatus.CURRENT)
    }.ifEmpty { catalogSongTypes.toSet() }
    var searchGenreEnabled by rememberSaveable { mutableStateOf(true) }
    var searchTitleEnabled by rememberSaveable { mutableStateOf(true) }
    var searchComposerEnabled by rememberSaveable { mutableStateOf(true) }
    val catalogListState = rememberLazyListState()
    fun resetCatalogFilters() {
        results = ResultFilters()
        selectedVersions = emptyList()
        selectedLevels = emptyList()
        includeDeleted = true
        includeConsumer = true
        includeCurrent = true
        favoriteFilter = FavoriteFilter.ALL
        searchGenreEnabled = true
        searchTitleEnabled = true
        searchComposerEnabled = true
    }
    fun selectSortOrder(next: CatalogSortOrder) {
        if (sortOrder != next) {
            sortOrder = next
            catalogListState.requestScrollToItem(0)
        }
        sortMenuExpanded = false
    }
    val tabState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val fireNet = FireNetRepository.get(LocalContext.current)
    var scoresSource by rememberSaveable { mutableStateOf(ScoreSource.BJM) }
    var radarSource by rememberSaveable { mutableStateOf(ScoreSource.FIRENET) }
    var radarStyle by rememberSaveable { mutableIntStateOf(0) }
    BackHandler {
        when {
            showingDetail -> onBack()
            destination != AppDestination.CATALOG -> onNavigate(AppDestination.CATALOG)
            else -> onRequestExit()
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.browseCatalogChrome()) {
            AppTopBar(destination.label) {
                when (destination) {
                    AppDestination.CATALOG -> {
                        ScoreSourceButton(scores.source, onSourceChange)
                        Spacer(Modifier.width(6.dp))
                        PlayStyleButton(mode) { onModeChange(if (mode == "SP") "DP" else "SP") }
                    }
                    AppDestination.HISTORY -> ScoreSourceButton(scoresSource) { scoresSource = it }
                    AppDestination.RADAR -> {
                        ScoreSourceButton(radarSource) { radarSource = it }
                        Spacer(Modifier.width(6.dp))
                        PlayStyleButton(if (radarStyle == 0) "SP" else "DP") { radarStyle = 1 - radarStyle }
                    }
                    AppDestination.SETTINGS -> Unit
                }
            }
            HomeSyncProgressBanner(stage = syncStage, fraction = syncProgress, overall = syncTarget == DataSyncTarget.FULL,
                textage = textageProgress.takeIf { textageSyncing }, fireNet = fireNet.syncProgress)
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            RetainedPage(visible = destination == AppDestination.CATALOG) {
                val versionOptions = remember(state.charts, mode) {
                    buildCatalogVersionOptions(state.charts.filter { it.mode == mode })
                }
                val chartsById = remember(state.charts) { state.charts.associateBy { it.id } }
                val allSongs = remember(state.songGroups, state.charts, mode) {
                    state.songGroups.mapNotNull { group ->
                        val charts = group.chartIds
                            .mapNotNull { chartId -> chartsById[chartId] }
                            .filter { it.mode == mode }
                        if (charts.isEmpty()) {
                            null
                        } else {
                            SongGroup(
                                key = group.key,
                                title = group.title,
                                subtitle = group.subtitle,
                                genre = group.genre,
                                composer = group.composer,
                                version = group.version,
                                sourceLabel = group.sourceLabel,
                                charts = charts,
                                textageIndex = charts.filter { it.version == group.version }
                                    .maxWithOrNull(preferredChartOrder)?.textageIndex,
                            )
                        }
                    }
                }
                val tableIndex = fireNet.snapshot?.index
                val selection = results
                val resultMatches = if (selection.active) key(mode, scores, tableIndex, selection) {
                    produceState<Set<String>?>(null, state.charts) {
                        value = withContext(Dispatchers.Default) {
                            state.charts.asSequence().filter { chart ->
                                if (chart.mode != mode) return@filter false
                                val match = if (selection.lamps.isNotEmpty() || selection.grades.isNotEmpty()) scores.match(chart) else null
                                val score = match?.score
                                val lamp = if (match?.unmatched == false && score == null) 0 else score?.clearFlag
                                val grade = score?.exScore?.let { djRate(it, chart.notes) }
                                val groups = if (selection.table == null) emptyMap()
                                    else tableIndex?.ratings(chart, tableIndex.match(chart)).orEmpty()
                                selection.matches(lamp, grade, groups)
                            }.map { it.id }.toSet()
                        }
                    }.value
                } else null
                val filteredSongs = remember(
                    results.active, resultMatches,
                    allSongs,
                    favoriteSongKeys,
                    favoriteFilter,
                    query,
                    selectedVersions,
                    selectedLevels,
                    selectedTypes,
                    searchGenreEnabled,
                    searchTitleEnabled,
                    searchComposerEnabled,
                ) {
                    val versions = selectedVersions.toSet()
                    val levels = selectedLevels.toSet()
                    allSongs.mapNotNull { song ->
                        if (!favoriteFilter.matches(song.key in favoriteSongKeys)) return@mapNotNull null
                        val matchingCharts = song.charts.filter {
                            (!results.active || resultMatches?.contains(it.id) == true) &&
                                it.matchesCatalogFilters(versions, levels, selectedTypes)
                        }
                        val searchText = buildList {
                            if (searchGenreEnabled) add(song.genre)
                            if (searchTitleEnabled) {
                                add(song.title)
                                add(song.subtitle)
                            }
                            if (searchComposerEnabled) add(song.composer)
                        }.joinToString(" ")
                        if (matchingCharts.isEmpty()) {
                            null
                        } else if (
                            query.isNotBlank() &&
                            !searchText.contains(query, ignoreCase = true)
                        ) {
                            null
                        } else {
                            val representative = matchingCharts.maxWithOrNull(preferredChartOrder) ?: matchingCharts.first()
                            song.copy(
                                version = representative.version,
                                textageIndex = representative.textageIndex,
                                charts = matchingCharts
                                    .groupBy { it.difficulty }
                                    .values
                                    .map { sameDifficulty ->
                                        sameDifficulty.maxWithOrNull(
                                            preferredChartOrder,
                                        ) ?: sameDifficulty.first()
                                    }
                                    .sortedWith(compareBy<IidxChart> { difficultyOrder(it.difficulty) }.thenBy { it.level }),
                            )
                        }
                    }
                }
                val songs = remember(filteredSongs, sortOrder, versionOptions) {
                    val versionOrder = versionOptions.associate { it.value to it.order }
                    sortCatalogSongs(filteredSongs, sortOrder, SongGroup::title, SongGroup::key,
                        { versionOrder[it.version] ?: Int.MAX_VALUE }, SongGroup::textageIndex)
                }
                val selectedSearchDimensionCount = listOf(
                    searchGenreEnabled,
                    searchTitleEnabled,
                    searchComposerEnabled,
                ).count { it }
                val searchDimensions = buildList {
                    if (searchTitleEnabled) add("曲名")
                    if (searchComposerEnabled) add("曲师")
                    if (searchGenreEnabled) add("曲风")
                }
                val searchPlaceholder = when (searchDimensions.size) {
                    1 -> "搜索${searchDimensions.first()}"
                    2 -> "搜索${searchDimensions.joinToString("或")}"
                    else -> "搜索${searchDimensions[0]}、${searchDimensions[1]}或${searchDimensions[2]}"
                }
                val movingSongKey = LocalBrowseMotion.current?.movingSongKey
                val movingIndex = remember(songs, movingSongKey) { songs.indexOfFirst { it.key == movingSongKey } }
                Column(modifier.fillMaxSize()) {
                    Column(Modifier.browseCatalogChrome()) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text(searchPlaceholder, color = Muted) },
                                shape = MaterialTheme.shapes.medium,
                                singleLine = true,
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Text("×", color = Muted, fontSize = 20.sp)
                                        }
                                    }
                                },
                            )
                            IconButton(onClick = { filterExpanded = !filterExpanded }, modifier = Modifier.semantics {
                                contentDescription = if (filterExpanded) "收起曲库筛选" else "展开曲库筛选"
                            }) {
                                FunnelIcon(
                                    if (
                                        filterExpanded || results.active || favoriteFilter != FavoriteFilter.ALL ||
                                        selectedVersions.isNotEmpty() ||
                                        selectedLevels.isNotEmpty() ||
                                        selectedTypes.size < catalogSongTypes.size ||
                                        selectedSearchDimensionCount < 3
                                    ) Purple else Muted,
                                )
                            }
                        }
                        val activeFilterSummary = buildList {
                            if (selectedSearchDimensionCount < 3) add("仅搜索${searchDimensions.joinToString("/")}")
                            addAll(results.summary())
                            if (favoriteFilter != FavoriteFilter.ALL) add("收藏状态：${favoriteFilter.label}")
                            if (selectedVersions.isNotEmpty()) {
                                add("版本 ${versionOptions.filter { it.value in selectedVersions }.joinToString("/") { it.abbreviation }}")
                            }
                            if (selectedLevels.isNotEmpty()) add("LEVEL ${selectedLevels.sorted().joinToString("/")}")
                            if (selectedTypes.size < catalogSongTypes.size) {
                                add("曲目类型：${catalogSongTypes.filter { it in selectedTypes }.joinToString("/") { it.filterLabel() }}")
                            }
                        }.joinToString("，")
                        FilterSummaryRow(activeFilterSummary, filterExpanded, ::resetCatalogFilters)
                        AnimatedVisibility(
                            visible = filterExpanded,
                            enter = if (visualEffectsDisabled) EnterTransition.None else
                                expandVertically(tween(180), expandFrom = Alignment.Top) + fadeIn(tween(120)),
                            exit = if (visualEffectsDisabled) ExitTransition.None else
                                shrinkVertically(tween(180), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
                        ) {
                            CatalogFilterPanel(
                                results = results, onResultsChange = {
                                    results = it
                                    catalogListState.requestScrollToItem(0)
                                },
                                groupOptions = tableIndex?.groupOptions.orEmpty(),
                                favoriteFilter = favoriteFilter,
                                onFavoriteToggle = { favoriteFilter = favoriteFilter.toggle(it) },
                                searchFields = searchDimensions,
                                onSearchFieldToggle = { field ->
                                    when (field) {
                                        "曲风" -> if (!searchGenreEnabled || selectedSearchDimensionCount > 1) searchGenreEnabled = !searchGenreEnabled
                                        "曲名" -> if (!searchTitleEnabled || selectedSearchDimensionCount > 1) searchTitleEnabled = !searchTitleEnabled
                                        "曲师" -> if (!searchComposerEnabled || selectedSearchDimensionCount > 1) searchComposerEnabled = !searchComposerEnabled
                                    }
                                },
                                types = selectedTypes,
                                onTypeToggle = { type ->
                                    val next = toggleCatalogSongType(selectedTypes, type)
                                    includeDeleted = ArcadeStatus.DELETED in next
                                    includeConsumer = ArcadeStatus.CONSUMER_ONLY in next
                                    includeCurrent = ArcadeStatus.CURRENT in next
                                },
                                levels = selectedLevels.toSet(),
                                onLevelToggle = { selectedLevels = if (it in selectedLevels) selectedLevels - it else selectedLevels + it },
                                versions = selectedVersions.toSet(),
                                versionOptions = versionOptions,
                                onVersionToggle = { selectedVersions = if (it in selectedVersions) selectedVersions - it else selectedVersions + it },
                                onClearLevels = { selectedLevels = emptyList() },
                                onClearVersions = { selectedVersions = emptyList() },
                                visualEffectsDisabled = visualEffectsDisabled,
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${songs.size} 首曲目 · $mode", color = Muted,
                                style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                            Text("排序：", color = Muted, fontSize = 11.sp)
                            Box {
                                TextButton(onClick = { sortMenuExpanded = true }) {
                                    Text("${sortOrder.dimension.label()} ▾", color = Purple, fontSize = 11.sp)
                                }
                                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                    CatalogSortDimension.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.label(), color = if (option == sortOrder.dimension) Purple else Ink,
                                                fontWeight = if (option == sortOrder.dimension) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = { selectSortOrder(sortOrder.withDimension(option)) },
                                        )
                                    }
                                }
                            }
                            TextButton(onClick = { selectSortOrder(sortOrder.reversed()) }) {
                                Text(if (sortOrder.descending) "降序 ↓" else "升序 ↑", color = Purple, fontSize = 11.sp)
                            }
                        }
                    }
                    if (results.active && resultMatches == null) {
                        InlineStatus("正在筛选谱面…", loading = true,
                            modifier = Modifier.padding(horizontal = 20.dp))
                    } else if (songs.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("没有找到匹配曲目", style = MaterialTheme.typography.titleMedium, color = Ink)
                                Spacer(Modifier.height(8.dp))
                                Text("试试其他关键词，或重置筛选", style = MaterialTheme.typography.bodySmall, color = Muted)
                                TextButton(onClick = {
                                    query = ""
                                    resetCatalogFilters()
                                }) {
                                    Text("清除筛选")
                                }
                            }
                        }
                    }
                    if (songs.isNotEmpty()) LazyColumn(Modifier.fillMaxWidth().weight(1f), state = catalogListState) {
                        itemsIndexed(songs, key = { _, song -> song.key }) { index, song ->
                            SongGroupRow(
                                song = song,
                                isFavorite = song.key in favoriteSongKeys,
                                onToggleFavorite = { onToggleFavoriteSong(song.key) },
                                scores = scores,
                                onOpenSong = onOpenSong,
                                onOpenChart = onOpenChart,
                                onCopyText = onCopyText,
                                modifier = Modifier.browseCatalogItem(song.key, aboveSelected = index < movingIndex)
                                    .padding(horizontal = 18.dp, vertical = 5.dp),
                            )
                        }
                        item { Spacer(Modifier.height(18.dp)) }
                    }
                }
            }
            if (destination == AppDestination.HISTORY) Column {
                tabState.SaveableStateProvider(scoresSource.name) {
                    ScoreHistoryScreen(
                        source = scoresSource,
                        fireNet = fireNet,
                        state = state,
                        favoriteSongKeys = favoriteSongKeys,
                        bjmHistory = bjmHistory,
                        bjmIndex = bjmIndex,
                        onLogin = onLogin,
                        onOpenSong = { chart ->
                            onOpenSongFromRecord(chart, scoresSource)
                        },
                        visualEffectsDisabled = visualEffectsDisabled,
                        modifier = modifier,
                    )
                }
            }
            if (destination == AppDestination.RADAR) {
                tabState.SaveableStateProvider("radar") {
                    PlayerRadarScreen(radarSource, radarStyle, state, bjmIndex, fireNet, visualEffectsDisabled) { chart ->
                        onOpenSongFromRecord(chart, radarSource)
                    }
                }
            }
            if (destination == AppDestination.SETTINGS) {
                UpdateSettingsScreen(
                    visualEffectsDisabled = visualEffectsDisabled,
                    onVisualEffectsDisabledChange = onVisualEffectsDisabledChange,
                    enabled = autoUpdateEnabled,
                    onEnabledChange = onAutoUpdateEnabledChange,
                    textageError = textageError,
                    textageLastSyncAt = textageLastSyncAt,
                    bjmMusicLastSyncAt = bjmMusicLastSyncAt,
                    bjmScoresLastSyncAt = bjmScoresLastSyncAt,
                    syncTarget = syncTarget,
                    bjmUser = state.bjmUser,
                    onBjmLogin = onLogin,
                    onBjmLogout = onLogoutBjm,
                    onCheckForUpdates = onCheckForUpdates,
                    updateChecking = updateChecking,
                    onOpenGithub = onOpenGithub,
                    onFullDataSync = onFullDataSync,
                    onSyncTextage = onSyncTextage,
                    onSyncBjmMusic = onSyncBjmMusic,
                    onSyncBjmScores = onSyncBjmScores,
                    onClearChartCache = onClearChartCache,
                )
            }
        }
        if (!showingDetail) NavigationBar(containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets(0, 0, 0, 0)) {
            AppDestination.entries.forEach { tab ->
                NavigationBarItem(selected = destination == tab, onClick = { onNavigate(tab) },
                    icon = { Text(tab.glyph, fontSize = 23.sp) }, label = { Text(tab.label) })
            }
        }
    }
}

private fun CatalogSortDimension.label(): String = when (this) {
    CatalogSortDimension.TITLE -> "曲名"
    CatalogSortDimension.VERSION -> "版本"
}

internal fun displayTitle(title: String, sourceLabel: String): String =
    listOf(title.trim(), sourceLabel.trim()).filter { it.isNotBlank() }.joinToString(" ")

internal data class SongGroup(
    val key: String,
    val title: String,
    val subtitle: String,
    val genre: String,
    val composer: String,
    val version: String,
    val sourceLabel: String,
    val charts: List<IidxChart>,
    val textageIndex: Int? = null,
)
