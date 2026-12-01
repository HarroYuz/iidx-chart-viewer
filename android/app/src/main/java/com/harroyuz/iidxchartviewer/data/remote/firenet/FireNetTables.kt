package com.harroyuz.iidxchartviewer.data.remote.firenet

import com.harroyuz.iidxchartviewer.data.text.decodeHtmlEntities
import com.harroyuz.iidxchartviewer.domain.catalog.confirmedCatalogSpelling
import com.harroyuz.iidxchartviewer.domain.catalog.difficultyOrder
import com.harroyuz.iidxchartviewer.domain.catalog.normalizeExactMusicTitle
import com.harroyuz.iidxchartviewer.domain.catalog.normalizeMusicTitle
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import org.json.JSONArray
import org.json.JSONObject

internal enum class TableMetric(val title: String) {
    NC("温火NC表"), HC("温火HC表"), EXHC("温火EXHC表"), AAA("PPI AAA表")
}

internal data class TableSpec(val mode: String, val level: Int, val metric: TableMetric) {
    companion object {
        private val clear = Regex("""WENHUO (SP|DP)★(\d+) (NC|HC|EXHC)""")
        private val score = Regex("""PPI AAA (SP|DP)★(\d+)""")

        fun fromTitle(title: String): TableSpec? {
            val match = clear.matchEntire(title) ?: score.matchEntire(title) ?: return null
            val metric = match.groupValues.getOrNull(3) ?: "AAA"
            return TableSpec(match.groupValues[1], match.groupValues[2].toInt(), TableMetric.valueOf(metric))
        }
    }
}

internal data class TableEntry(
    val musicId: Int, val chartType: Int, val level: Int, val notes: Int,
    val title: String, val metric: TableMetric, val rating: String,
)

internal fun parseTable(table: JSONObject, spec: TableSpec): List<TableEntry> = buildList {
    require(table.getString("format") == "iidx-pro-difficulty-table" && table.getInt("version") == 2)
    require(TableSpec.fromTitle(table.getString("title")) == spec && table.getString("playStyle") == spec.mode)
    val groups = table.getJSONArray("groups")
    for (i in 0 until groups.length()) {
        val group = groups.getJSONObject(i)
        val tier = group.getString("name")
        val charts = group.getJSONArray("charts")
        for (j in 0 until charts.length()) {
            val chart = charts.getJSONObject(j)
            val type = chart.getInt("chartType")
            require(type in (if (spec.mode == "SP") 0..4 else 5..9))
            add(TableEntry(chart.getInt("musicId"), type, chart.optInt("level", spec.level),
                chart.optInt("notes", 0), decodeHtmlEntities(chart.getString("title")), spec.metric, tier))
        }
    }
}

internal data class FireNetChartKey(val musicId: Int, val type: Int)
internal data class CatalogChart(val key: FireNetChartKey, val level: Int, val notes: Int)
internal data class FireNetSong(
    val id: Int, val titles: List<String>, val artist: String, val charts: List<CatalogChart>, val genre: String = "",
)

internal fun parseFireNetCatalog(items: JSONArray): List<FireNetSong> = (0 until items.length()).map { i ->
    val song = items.getJSONObject(i)
    val id = song.getInt("musicId")
    val titles = listOf("title", "englishTitle").filterNot(song::isNull)
        .map { decodeHtmlEntities(song.getString(it)) }.filter(String::isNotBlank)
    val charts = song.optJSONArray("charts") ?: JSONArray()
    FireNetSong(id, titles, if (song.isNull("artist")) "" else decodeHtmlEntities(song.getString("artist")),
        (0 until charts.length()).map { j ->
            val chart = charts.getJSONObject(j)
            CatalogChart(FireNetChartKey(id, chart.getInt("chartType")), chart.optInt("level"), chart.optInt("notes"))
        }, if (song.isNull("genre")) "" else decodeHtmlEntities(song.getString("genre")))
}

