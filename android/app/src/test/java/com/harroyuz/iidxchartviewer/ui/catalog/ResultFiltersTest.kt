package com.harroyuz.iidxchartviewer.ui.catalog

import com.harroyuz.iidxchartviewer.data.remote.firenet.TableMetric
import org.junit.Assert.*
import org.junit.Test

class ResultFiltersTest {
    private val tiers = mapOf(TableMetric.NC to "地力B", TableMetric.HC to "地力A", TableMetric.AAA to "S+")

    @Test fun selectingAnotherTableReplacesOnlyTheTableCondition() {
        val start = ResultFilters(lamps = listOf(4, 5), grades = listOf("AA"))
        val nc = start.toggleGroup(TableMetric.NC, "地力B").toggleGroup(TableMetric.NC, "地力C")
        assertTrue(nc.matches(5, "AA", tiers))
        val hc = nc.toggleGroup(TableMetric.HC, "地力B")
        assertEquals(listOf("地力B"), hc.groups)
        assertFalse(hc.matches(5, "AA", tiers))
        val selected = hc.toggleGroup(TableMetric.HC, "地力A")
        assertTrue(selected.matches(4, "AA", tiers))
        assertFalse(selected.matches(4, "AAA", tiers))
        assertFalse(selected.matches(1, "AA", tiers))
        assertEquals(start, selected.toggleGroup(TableMetric.HC, "地力B").toggleGroup(TableMetric.HC, "地力A"))
    }

    @Test fun unknownResultsAreExcludedOnlyWhenTheCorrespondingFilterIsSet() {
        assertTrue(ResultFilters().matches(null, null, emptyMap()))
        assertFalse(ResultFilters(lamps = listOf(0)).matches(null, null, emptyMap()))
        assertTrue(ResultFilters(lamps = listOf(0)).matches(0, null, emptyMap()))
        assertFalse(ResultFilters(grades = listOf("F")).matches(1, null, emptyMap()))
        assertFalse(ResultFilters().toggleGroup(TableMetric.AAA, "S+").matches(7, "AAA", emptyMap()))
    }
}
