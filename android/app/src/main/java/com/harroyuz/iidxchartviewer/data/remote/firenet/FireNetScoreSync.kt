package com.harroyuz.iidxchartviewer.data.remote.firenet

import org.json.JSONArray
import org.json.JSONObject

private val commonFields = arrayOf("musicId", "chartType", "musicTitle", "notes", "level")
internal enum class ScoreFeed(val label: String, val fields: Array<String>) {
    HISTORY("历史记录", commonFields + arrayOf("id", "sourcePlatform", "exScore", "cflg", "mnum", "occurredAt")),
    BESTS("最佳成绩", commonFields + arrayOf("bestScore", "bestCflg", "minMnum", "scoreUpdatedAt", "latestPlayedAt",
        "bestScoreSourcePlatform", "bestCflgSourcePlatform", "minMnumSourcePlatform", "projectionUpdatedAt"));

    fun source(row: JSONObject): String {
        val field = when {
            this == HISTORY -> "sourcePlatform"
            !row.isNull("bestScoreSourcePlatform") -> "bestScoreSourcePlatform"
            !row.isNull("bestCflgSourcePlatform") -> "bestCflgSourcePlatform"
            else -> "minMnumSourcePlatform"
        }
        return if (row.isNull(field)) "" else row.getString(field)
    }

    fun key(row: JSONObject): String = if (this == HISTORY) row.get("id").toString() else
        "${row.getInt("musicId")}:${row.getInt("chartType")}"

    fun time(row: JSONObject): Long {
        val field = when {
            this == HISTORY -> "occurredAt"
            !row.isNull("scoreUpdatedAt") -> "scoreUpdatedAt"
            else -> "latestPlayedAt"
        }
        return fireNetTimestamp(row.optString(field)) ?: Long.MIN_VALUE
    }

    fun same(a: JSONObject, b: JSONObject) = fields.all { a.opt(it) == b.opt(it) || (a.isNull(it) && b.isNull(it)) }
}

private typealias ReadPage = (ScoreFeed, String?, Int?, Int) -> JSONObject
private fun JSONArray.rows() = List(length(), ::getJSONObject)
private fun List<JSONObject>.json() = JSONArray().also { array -> forEach(array::put) }

private data class MergedPages(val rows: List<JSONObject>, val verified: Set<String>, val complete: Boolean)

/** Keep the fetched prefix. Only reuse the cached tail after unchanged rows from every
 * cached source, passing their timestamp ties and accounting for the server's row count. */
private fun mergePages(feed: ScoreFeed, old: List<JSONObject>, first: JSONObject, next: (Int) -> JSONObject): MergedPages {
    val cached = old.associateBy(feed::key)
    val missingSources = old.mapTo(mutableSetOf(), feed::source)
    val received = linkedMapOf<String, JSONObject>()
    var additions = 0
    var boundary = Long.MAX_VALUE
    var page = 0
    var response = first
    val total = first.getInt("totalElements")
    while (true) {
        check(total == response.getInt("totalElements")) { "成绩列表已变化，请重新同步" }
        val content = response.getJSONArray("content")
        var tail = Long.MAX_VALUE
        for (i in 0 until content.length()) {
            val row = JSONObject(content.getJSONObject(i), feed.fields)
            val key = feed.key(row)
            check(received.put(key, row) == null) { "成绩分页重复，请重新同步" }
            tail = feed.time(row)
            val previous = cached[key]
            if (previous == null) additions++
            else if (feed.same(row, previous) && missingSources.remove(feed.source(row))) {
                boundary = minOf(boundary, tail)
            }
        }
        page++
        if (page >= response.getInt("totalPages")) {
            check(received.size == total) { "成绩分页不完整" }
            return MergedPages(received.values.toList(), received.keys, true)
        }
        check(content.length() > 0 && received.size < total) { "成绩分页不完整" }
        if (cached.isNotEmpty() && missingSources.isEmpty() && tail < boundary && cached.size + additions == total) {
            return MergedPages((cached + received).values.toList(), received.keys, false)
        }
        response = next(page)
    }
}

