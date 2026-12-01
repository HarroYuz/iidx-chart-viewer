package com.harroyuz.iidxchartviewer.ui.components

import com.harroyuz.iidxchartviewer.data.remote.firenet.*
import com.harroyuz.iidxchartviewer.domain.catalog.songGroupKey
import com.harroyuz.iidxchartviewer.domain.model.*
import com.harroyuz.iidxchartviewer.domain.score.withNoteReference
import com.harroyuz.iidxchartviewer.ui.history.fireNetChartCandidates
import com.harroyuz.iidxchartviewer.ui.history.recordChart
import org.junit.Assert.*
import org.junit.Test

class BrowseScoresTest {
    private val chart = IidxChart("a", "Same title", mode = "DP", difficulty = "A", level = 11, notes = 900, version = "")
    private val bjmScore = BjmScore(23, 1, 3, 4, 18, 100, 1500, 0, 0).withNoteReference(900)
    private val bjm = BjmIndex(mapOf(songGroupKey(chart) to 23), mapOf(bjmScore.key to bjmScore))
    private val key = FireNetChartKey(75, 8)
    private val fireScore = FireNetScore(key, chart.title, 11, 900, 1610, 5, 14, "")
    private val index = FireNetTableIndex(emptyList(), listOf(
        FireNetSong(75, listOf(chart.title), "", listOf(CatalogChart(key, 11, 900))),
    ))

    @Test fun sourceOwnsTheScoreEvenWhenIdsDiffer() {
        val bests = mapOf(key to fireScore)
        assertEquals(1500, BrowseScores(ScoreSource.BJM, bjm, index, bests).match(chart).score?.exScore)
        val result = BrowseScores(ScoreSource.FIRENET, bjm, index, bests).match(chart).score
        assertEquals(BrowseScore(5, 14, 1610, null), result)
        assertNull(BrowseScores(ScoreSource.FIRENET, bjm, index, emptyMap()).match(chart).score)
    }

    @Test fun aDifferentRevisionDoesNotAttachItsScoreAndPartialResultsKeepMissingFields() {
        val scores = BrowseScores(ScoreSource.FIRENET, bjm, index, mapOf(key to fireScore.copy(ex = null, bp = null)))
        assertEquals(BrowseScore(5, null, null, null), scores.match(chart).score)
        assertEquals(ChartScoreMatch(unmatched = true), scores.match(chart, notes = 850))
    }

    @Test fun firenetHistoryAndRankingsResolveTheMatchingPlayStyleAndDifficulty() {
        val charts = listOf(chart.copy(mode = "SP"), chart, chart.copy(difficulty = "H"))
        val targets = fireNetChartCandidates(charts, index)
        assertEquals(chart, recordChart(targets[key], 11, 900))
        assertNull(recordChart(targets[FireNetChartKey(23, 8)], 11, 900))
    }
}
