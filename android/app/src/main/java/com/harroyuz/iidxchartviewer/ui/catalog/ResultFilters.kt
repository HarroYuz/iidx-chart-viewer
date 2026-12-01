package com.harroyuz.iidxchartviewer.ui.catalog

import com.harroyuz.iidxchartviewer.data.remote.firenet.TableMetric
import com.harroyuz.iidxchartviewer.ui.components.clearFlagDetailName
import java.io.Serializable

internal data class ResultFilters(
    val lamps: List<Int> = emptyList(),
    val grades: List<String> = emptyList(),
    val table: TableMetric? = null,
    val groups: List<String> = emptyList(),
) : Serializable {
    val active get() = lamps.isNotEmpty() || grades.isNotEmpty() || groups.isNotEmpty()

    fun toggleGroup(metric: TableMetric, group: String): ResultFilters {
        val next = if (metric == table) groups.toggled(group) else listOf(group)
        return copy(table = metric.takeIf { next.isNotEmpty() }, groups = next)
    }

    fun matches(lamp: Int?, grade: String?, ratings: Map<TableMetric, String>): Boolean =
        (lamps.isEmpty() || lamp in lamps) && (grades.isEmpty() || grade in grades) &&
            (groups.isEmpty() || ratings[table] in groups)

    fun summary(): List<String> = buildList {
        if (lamps.isNotEmpty()) add("Clear ${lamps.joinToString("/", transform = ::clearFlagDetailName)}")
        if (grades.isNotEmpty()) add("EX ${grades.joinToString("/")}")
        if (table != null && groups.isNotEmpty()) add("${table.title} ${groups.joinToString("/")}")
    }
}

internal fun <T> List<T>.toggled(value: T): List<T> = if (value in this) this - value else this + value
