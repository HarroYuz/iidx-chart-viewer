package com.harroyuz.iidxchartviewer.ui.history

import com.harroyuz.iidxchartviewer.ui.components.ScoreSourceButton
import com.harroyuz.iidxchartviewer.ui.components.ScoreSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.harroyuz.iidxchartviewer.ui.components.ScoreResult
import com.harroyuz.iidxchartviewer.data.remote.bjm.BjmChartMetadataRepository
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetChartKey
import com.harroyuz.iidxchartviewer.domain.model.BjmIndex
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.IidxAppState
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.score.*
import com.harroyuz.iidxchartviewer.ui.catalog.RadarPlot
import com.harroyuz.iidxchartviewer.ui.catalog.radarColor
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Outline
import com.harroyuz.iidxchartviewer.ui.components.AppTopBar
import com.harroyuz.iidxchartviewer.ui.components.PlayStyleButton
import com.harroyuz.iidxchartviewer.ui.components.InlineStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private fun decimal(value: Float) = String.format(Locale.ROOT, "%.2f", value)

@Composable
internal fun PlayerRadarScreen(source: ScoreSource, select: (ScoreSource) -> Unit, state: IidxAppState,
    bjmIndex: BjmIndex, repo: FireNetRepository, effectsDisabled: Boolean, onOpenSong: (IidxChart) -> Unit) {
    var style by rememberSaveable { mutableIntStateOf(0) }
    var axis by rememberSaveable { mutableStateOf(RadarAxis.NOTES) }
    var retry by remember { mutableIntStateOf(0) }
    val owner = if (source == ScoreSource.BJM) state.bjmUser?.id else repo.username
    var expanded by rememberSaveable(source, owner, style, axis) { mutableStateOf(false) }
    var outsideRetry by remember(source, owner, style, axis) { mutableIntStateOf(0) }
    val snapshot = repo.scores?.takeIf { it.owner == owner && source == ScoreSource.FIRENET }
    val tableIndex = repo.snapshot?.index
    val resolveChart by key(source, state.charts, state.songGroups, bjmIndex.songMusicIds, tableIndex) {
        produceState<((RadarEntry) -> IidxChart?)?>(null) {
            value = withContext(Dispatchers.Default) {
                if (source == ScoreSource.FIRENET) {
                    val charts = fireNetChartCandidates(state.charts, tableIndex)
                    val resolve = { entry: RadarEntry ->
                        recordChart(charts[FireNetChartKey(entry.musicId, entry.type)], entry.level, entry.notes)
                    }
                    resolve
                } else {
                    val charts = buildBjmHistoryChartIndex(state, bjmIndex)
                    val resolve = { entry: RadarEntry ->
                        recordChart(charts["${entry.musicId}:${entry.type / 5}:${entry.type % 5}"], entry.level, entry.notes)
                    }
                    resolve
                }
            }
        }
    }
    val context = LocalContext.current.applicationContext
    val bjm = remember(context) { BjmChartMetadataRepository(context) }
    val bjmScores = if (source == ScoreSource.BJM) state.bjmScores else emptyList()
    var radar by remember(source, owner, style, snapshot, bjmScores) { mutableStateOf<PlayerRadar?>(null) }
    var error by remember(source, owner, style, snapshot, bjmScores) { mutableStateOf<String?>(null) }
    LaunchedEffect(source, owner, style, snapshot, bjmScores, retry) {
        if (owner == null) return@LaunchedEffect
        error = null
        try {
            radar = if (source == ScoreSource.FIRENET) repo.playerRadar(owner, style, snapshot?.updatedAt ?: 0)
            else withContext(Dispatchers.Default) {
                val played = bjmScores.filter { it.playStyle == style && it.exScore > 0 }
                val refs = if (played.isEmpty()) emptyMap() else bjm.scoreRadars()
                val songs = state.bjmMusic.associateBy { it.musicId }
                val eligible = played.mapNotNull { score ->
                    val notes = score.sourceNoteCount ?: return@mapNotNull null
                    if (!score.matchesChartNotes(notes)) return@mapNotNull null
                    val chart = refs[score.key] ?: return@mapNotNull null
                    val song = songs[score.musicId]
                    val type = score.playStyle * 5 + score.noteId
                    RadarPlay(score.musicId, type, song?.title ?: "#${score.musicId}",
                        song?.levels?.getOrNull(type)?.toIntOrNull() ?: 0, score.exScore, notes, chart,
                        score.clearFlag, score.missCount, score.time)
                }
                check(played.isEmpty() || eligible.isNotEmpty()) { "暂无可核对 NOTE 数和谱面雷达的 BJM 成绩，请在设置中同步 BJM 成绩表" }
                rankPersonalRadar(eligible)
            }
        } catch (cancel: CancellationException) { throw cancel }
        catch (failure: Exception) { error = failure.message ?: "雷达加载失败" }
    }

    // Some server versions only return the ten counting songs. Use the full best-score
    // snapshot and the matching Firenet chart radars for candidates outside that list.
    val official = radar
    val top = official?.rankings?.get(axis).orEmpty()
    val counted = remember(top) { top.mapTo(mutableSetOf()) { it.musicId } }
    val hasCandidates = remember(snapshot, style, counted, source) {
        source == ScoreSource.FIRENET && (snapshot?.bests?.any {
            it.key.type / 5 == style && it.key.musicId !in counted && it.notes > 0 && (it.ex ?: 0).toLong() in 1..2L * it.notes
        } ?: (top.size >= 10))
    }
    val needsOutside = expanded && hasCandidates
    var confirmed by remember(source, owner, snapshot, style, axis, official) { mutableStateOf(emptyList<RadarEntry>()) }
    var additional by remember(source, owner, snapshot, style, axis, official) { mutableStateOf<List<RadarEntry>?>(null) }
    var progress by remember(owner, snapshot, style, axis, source) { mutableStateOf("") }
    var extraError by remember(owner, snapshot, style, axis, source) { mutableStateOf<String?>(null) }
    LaunchedEffect(needsOutside, snapshot, owner, style, axis, outsideRetry, official) {
        if (!needsOutside || owner == null || snapshot == null || additional != null) return@LaunchedEffect
        extraError = null
        progress = ""
        try {
            additional = repo.outside(snapshot, style, axis, counted) { done, total, prefix ->
                if (prefix != null) confirmed = prefix
                progress = "正在核对候选谱面 $done / $total"
            }
        } catch (cancel: CancellationException) { throw cancel }
        catch (failure: Exception) { extraError = failure.message ?: "分表外排名加载失败" }
    }

    val entries = remember(top, expanded, additional, confirmed) {
        if (expanded) (top + (additional ?: confirmed)).sortedWith(radarRankingOrder) else top.take(10)
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar("雷达") {
            ScoreSourceButton(source, select)
            Spacer(Modifier.width(6.dp))
            PlayStyleButton(if (style == 0) "SP" else "DP") { style = 1 - style }
        }
        val listState = key(source, owner, style, axis) { rememberLazyListState() }
        LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(vertical = 4.dp)) {
            if (owner == null) item { InlineStatus("请在设置中登录 ${source.label}", modifier = Modifier.padding(horizontal = 16.dp)) }
            else if (official == null) item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    InlineStatus(error ?: "正在加载雷达…", loading = error == null)
                    if (error != null) TextButton(onClick = { retry++ }) { Text("重试") }
                }
            } else {
                item {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadarPlot(official.axes, effectsDisabled, Modifier.weight(0.43f), "用户雷达图")
                        RadarDimensionSelector(official.axes, axis, { axis = it }, Modifier.weight(0.57f))
                    }
                }
                if (entries.isEmpty() && !needsOutside) item {
                    InlineStatus("暂无排名", modifier = Modifier.padding(horizontal = 16.dp))
                }
                items(entries.size) { index ->
                    val entry = entries[index]
                    val chart = resolveChart?.invoke(entry)
                    ScoreListRow(entry.title, null, difficultyCode(entry.type % 5), if (entry.type < 5) "SP" else "DP",
                        entry.level, entry.time?.let(::formatBjmHistoryTime), rank = index + 1,
                        onClick = chart?.let { { onOpenSong(it) } }) {
                        ScoreResult(entry.clearFlag, entry.missCount, entry.ex, entry.notes,
                            radarScoreLabel(entry.hundredths, entry.ex, entry.notes))
                    }
                }
                if (!expanded && (top.size > 10 || hasCandidates)) item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        OutlinedButton(onClick = { expanded = true }) { Text("加载剩余曲目") }
                    }
                }
                if (needsOutside && additional.isNullOrEmpty()) item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        val loading = snapshot != null && additional == null && extraError == null
                        InlineStatus(when {
                            snapshot == null -> "请先同步 Firenet 成绩表"
                            loading -> progress.ifEmpty { "正在核对分表外成绩…" }
                            else -> extraError ?: "没有更多曲目"
                        }, loading = loading)
                        if (snapshot == null) TextButton(onClick = repo::refreshScores, enabled = !repo.busy) { Text("同步成绩") }
                        if (extraError != null) TextButton(onClick = { outsideRetry++ }) { Text("重试") }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarDimensionSelector(radar: ChartRadar, selected: RadarAxis, onSelect: (RadarAxis) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        RadarAxis.entries.chunked(3).forEach { axes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                axes.forEach { axis ->
                    val color = radarColor(axis)
                    val active = axis == selected
                    Surface(selected = active, onClick = { onSelect(axis) }, modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = if (active) color.copy(alpha = .10f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (active) color else Outline)) {
                        Column(Modifier.heightIn(min = 46.dp).padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(axis.label, color = color, fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold)
                            Text(decimal(radar.values[axis.ordinal]), color = Ink, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
        Text("TOTAL  ${decimal(radar.values.sum())}", modifier = Modifier.align(Alignment.End),
            color = Ink, style = MaterialTheme.typography.titleSmall)
    }
}
