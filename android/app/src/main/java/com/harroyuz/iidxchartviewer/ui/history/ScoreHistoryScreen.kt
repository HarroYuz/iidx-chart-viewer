package com.harroyuz.iidxchartviewer.ui.history

import com.harroyuz.iidxchartviewer.ui.components.ScoreSource
import androidx.compose.runtime.setValue
import com.harroyuz.iidxchartviewer.domain.catalog.FavoriteFilter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.key
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.domain.model.BjmIndex
import com.harroyuz.iidxchartviewer.domain.model.BjmScore
import com.harroyuz.iidxchartviewer.domain.model.IidxAppState
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.ArcadeStatus
import com.harroyuz.iidxchartviewer.domain.catalog.buildCatalogVersionOptions
import com.harroyuz.iidxchartviewer.domain.catalog.catalogSongTypes
import com.harroyuz.iidxchartviewer.domain.catalog.toggleCatalogSongType
import com.harroyuz.iidxchartviewer.domain.score.matchesHistoryCatalogFilters
import com.harroyuz.iidxchartviewer.ui.catalog.FilterSummaryRow
import com.harroyuz.iidxchartviewer.ui.catalog.ResultFilters
import com.harroyuz.iidxchartviewer.ui.catalog.CatalogFilterPanel
import com.harroyuz.iidxchartviewer.ui.catalog.FunnelIcon
import com.harroyuz.iidxchartviewer.ui.catalog.filterLabel
import com.harroyuz.iidxchartviewer.ui.components.ScoreResult
import com.harroyuz.iidxchartviewer.ui.theme.Background
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import com.harroyuz.iidxchartviewer.ui.theme.Outline
import com.harroyuz.iidxchartviewer.ui.theme.Purple

