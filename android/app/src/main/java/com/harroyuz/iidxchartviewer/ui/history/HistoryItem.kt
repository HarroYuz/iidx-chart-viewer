package com.harroyuz.iidxchartviewer.ui.history

import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetChartKey
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetScore
import com.harroyuz.iidxchartviewer.data.remote.firenet.TableMetric
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetTableIndex
import com.harroyuz.iidxchartviewer.data.remote.firenet.fireNetTimestamp
import com.harroyuz.iidxchartviewer.domain.catalog.preferredChartOrder
import com.harroyuz.iidxchartviewer.domain.model.*
import com.harroyuz.iidxchartviewer.domain.score.*
import com.harroyuz.iidxchartviewer.ui.catalog.displayTitle

internal data class HistoryItem(
    val key: String, val chart: IidxChart?, val music: HistoryMusicInfo?, val title: String, val subtitle: String?,
    val mode: String, val difficulty: String, val level: Int?, val time: Long?,
    val lamp: Int?, val bp: Int?, val ex: Int?, val notes: Int,
    val groups: Map<TableMetric, String>, val grade: String? = ex?.let { djRate(it, notes) },
) {
    val date = time?.let(::bjmHistoryRecordDate).orEmpty()
}

internal fun bjmHistoryItems(state: IidxAppState, index: BjmIndex, scores: List<BjmScore>, tables: FireNetTableIndex?): List<HistoryItem> {
    val charts = buildBjmHistoryChartIndex(state, index)
    val musicById = state.bjmMusic.associate { it.musicId to HistoryMusicInfo(it.title, it.plainTitle, it.genre, it.artist) }
    val groupsByChart = mutableMapOf<String, Map<TableMetric, String>>()
    return scores.map { score ->
        val target = resolveBjmHistoryTarget(score, charts[score.key].orEmpty())
        val song = target.navigationChart
        val chart = target.compatibleChart
        val music = musicById[score.musicId]
        HistoryItem(bjmHistoryRecordKey(score), song, music,
            song?.let { displayTitle(it.title, it.sourceLabel) } ?: music?.title?.takeIf(String::isNotBlank) ?: "未知曲目",
            song?.subtitle?.takeIf(String::isNotBlank), if (score.playStyle == 1) "DP" else "SP",
            difficultyCode(score.noteId), chart?.level, score.time, score.clearFlag,
            score.missCount.takeIf { chart != null }, score.exScore, chart?.notes ?: 0,
            chart?.let { groupsByChart.getOrPut(it.id) { tables?.ratings(it, tables.match(it)).orEmpty() } }.orEmpty(),
            score.sourceNoteCount?.let { djRate(score.exScore, it) })
    }
}

internal fun fireNetHistoryItems(charts: List<IidxChart>, index: FireNetTableIndex?, scores: List<FireNetScore>): List<HistoryItem> {
    if (scores.isEmpty()) return emptyList()
    val candidates = fireNetChartCandidates(charts, index)
    return scores.mapIndexed { i, score ->
        val chart = recordChart(candidates[score.key], score.level, score.notes)
        val song = index?.songsById?.get(score.key.musicId)
        val music = HistoryMusicInfo(score.title, song?.titles.orEmpty().joinToString(" "), song?.genre.orEmpty(),
            song?.artist.orEmpty(), score.level.takeIf { it > 0 })
        HistoryItem(score.recordId ?: "legacy-$i", chart, music, score.title, null,
            if (score.key.type < 5) "SP" else "DP", difficultyCode(score.key.type % 5), music.recordedLevel,
            fireNetTimestamp(score.time), score.lamp, score.bp, score.ex, score.notes,
            index?.ratings(score.key, score.level, score.notes).orEmpty())
    }
}

internal fun fireNetChartCandidates(charts: List<IidxChart>, index: FireNetTableIndex?): Map<FireNetChartKey, List<IidxChart>> {
    if (index == null) return emptyMap()
    val candidates = mutableMapOf<FireNetChartKey, MutableList<IidxChart>>()
    for (chart in charts) {
        val key = index.match(chart) ?: continue
        candidates.getOrPut(key) { mutableListOf() }.add(chart)
    }
    return candidates
}

internal fun recordChart(candidates: List<IidxChart>?, level: Int, notes: Int): IidxChart? =
    candidates.orEmpty().filter {
        (level <= 0 || level == it.level) && (notes <= 0 || notes == it.notes)
    }.maxWithOrNull(preferredChartOrder) ?: candidates?.maxWithOrNull(preferredChartOrder)
