package com.harroyuz.iidxchartviewer.data.remote.firenet

import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.score.radarRankingOrder
import com.harroyuz.iidxchartviewer.domain.score.RadarEntry
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import kotlin.math.roundToInt

internal data class RadarMaximum(val axis: RadarAxis, val hundredths: Int, val level: Int, val notes: Int)

internal fun catalogMaxima(items: JSONArray): Map<FireNetChartKey, RadarMaximum> {
    data class Raw(val key: FireNetChartKey, val axis: RadarAxis, val value: Double, val notes: Int, val level: Int)
    val candidates = buildList {
        for (i in 0 until items.length()) {
            val song = items.getJSONObject(i)
            val charts = song.optJSONArray("charts") ?: continue
            for (j in 0 until charts.length()) {
                val chart = charts.getJSONObject(j)
                val dimension = chart.optString("radarDominantDimension").replace("-", "")
                val axis = RadarAxis.entries.find { it.name.equals(dimension, ignoreCase = true) } ?: continue
                val value = chart.optDouble("radarDominantValue")
                if (value.isFinite() && value > 0) add(Raw(FireNetChartKey(song.getInt("musicId"), chart.getInt("chartType")),
                    axis, value, chart.optInt("notes"), chart.optInt("level")))
            }
        }
    }
    val scale = if (candidates.any { it.value > 200 }) 1 else 100
    return candidates.associate { it.key to RadarMaximum(it.axis, (it.value * scale).roundToInt(), it.level, it.notes) }
        .filterValues { it.hundredths in 1..20000 }
}

/** A chart cannot contribute more on any axis than its strongest dimension times its EX rate. */
internal suspend fun outsideTopTen(
    scores: List<FireNetScore>, style: Int, axis: RadarAxis, counted: Set<Int>,
    maxima: Map<FireNetChartKey, RadarMaximum>, load: suspend (FireNetScore) -> ChartRadar?,
    progress: (Int, Int, List<RadarEntry>?) -> Unit,
): List<RadarEntry> {
    data class Candidate(val score: FireNetScore, val ceiling: Int)
    val bySong = mutableMapOf<Int, RadarEntry>()
    val pending = mutableListOf<Candidate>()
    fun contribution(score: FireNetScore, base: Int) = (base.toLong() * requireNotNull(score.ex) / (2L * score.notes)).toInt()
    fun record(score: FireNetScore, value: Int) {
        val row = RadarEntry(score.key.musicId, score.key.type, score.title, score.level, score.ex, value,
            score.notes, score.lamp, score.bp, fireNetTimestamp(score.time))
        val old = bySong[row.musicId]
        if (old == null || radarRankingOrder.compare(row, old) < 0) bySong[row.musicId] = row
    }
    for (score in scores) {
        if (score.key.type / 5 != style || score.key.musicId in counted || score.notes <= 0 ||
            (score.ex ?: 0).toLong() !in 1..(2L * score.notes)) continue
        val max = maxima[score.key]?.takeIf { it.level == score.level && it.notes == score.notes }
        val bound = contribution(score, max?.hundredths ?: 20000)
        if (max?.axis == axis) record(score, bound) else pending.add(Candidate(score, bound))
    }
    val sorted = pending.sortedByDescending { it.ceiling }
    var checked = 0
    var published = 0
    for (batch in sorted.chunked(4)) {
        // Only a better chart of this same song can make a lookup unnecessary.
        val relevant = batch.filter { it.ceiling >= (bySong[it.score.key.musicId]?.hundredths ?: 0) }
        val results = coroutineScope { relevant.map { candidate -> async { candidate.score to load(candidate.score) } }.awaitAll() }
        for ((score, chart) in results) {
            if (chart != null) record(score, contribution(score, (chart.values[axis.ordinal] * 100).roundToInt()))
        }
        checked += batch.size
        var prefix: List<RadarEntry>? = null
        if (checked == batch.size || checked % 32 == 0) {
            // Future rows cannot overtake this prefix, even when the next upper bound ties.
            val nextCeiling = sorted.getOrNull(checked)?.ceiling ?: -1
            val confirmed = bySong.values.filter { it.hundredths > nextCeiling }
            if (confirmed.size > published) {
                prefix = confirmed.sortedWith(radarRankingOrder)
                published = confirmed.size
            }
        }
        progress(checked, sorted.size, prefix)
    }
    return bySong.values.sortedWith(radarRankingOrder)
}