@Composable
internal fun ScoreHistoryScreen(
    source: ScoreSource,
    fireNet: FireNetRepository,
    state: IidxAppState,
    favoriteSongKeys: Set<String>,
    bjmHistory: List<BjmScore>,
    bjmIndex: BjmIndex,
    onLogin: () -> Unit,
    onOpenSong: (IidxChart) -> Unit,
    visualEffectsDisabled: Boolean,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedDate by rememberSaveable { mutableStateOf<String?>(null) }
    var calendarMonth by rememberSaveable { mutableStateOf(historyMonthKey(System.currentTimeMillis())) }
    val listState = rememberLazyListState()
    var filterExpanded by rememberSaveable { mutableStateOf(false) }
    var results by rememberSaveable { mutableStateOf(ResultFilters()) }
    var favoriteFilter by rememberSaveable { mutableStateOf(FavoriteFilter.ALL) }
    var searchFields by rememberSaveable { mutableStateOf(listOf("曲名", "曲师", "曲风")) }
    var selectedVersions by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var selectedLevels by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var selectedTypeNames by rememberSaveable { mutableStateOf(catalogSongTypes.map { it.name }) }
    val selectedTypes = selectedTypeNames.map(ArcadeStatus::valueOf).toSet()
    val orderedSearchFields = listOf("曲名", "曲师", "曲风").filter { it in searchFields }
    val searchPlaceholder = when (orderedSearchFields.size) {
        1 -> "搜索${orderedSearchFields.first()}"
        2 -> "搜索${orderedSearchFields.joinToString("或")}"
        else -> "搜索${orderedSearchFields[0]}、${orderedSearchFields[1]}或${orderedSearchFields[2]}"
    }
    val versionOptions = remember(state.charts) { buildCatalogVersionOptions(state.charts) }
    fun resetFilters() {
        results = ResultFilters()
        favoriteFilter = FavoriteFilter.ALL
        searchFields = listOf("曲名", "曲师", "曲风")
        selectedVersions = emptyList()
        selectedLevels = emptyList()
        selectedTypeNames = catalogSongTypes.map { it.name }
        selectedDate = null
    }
    val user = if (source == ScoreSource.BJM) state.bjmUser?.let { it.name.ifBlank { it.id } } else fireNet.username
    val fireScores = fireNet.scores?.takeIf { source == ScoreSource.FIRENET && it.owner == user }
    val index = fireNet.snapshot?.index
    val history = key(source, user) {
        produceState<List<HistoryItem>?>(null, state, bjmIndex, bjmHistory, fireScores, index) {
            value = withContext(Dispatchers.Default) {
                when {
                    user == null -> emptyList()
                    source == ScoreSource.BJM -> bjmHistoryItems(state, bjmIndex, bjmHistory, index)
                    else -> fireNetHistoryItems(state.charts, index, fireScores?.history.orEmpty())
                }
            }
        }.value
    }
    val matchingHistory = remember(history, results, favoriteSongKeys, favoriteFilter, query, searchFields, selectedVersions, selectedLevels, selectedTypes) {
        val fields = searchFields.toSet()
        val versions = selectedVersions.toSet()
        val levels = selectedLevels.toSet()
        history.orEmpty().filter { record ->
            matchesHistoryCatalogFilters(record.chart, record.music, query, fields, versions, levels, selectedTypes,
                favoriteSongKeys, favoriteFilter) && results.matches(record.lamp, record.grade, record.groups)
        }
    }
    val historyCountByDate = remember(matchingHistory) { matchingHistory.groupingBy { it.date }.eachCount() }
    val filteredHistory = remember(matchingHistory, selectedDate) {
        matchingHistory.filter { selectedDate == null || it.date == selectedDate }
    }
    val activeSummary = buildList {
        addAll(results.summary())
        if (favoriteFilter != FavoriteFilter.ALL) add("收藏状态：${favoriteFilter.label}")
        if (searchFields.size < 3) add("仅搜索${orderedSearchFields.joinToString("/")}")
        if (selectedTypes.size < catalogSongTypes.size) add("曲目类型：${catalogSongTypes.filter { it in selectedTypes }.joinToString("/") { it.filterLabel() }}")
        if (selectedLevels.isNotEmpty()) add("LEVEL ${selectedLevels.sorted().joinToString("/")}")
        if (selectedVersions.isNotEmpty()) add("版本 ${versionOptions.filter { it.value in selectedVersions }.joinToString("/") { it.abbreviation }}")
        selectedDate?.let { add("日期 $it") }
    }.joinToString("，")
    LaunchedEffect(results, favoriteFilter, query, selectedDate, searchFields, selectedVersions, selectedLevels, selectedTypes) {
        listState.scrollToItem(0)
    }

    Column(modifier.fillMaxSize().background(Background)) {
        HorizontalDivider(color = Outline)
        if (user == null) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("请先登录 ${source.label}", color = Ink, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(14.dp))
                if (source == ScoreSource.FIRENET) Text("可在设置中登录", color = Muted)
                else OutlinedButton(onClick = onLogin) {
                    Text("登录 BJM", color = Purple, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "$user · ${history?.size ?: 0} 条历史记录",
                        color = Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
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
                        contentDescription = if (filterExpanded) "收起历史筛选" else "展开历史筛选"
                    }) {
                        FunnelIcon(if (filterExpanded || activeSummary.isNotBlank()) Purple else Muted)
                    }
                }
                FilterSummaryRow(activeSummary, filterExpanded, ::resetFilters)
                AnimatedVisibility(
                    visible = filterExpanded,
                    enter = if (visualEffectsDisabled) EnterTransition.None else
                        expandVertically(tween(180), expandFrom = Alignment.Top) + fadeIn(tween(120)),
                    exit = if (visualEffectsDisabled) ExitTransition.None else
                        shrinkVertically(tween(180), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
                ) {
                    CatalogFilterPanel(
                        results = results, onResultsChange = { results = it }, groupOptions = index?.groupOptions.orEmpty(),
                        favoriteFilter = favoriteFilter,
                        onFavoriteToggle = { favoriteFilter = favoriteFilter.toggle(it) },
                        searchFields = orderedSearchFields,
                        onSearchFieldToggle = { field ->
                            if (field !in searchFields) searchFields = searchFields + field
                            else if (searchFields.size > 1) searchFields = searchFields - field
                        },
                        types = selectedTypes,
                        onTypeToggle = { selectedTypeNames = toggleCatalogSongType(selectedTypes, it).map { type -> type.name } },
                        levels = selectedLevels.toSet(),
                        onLevelToggle = { selectedLevels = if (it in selectedLevels) selectedLevels - it else selectedLevels + it },
                        versions = selectedVersions.toSet(),
                        versionOptions = versionOptions,
                        onVersionToggle = { selectedVersions = if (it in selectedVersions) selectedVersions - it else selectedVersions + it },
                        onClearLevels = { selectedLevels = emptyList() },
                        onClearVersions = { selectedVersions = emptyList() },
                        visualEffectsDisabled = visualEffectsDisabled,
                        dateSummary = selectedDate?.substringAfter('-') ?: "全部",
                        dateContent = {
                            HistoryCalendar(
                                month = calendarMonth,
                                selectedDate = selectedDate,
                                recordCounts = historyCountByDate,
                                onMonthChange = { calendarMonth = it },
                                onDateSelected = { date ->
                                    selectedDate = date
                                    date?.let { calendarMonth = it.substring(0, 7) }
                                },
                            )
                        },
                    )
                }
                Text("${filteredHistory.size} 条记录", color = Muted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                if (filteredHistory.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(when {
                                source == ScoreSource.FIRENET && fireScores == null -> fireNet.status ?: "尚未同步 Firenet 成绩"
                                history == null -> "正在加载历史成绩…"
                                history.isEmpty() -> "暂无历史成绩"
                                else -> "没有匹配的历史记录"
                            }, color = Muted, fontSize = 14.sp)
                            if (source == ScoreSource.FIRENET && fireScores == null) {
                                TextButton(onClick = fireNet::refreshScores, enabled = !fireNet.busy) { Text("同步成绩") }
                            }
                            if (query.isNotBlank() || activeSummary.isNotBlank()) TextButton(onClick = {
                                query = ""
                                resetFilters()
                            }) { Text("清除筛选") }
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxWidth().weight(1f),
                        state = listState,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 18.dp),
                    ) {
                        items(filteredHistory, key = { it.key }) { record ->
                            ScoreListRow(record.title, record.subtitle, record.difficulty, record.mode, record.level,
                                record.time?.let(::formatBjmHistoryTime), onClick = record.chart?.let { { onOpenSong(it) } }) {
                                ScoreResult(record.lamp, record.bp, record.ex, record.notes)
                            }
                        }
                    }
                }
            }
        }
    }

}
