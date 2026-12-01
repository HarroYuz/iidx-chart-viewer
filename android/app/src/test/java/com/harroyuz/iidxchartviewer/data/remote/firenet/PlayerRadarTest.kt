package com.harroyuz.iidxchartviewer.data.remote.firenet

import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.score.*
import kotlinx.coroutines.runBlocking
import com.harroyuz.iidxchartviewer.ui.history.radarScoreLabel
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PlayerRadarTest {
    private fun radar(notes: Float, peak: Float) = ChartRadar(listOf(notes, peak, 0f, 0f, 0f, 0f))

    @Test fun ranksUniqueSongsPerAxisAndUsesOnlyFirstTenForTheCurrentValue() {
        val plays = (1..25).map { RadarPlay(it, 3, "song $it", 11, 1000, 1000, radar(it.toFloat(), 1f)) }
        val alt = plays.last().copy(type = 4, radar = radar(2f, 100f))
        val result = rankPersonalRadar(plays + alt + plays.first().copy(ex = 2001))
        val notes = result.rankings.getValue(RadarAxis.NOTES)
        assertEquals((25 downTo 1).toList(), notes.map { it.musicId })
        assertEquals(3, notes.first().type)
        assertEquals(4, result.rankings.getValue(RadarAxis.PEAK).first().type)
        assertEquals(10.25f, result.axes.values.first())
        assertEquals(0.05f, rankPersonalRadar(plays.take(1)).axes.values.first())
    }

    @Test fun outsideUsesTheSelectedStyleAndMatchesExhaustiveRanking() = runBlocking {
        val bests = (0 until 66).map { i ->
            FireNetScore(FireNetChartKey(i / 2, 2 + i % 2), "song", 10, 1000,
                2000 - i, 5, 1, "")
        }
        val data = bests.associate { row ->
            val n = (row.key.musicId + 1) * row.key.type.toFloat()
            row.key to radar(n, 90f)
        }
        val bounds = bests.associate { row ->
            val r = data.getValue(row.key)
            row.key to RadarMaximum(r.dominantAxis, (r.values.max() * 100).toInt(), 10, 1000)
        }
        val full = rankPersonalRadar(bests.map { s ->
            RadarPlay(s.key.musicId, s.key.type, s.title, s.level, s.ex!!, s.notes, data.getValue(s.key), s.lamp, s.bp)
        }).rankings.getValue(RadarAxis.NOTES)
        val counted = full.take(10).mapTo(mutableSetOf()) { it.musicId }
        val otherStyle = bests.first().copy(key = FireNetChartKey(1000, 8))
        val result = outsideTopTen(bests + otherStyle, 0, RadarAxis.NOTES, counted, bounds,
            { row -> data.getValue(row.key) }, { _, _, preview -> preview?.let { assertEquals(full.drop(10).take(it.size), it) } })
        assertEquals(23, result.size)
        assertEquals(full.drop(10), result)
    }

    @Test fun paginationChecksMissingAndRepeatedPagesBeforeSaving() {
        fun page(vararg ids: Int) = JSONObject().put("totalElements", 3).put("totalPages", 2)
            .put("content", JSONArray(ids.map { JSONObject().put("id", it) }))
        val rows = collectScorePages({ if (it == 0) page(1,2) else page(3) }, arrayOf("id")) { it.get("id").toString() }
        assertEquals(3, rows.length())
        assertThrows(IllegalArgumentException::class.java) {
            collectScorePages({ if (it == 0) page(1,2) else page(2) }, arrayOf("id")) { it.get("id").toString() }
        }
    }

    @Test fun officialRadarUsesDimensionKeysAndPreservesScoreFields() {
        val rows = JSONArray()
        val details = JSONArray()
        for (axis in RadarAxis.entries.reversed()) {
            rows.put(JSONObject().put("key", axis.name.lowercase()).put("value", axis.ordinal + 1.5))
            details.put(JSONObject().put("key", axis.name.lowercase()).put("entries", JSONArray()
                .put(JSONObject().put("musicId", 123).put("title", "test").put("chartType", 8).put("radarValue", 123.45)
                    .put("exScore", 5).put("notes", 3).put("clearFlag", 5).put("missCount", 2)
                    .put("latestPlayedAt", "2026-11-30T00:00:00Z"))))
        }
        val result = parsePlayerRadar(JSONObject().put("dimensions", rows).put("dimensionDetails", details), 1)
        assertEquals(1.5f, result.axes.values.first())
        val entry = result.rankings.getValue(RadarAxis.NOTES).single()
        assertEquals(5, entry.clearFlag)
        assertEquals(2, entry.missCount)
        assertNotNull(entry.time)
        assertEquals("123.45 (83.33%)", radarScoreLabel(entry.hundredths, entry.ex, entry.notes))
    }

    @Test fun fullOfficialListIsSortedAndIncludesSongsBeyondTwenty() {
        val entries = JSONArray((1..32).map { id ->
            JSONObject().put("musicId", id).put("chartType", 3).put("radarValue", id)
        })
        val dimensions = JSONArray(RadarAxis.entries.map { JSONObject().put("key", it.name).put("value", 8) })
        val details = JSONArray().put(JSONObject().put("key", "NOTES").put("entries", entries))
        val parsed = parsePlayerRadar(JSONObject().put("dimensions", dimensions).put("dimensionDetails", details), 0)
        assertEquals((32 downTo 1).toList(), parsed.rankings.getValue(RadarAxis.NOTES).map { it.musicId })
    }

    @Test fun displaysScoreRateWithoutLosingDecimalPlacesOrInventingMissingValues() {
        assertEquals("100.00 (100.00%)", radarScoreLabel(10000, 800, 400))
        assertEquals("0.01 (16.67%)", radarScoreLabel(1, 1, 3))
        assertEquals("0.01 (—)", radarScoreLabel(1, null, 100))
        assertEquals("0.01 (—)", radarScoreLabel(1, 1, 0))
    }
}
