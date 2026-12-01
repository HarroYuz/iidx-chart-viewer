package com.harroyuz.iidxchartviewer.ui.components

import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetChartKey
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetScore
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetTableIndex
import com.harroyuz.iidxchartviewer.data.remote.firenet.fireNetTimestamp
import com.harroyuz.iidxchartviewer.domain.catalog.songGroupKey
import com.harroyuz.iidxchartviewer.domain.model.BjmIndex
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.score.difficultyIndex
import com.harroyuz.iidxchartviewer.domain.score.matchesChartNotes

internal enum class ScoreSource(val label: String) { BJM("BJM"), FIRENET("Firenet") }

internal data class BrowseScore(val clearFlag: Int?, val missCount: Int?, val exScore: Int?, val time: Long?)
internal data class ChartScoreMatch(val score: BrowseScore? = null, val unmatched: Boolean = false)

internal class BrowseScores(
    val source: ScoreSource,
    private val bjm: BjmIndex,
    private val firenet: FireNetTableIndex?,
    private val bests: Map<FireNetChartKey, FireNetScore>,
) {
    fun match(chart: IidxChart, notes: Int = chart.notes): ChartScoreMatch {
        if (source == ScoreSource.BJM) {
            val id = bjm.songMusicIds[songGroupKey(chart)] ?: return ChartScoreMatch()
            val style = if (chart.mode == "DP") 1 else 0
            val score = bjm.scoresByKey["$id:$style:${difficultyIndex(chart.difficulty)}"] ?: return ChartScoreMatch()
            if (!score.matchesChartNotes(notes)) return ChartScoreMatch(unmatched = true)
            return ChartScoreMatch(BrowseScore(score.clearFlag, score.missCount, score.exScore, score.time))
        }
        val score = bests[firenet?.match(chart)] ?: return ChartScoreMatch()
        if ((score.level > 0 && score.level != chart.level) || (score.notes > 0 && score.notes != notes) ||
            (score.ex != null && notes > 0 && score.ex.toLong() !in 0..2L * notes)) return ChartScoreMatch(unmatched = true)
        return ChartScoreMatch(BrowseScore(score.lamp, score.bp, score.ex, fireNetTimestamp(score.time)))
    }
}
