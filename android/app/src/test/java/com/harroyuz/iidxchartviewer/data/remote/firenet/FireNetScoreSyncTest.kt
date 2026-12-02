package com.harroyuz.iidxchartviewer.data.remote.firenet

import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class FireNetScoreSyncTest {
    private fun play(id: Int, source: String, time: Int = id, music: Int = id) = JSONObject()
        .put("id", id).put("musicId", music).put("chartType", 3).put("sourcePlatform", source)
        .put("occurredAt", Instant.ofEpochSecond(time.toLong()).toString()).put("exScore", 100)

    private fun best(id: Int, source: String, time: Int = id) = JSONObject()
        .put("musicId", id).put("chartType", 3).put("bestScoreSourcePlatform", source)
        .put("scoreUpdatedAt", Instant.ofEpochSecond(time.toLong()).toString()).put("bestCflg", 5)

    private data class Request(val feed: ScoreFeed, val source: String?, val music: Int?, val page: Int)
    private class Server(val history: MutableList<JSONObject>, val bests: MutableList<JSONObject>) {
        val requests = mutableListOf<Request>()
        fun sync(cache: JSONObject? = null, owner: String = "player"): JSONObject {
            requests.clear()
            return syncScoreSnapshot(owner, cache) { feed, source, music, page ->
                requests.add(Request(feed, source, music, page))
                val rows = (if (feed == ScoreFeed.HISTORY) history else bests)
                    .filter { (source == null || feed.source(it) == source) && (music == null || it.getInt("musicId") == music) }
                    .sortedByDescending(feed::time)
                JSONObject().put("totalElements", rows.size).put("totalPages", (rows.size + 2) / 3)
                    .put("content", JSONArray(rows.drop(3 * page).take(3)))
            }
        }
    }

    private fun server() = Server(
        (1..30).map { play(it, if (it > 15) "FIRENET" else "BJMANIA") }.toMutableList(),
        (1..30).map { best(it, if (it % 2 == 0) "FIRENET" else "BJMANIA") }.toMutableList()
    )

    @Test fun stopsEachSourceAtItsOwnBoundaryAndRefreshesAffectedBest() {
        val api = server()
        val old = api.sync()
        api.history.add(play(31, "BJMANIA", 16, music = 1))
        api.bests.first().put("bestCflg", 7)
        val result = parseScores(api.sync(old))
        assertEquals(31, result.history.size)
        assertTrue(result.history.any { it.recordId == "31" })
        assertEquals(7, result.bests.single { it.key.musicId == 1 }.lamp)
        assertEquals(listOf(null, "FIRENET", "BJMANIA"),
            api.requests.filter { it.feed == ScoreFeed.HISTORY }.map { it.source })
        assertEquals(listOf(null, 1), api.requests.filter { it.feed == ScoreFeed.BESTS }.map { it.music })
    }

    @Test fun walksPastOlderSourceInMixedBestsAndAcrossTimestampTies() {
        val api = server()
        api.bests.replaceAll { row ->
            val id = row.getInt("musicId")
            best(id, if (id > 18) "FIRENET" else "BJMANIA", if (id in 14..18) 18 else id)
        }
        val old = api.sync()
        api.bests.single { it.getInt("musicId") == 14 }.put("bestCflg", 7)
        val result = parseScores(api.sync(old))
        assertEquals(7, result.bests.single { it.key.musicId == 14 }.lamp)
        assertEquals((0..5).toList(), api.requests.filter { it.feed == ScoreFeed.BESTS }.map { it.page })
    }

    @Test fun findsBackfillsAndNewSourcesBelowTheFirstGlobalPageAndPrunesDeletes() {
        val api = server()
        val old = api.sync()
        api.history.add(play(101, "MAOMANI", 0))
        api.history.add(play(102, "BJMANIA", 0))
        api.history.removeAll { it.getInt("id") == 20 }
        val snapshot = api.sync(old)
        val result = parseScores(snapshot)
        assertEquals(api.history.map { it.getInt("id").toString() }.toSet(), result.history.map { it.recordId }.toSet())
        assertEquals(1, api.requests.count { it.feed == ScoreFeed.HISTORY && it.source == null })
        val second = parseScores(api.sync(snapshot))
        assertEquals(result.history, second.history)
        assertEquals(5, api.requests.size)
    }

    @Test fun lampOnlyBestUsesItsRecordedOrigin() {
        val api = server()
        api.bests.first().apply {
            remove("bestScoreSourcePlatform")
            put("bestCflgSourcePlatform", "BJMANIA")
        }
        val old = api.sync()
        val result = parseScores(api.sync(old))
        assertEquals(5, result.bests.single { it.key.musicId == 1 }.lamp)
        assertEquals(1, api.requests.count { it.feed == ScoreFeed.BESTS })
    }

    @Test fun legacyOrOtherOwnersCacheCannotStopAnInitialDownload() {
        val api = server()
        val old = api.sync()
        api.history.first().put("exScore", 500)
        val other = parseScores(api.sync(old, "other"))
        assertEquals("other", other.owner)
        assertEquals(500, other.history.last().ex)
        assertEquals(20, api.requests.size)
        old.remove("syncVersion")
        assertEquals(500, parseScores(api.sync(old)).history.last().ex)
        assertEquals(20, api.requests.size)
    }

    @Test fun incompleteRepeatedOrChangingPagesCannotReplaceSnapshot() {
        val cache = server().sync()
        val before = cache.toString()
        for (failure in listOf("missing", "duplicate", "count changed")) {
            assertThrows(IllegalStateException::class.java) {
                syncScoreSnapshot("player", cache) { _, _, _, page ->
                    val rows = when {
                        page == 0 || failure == "duplicate" -> listOf(play(1, "FIRENET"))
                        failure == "missing" -> emptyList()
                        else -> listOf(play(2, "FIRENET"))
                    }
                    JSONObject().put("totalPages", 2)
                        .put("totalElements", if (failure == "count changed" && page == 1) 3 else 2)
                        .put("content", JSONArray(rows))
                }
            }
        }
        assertEquals(before, cache.toString())
    }
}