// The catalog of source filters exposed by Firenet. Unrecognized sources discovered in
// the unfiltered feed are also retained; no source enumeration is required on normal syncs.
private val historySources = listOf("FIRENET", "BJMANIA", "KONAMI", "FERVIDEX", "MAOMANI", "XEPHER", "SUGARNET",
    "ASPHYXIA", "ARCANA", "PLUGIN", "MANUAL")

private fun syncHistory(old: List<JSONObject>, read: ReadPage): List<JSONObject> {
    val feed = ScoreFeed.HISTORY
    val first = read(feed, null, null, 0)
    fun full() = mergePages(feed, emptyList(), first) { read(feed, null, null, it) }.rows
    if (old.isEmpty() || first.getInt("totalElements") == 0) return full()
    val partitions = old.groupBy(feed::source)
    val known = partitions.keys + first.getJSONArray("content").rows().map(feed::source)
    if ("" in known) return mergePages(feed, old, first) { read(feed, null, null, it) }.rows
    val result = mutableListOf<JSONObject>()
    val total = first.getInt("totalElements")
    for (source in known + historySources) {
        // A newly imported source can sit entirely behind the global first page.
        if (source !in known && result.size == total) break
        val page = read(feed, source, null, 0)
        val merged = mergePages(feed, partitions[source].orEmpty(), page) { read(feed, source, null, it) }
        if (merged.rows.any { feed.source(it) != source }) return full()
        result.addAll(merged.rows)
    }
    return if (result.size == total && result.distinctBy(feed::key).size == total) result else full()
}

internal fun syncScoreSnapshot(owner: String, cache: JSONObject?, read: (ScoreFeed, String?, Int?, Int) -> JSONObject): JSONObject {
    // Pre-incremental snapshots lack provenance and cannot provide safe per-source boundaries.
    val previous = cache?.takeIf { it.optInt("syncVersion") == 1 && it.optString("owner") == owner }
    val oldHistory = previous?.getJSONArray("history")?.rows().orEmpty()
    val history = syncHistory(oldHistory, read)
    val oldBests = previous?.getJSONArray("bests")?.rows().orEmpty()
    val feed = ScoreFeed.BESTS
    fun page(n: Int) = read(feed, null, null, n)
    val first = page(0)
    val bests = mergePages(feed, oldBests, first, ::page)
    val rows = if (bests.complete) bests.rows else {
        // A backdated play, hide or deletion can change a lamp/BP without moving the
        // chart's best EX achievement to the front of the aggregate endpoint.
        val oldById = oldHistory.associateBy(ScoreFeed.HISTORY::key).toMutableMap()
        val affected = mutableSetOf<Int>()
        for (row in history) {
            val old = oldById.remove(ScoreFeed.HISTORY.key(row))
            if (old == null || !ScoreFeed.HISTORY.same(old, row)) {
                if (feed.key(row) !in bests.verified) affected.add(row.getInt("musicId"))
                if (old != null && feed.key(old) !in bests.verified) affected.add(old.getInt("musicId"))
            }
        }
        for (old in oldById.values) if (feed.key(old) !in bests.verified) affected.add(old.getInt("musicId"))
        if (affected.size >= first.getInt("totalPages")) {
            mergePages(feed, emptyList(), first, ::page).rows
        } else {
            val result = bests.rows.filterTo(mutableListOf()) { it.getInt("musicId") !in affected }
            for (id in affected) {
                fun songPage(n: Int) = read(feed, null, id, n)
                val refreshed = mergePages(feed, emptyList(), songPage(0), ::songPage).rows
                check(refreshed.all { it.getInt("musicId") == id }) { "最佳成绩的曲目不匹配，请重新同步" }
                result.addAll(refreshed)
            }
            if (result.size == first.getInt("totalElements")) result else mergePages(feed, emptyList(), first, ::page).rows
        }
    }
    val sortedHistory = history.map { it to ScoreFeed.HISTORY.time(it) }
        .sortedWith(compareByDescending<Pair<JSONObject, Long>> { it.second }.thenByDescending { it.first.optLong("id") })
        .map { it.first }
    return JSONObject().put("syncVersion", 1).put("owner", owner).put("updatedAt", System.currentTimeMillis())
        .put("history", sortedHistory.json())
        .put("bests", rows.json())
}
