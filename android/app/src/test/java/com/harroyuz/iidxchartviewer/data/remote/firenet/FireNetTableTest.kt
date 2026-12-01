package com.harroyuz.iidxchartviewer.data.remote.firenet

import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import org.junit.Assert.*
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Test

class FireNetTableTest {
    private val spa = IidxChart("id", "Test Song", mode = "SP", difficulty = "A", level = 11, notes = 1000, version = "")
    private val nc = TableEntry(4, 3, 11, 1000, "TEST SONG", TableMetric.NC, "地力D")
    private val aaa = nc.copy(metric = TableMetric.AAA, rating = "A")

    @Test fun selectOnlyTheRequestedOfficialTableFamilies() {
        assertEquals(TableSpec("SP", 11, TableMetric.HC), TableSpec.fromTitle("WENHUO SP★11 HC"))
        assertEquals(TableSpec("DP", 4, TableMetric.AAA), TableSpec.fromTitle("PPI AAA DP★4"))
        assertNull(TableSpec.fromTitle("WENHUO SP★11 EC"))
        assertNull(TableSpec.fromTitle("BPI★11 AAA"))
    }

    private fun FireNetTableIndex.forChart(chart: IidxChart) = ratings(chart, match(chart))

    @Test fun matchesTextageDirectlyAndChecksModeLevelAndNotes() {
        val index = FireNetTableIndex(listOf(nc, aaa, nc.copy(chartType = 8, rating = "DP")))
        val expected = mapOf(TableMetric.NC to nc.rating, TableMetric.AAA to aaa.rating)
        assertEquals(expected, index.forChart(spa.copy(title = "Ｔｅｓｔ–Song")))
        assertEquals(mapOf(TableMetric.NC to "DP"), index.forChart(spa.copy(mode = "DP")))
        for (chart in listOf(spa.copy(title = "别名"), spa.copy(notes = 999),
            spa.copy(level = 12), spa.copy(difficulty = "H"))) assertNull(index.match(chart))
    }

    @Test fun catalogDisambiguatesByArtistAndIncludesChartsOutsideTheTables() {
        val items = JSONArray("""[
            {"musicId":4,"title":"Test Song","artist":"First","charts":[{"chartType":2,"level":11,"notes":1000}]},
            {"musicId":5,"title":"Test Song","artist":"Second","charts":[{"chartType":3,"level":11,"notes":1000}]}
        ]""")
        val index = FireNetTableIndex(emptyList(), parseFireNetCatalog(items))
        assertNull(index.match(spa.copy(composer = "First")))
        val chart = spa.copy(difficulty = "H", composer = "First")
        assertEquals(FireNetChartKey(4, 2), index.match(chart))
        assertTrue(index.forChart(chart).isEmpty())
    }

    @Test fun matchesConfirmedSpellingByNameWithoutAnExternalId() {
        val index = FireNetTableIndex(listOf(nc.copy(title = "CODE:0", musicId = 567)))
        assertEquals(FireNetChartKey(567, 3), index.match(spa.copy(title = "CODE:Ø")))
    }

    @Test fun radarUsesHundredthsAndVerifiesTheSelectedChart() {
        val detail = JSONObject("""{"chartType":3,"notes":1000,"level":11,
            "radar":{"notes":12525,"peak":4300,"scratch":0,"soflan":500,"charge":325,"chord":19999}}""")
        val key = FireNetChartKey(4, 3)
        assertEquals(listOf(125.25f,43f,0f,5f,3.25f,199.99f), parseFireNetRadar(detail,key,1000,11)?.values)
        assertNull(parseFireNetRadar(detail,key,1001,11))
        assertNull(parseFireNetRadar(detail,key.copy(type=2),1000,11))
        detail.getJSONObject("radar").remove("chord")
        assertNull(parseFireNetRadar(detail,key,1000,11))
    }

    @Test fun exportV2UsesOnlyTheGroupAndDecodesSongTitle() {
        val table = org.json.JSONObject("""{
            "format":"iidx-pro-difficulty-table","version":2,"playStyle":"DP","title":"PPI AAA DP★11",
            "groups":[{"name":"A+","charts":[
                {"musicId":45,"chartType":8,"title":"Song &amp; Mix","level":11,"notes":1000,
                 "difficultyValue":0.123456,"label":"0.12"}
            ]}]
        }""")
        val entry = parseTable(table, TableSpec("DP", 11, TableMetric.AAA)).single()
        assertEquals("A+", entry.rating)
        assertEquals("Song & Mix", entry.title)
        assertEquals(1000, entry.notes)
    }

    @Test fun ambiguousTitlesAndContradictoryGroupMembershipStayUnmatched() {
        val index = FireNetTableIndex(listOf(nc, nc.copy(musicId = 5), aaa, aaa.copy(rating = "B")))
        assertNull(index.match(spa))
        assertEquals(mapOf(TableMetric.NC to nc.rating), FireNetTableIndex(listOf(nc, aaa, aaa.copy(rating = "B"))).forChart(spa))
    }
}
