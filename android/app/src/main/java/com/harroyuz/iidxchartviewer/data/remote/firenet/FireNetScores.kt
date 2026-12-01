package com.harroyuz.iidxchartviewer.data.remote.firenet

import com.harroyuz.iidxchartviewer.data.text.decodeHtmlEntities
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.score.radarRankingOrder
import com.harroyuz.iidxchartviewer.domain.score.PlayerRadar
import com.harroyuz.iidxchartviewer.domain.score.RadarEntry
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

internal data class FireNetScore(val key: FireNetChartKey, val title: String, val level: Int, val notes: Int,
    val ex: Int?, val lamp: Int?, val bp: Int?, val time: String, val recordId: String? = null)
internal data class FireNetScores(val owner: String, val updatedAt: Long, val bests: List<FireNetScore>,
    val history: List<FireNetScore>)

internal fun fireNetTimestamp(value: String): Long? = try {
    java.time.Instant.parse(value).toEpochMilli()
} catch (_: java.time.DateTimeException) { null }

private fun JSONObject.number(key: String): Int? = if (isNull(key)) null else getInt(key)

internal fun parseScores(data: JSONObject): FireNetScores {
    fun read(rows: JSONArray, best: Boolean) = (0 until rows.length()).map { i ->
        val row = rows.getJSONObject(i)
        val id = row.getInt("musicId")
        val timeKey = if (best && !row.isNull("scoreUpdatedAt")) "scoreUpdatedAt" else if (best) "latestPlayedAt" else "occurredAt"
        FireNetScore(FireNetChartKey(id, row.getInt("chartType")), if (row.isNull("musicTitle")) "#$id" else decodeHtmlEntities(row.getString("musicTitle")),
            row.optInt("level"), row.optInt("notes"), row.number(if (best) "bestScore" else "exScore"),
            row.number(if (best) "bestCflg" else "cflg"), row.number(if (best) "minMnum" else "mnum"),
            if (row.isNull(timeKey)) "" else row.getString(timeKey),
            if (row.isNull("id")) null else row.get("id").toString())
    }
    return FireNetScores(data.getString("owner"), data.getLong("updatedAt"),
        read(data.getJSONArray("bests"), true), read(data.getJSONArray("history"), false))
}

internal fun collectScorePages(get: (Int) -> JSONObject, fields: Array<String>, key: (JSONObject) -> String): JSONArray {
    val rows = JSONArray()
    val seen = HashSet<String>()
    var page = 0
    var total: Int? = null
    do {
        val response = get(page)
        val count = response.getInt("totalElements")
        require(total == null || total == count) { "成绩列表已变化，请重新同步" }
        total = count
        val content = response.getJSONArray("content")
        for (i in 0 until content.length()) {
            val item = content.getJSONObject(i)
            require(seen.add(key(item))) { "成绩分页重复，请重新同步" }
            rows.put(JSONObject(item, fields))
        }
        page++
        require(content.length() > 0 || rows.length() == count) { "成绩分页不完整" }
    } while (page < response.getInt("totalPages"))
    require(rows.length() == total) { "成绩库下载不完整" }
    return rows
}

internal fun parsePlayerRadar(data: JSONObject, style: Int): PlayerRadar {
    val dimensions = data.getJSONArray("dimensions")
    val details = data.getJSONArray("dimensionDetails")
    fun byAxis(array: JSONArray) = (0 until array.length()).map(array::getJSONObject)
        .associateBy { it.getString("key").lowercase().replace("-", "") }
    val values = byAxis(dimensions)
    val panels = byAxis(details)
    val axes = RadarAxis.entries.map { values.getValue(it.name.lowercase()).getDouble("value").toFloat() }
    val lists = RadarAxis.entries.associateWith { axis ->
        val items = panels[axis.name.lowercase()]?.getJSONArray("entries") ?: JSONArray()
        (0 until items.length()).map { i ->
            val entry = items.getJSONObject(i)
            val id = entry.getInt("musicId")
            RadarEntry(id, entry.getInt("chartType"), decodeHtmlEntities(entry.optString("title", "#$id")),
                entry.optInt("level"), entry.number("exScore"), (entry.getDouble("radarValue") * 100).roundToInt(),
                entry.optInt("notes"), entry.number("clearFlag"), entry.number("missCount"),
                fireNetTimestamp(entry.optString("latestPlayedAt")))
        }.filter { it.type / 5 == style }.sortedWith(radarRankingOrder).distinctBy { it.musicId }
    }
    return PlayerRadar(ChartRadar(axes), lists)
}