private fun groupOrder(name: String): Int {
    val grade = name.removePrefix("地力").removePrefix("个人差")
    val base = "FEDCBAS".indexOf(grade.firstOrNull() ?: ' ')
    if (base < 0) return Int.MAX_VALUE
    return base * 3 + when (grade.drop(1)) { "-" -> 0; "+" -> 2; else -> 1 }
}

internal class FireNetTableIndex(entries: List<TableEntry>, catalog: List<FireNetSong> = emptyList()) {
    val songsById = catalog.associateBy { it.id }
    val groupOptions = entries.groupBy { it.metric }.mapValues { (_, rows) ->
        rows.map { it.rating }.distinct().sortedWith(compareBy({ groupOrder(it) }, { it }))
    }
    private val ratings = entries.groupBy { FireNetChartKey(it.musicId, it.chartType) }
    private val artists = catalog.associate { it.id to normalizeExactMusicTitle(it.artist) }
    private val charts = (catalog.flatMap { it.charts } + entries.map {
        CatalogChart(FireNetChartKey(it.musicId, it.chartType), it.level, it.notes)
    }).distinct().groupBy { it.key }
    private val titles = (catalog.flatMap { song -> song.titles.map { it to song.id } } +
        entries.map { it.title to it.musicId }).distinct()
    private val exact = titleIndex(::normalizeExactMusicTitle)
    private val loose = titleIndex(::normalizeMusicTitle)

    private fun titleIndex(normalize: (String) -> String) = titles.map { normalize(it.first) to it.second }
        .filter { it.first.isNotEmpty() }.groupBy({ it.first }, { it.second })

    fun match(chart: IidxChart): FireNetChartKey? {
        val difficulty = difficultyOrder(chart.difficulty)
        if (difficulty !in 0..4 || (chart.mode != "SP" && chart.mode != "DP")) return null
        val type = difficulty + if (chart.mode == "DP") 5 else 0
        val names = listOf("${chart.title} ${chart.subtitle}".trim(), chart.title).distinct()
        for (name in names) {
            val candidates = exact[normalizeExactMusicTitle(name)]
                ?: confirmedCatalogSpelling(name)?.let { exact[normalizeExactMusicTitle(it)] }
                ?: loose[normalizeMusicTitle(name)] ?: continue
            val artist = normalizeExactMusicTitle(chart.composer)
            val sameArtist = candidates.filter { artist.isNotBlank() && artists[it] == artist }
            return sameArtist.ifEmpty { candidates }.distinct().map { FireNetChartKey(it, type) }
                .filter { key -> charts[key].orEmpty().any { compatible(chart, it.level, it.notes) } }
                .singleOrNull()
        }
        return null
    }

    fun ratings(chart: IidxChart, key: FireNetChartKey?): Map<TableMetric, String> =
        ratings(key, chart.level, chart.notes)

    fun ratings(key: FireNetChartKey?, level: Int, notes: Int): Map<TableMetric, String> = ratings[key].orEmpty()
        .filter { (level <= 0 || level == it.level) && (notes <= 0 || it.notes <= 0 || notes == it.notes) }
        .groupBy { it.metric }.mapNotNull { (metric, matches) ->
            matches.map { it.rating }.distinct().singleOrNull()?.let { metric to it }
        }.toMap()

    private fun compatible(chart: IidxChart, level: Int, notes: Int): Boolean =
        level == chart.level && (notes <= 0 || chart.notes <= 0 || notes == chart.notes)
}

internal fun parseFireNetRadar(chart: JSONObject, key: FireNetChartKey, notes: Int, level: Int): ChartRadar? {
    if (notes <= 0 || chart.optInt("chartType", -1) != key.type ||
        chart.optInt("notes") != notes || chart.optInt("level") != level) return null
    val radar = chart.optJSONObject("radar") ?: return null
    val values = RadarAxis.entries.map { radar.optDouble(it.name.lowercase()).toFloat() / 100f }
    if (values.any { !it.isFinite() || it !in 0f..200f }) return null
    return ChartRadar(values).takeIf { it.available }
}
