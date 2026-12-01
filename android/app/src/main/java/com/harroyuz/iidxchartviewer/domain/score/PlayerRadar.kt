package com.harroyuz.iidxchartviewer.domain.score

import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import kotlin.math.roundToInt

internal data class RadarPlay(val musicId: Int, val type: Int, val title: String, val level: Int,
    val ex: Int, val notes: Int, val radar: ChartRadar,
    val clearFlag: Int? = null, val missCount: Int? = null, val time: Long? = null)

internal data class RadarEntry(val musicId: Int, val type: Int, val title: String, val level: Int,
    val ex: Int?, val hundredths: Int, val notes: Int, val clearFlag: Int?, val missCount: Int?, val time: Long?)

internal data class PlayerRadar(val axes: ChartRadar, val rankings: Map<RadarAxis, List<RadarEntry>>)

internal val radarRankingOrder = compareByDescending<RadarEntry> { it.hundredths }.thenBy { it.musicId }.thenBy { it.type }

internal fun rankPersonalRadar(plays: List<RadarPlay>): PlayerRadar {
    val rankings = RadarAxis.entries.associateWith { axis ->
        plays.asSequence().filter { it.notes > 0 && it.ex.toLong() in 1..2L * it.notes }
            .map { play ->
                val base = (play.radar.values[axis.ordinal] * 100).roundToInt()
                val value = (base.toLong() * play.ex / (2L * play.notes)).toInt()
                RadarEntry(play.musicId, play.type, play.title, play.level, play.ex, value,
                    play.notes, play.clearFlag, play.missCount, play.time)
            }
            .sortedWith(radarRankingOrder)
            .distinctBy { it.musicId }.toList()
    }
    val axes = RadarAxis.entries.map { axis ->
        (rankings.getValue(axis).take(10).sumOf { it.hundredths } / 10) / 100f
    }
    return PlayerRadar(ChartRadar(axes), rankings)
}
