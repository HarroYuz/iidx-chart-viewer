package com.harroyuz.iidxchartviewer.ui.catalog

import com.harroyuz.iidxchartviewer.ui.components.InlineStatus
import com.harroyuz.iidxchartviewer.ui.components.clearFlagColor
import com.harroyuz.iidxchartviewer.data.remote.firenet.TableMetric
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.catalog.initialRadarChart
import com.harroyuz.iidxchartviewer.ui.components.difficultyName
import com.harroyuz.iidxchartviewer.ui.components.difficultyColor
import com.harroyuz.iidxchartviewer.ui.motion.browseReveal
import com.harroyuz.iidxchartviewer.ui.motion.BROWSE_DURATION_MS
import com.harroyuz.iidxchartviewer.ui.theme.CardSurface
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun ChartRadarPanel(
    songKey: String,
    initialDifficulty: String?,
    charts: List<IidxChart>,
    mode: String,
    visualEffectsDisabled: Boolean,
) {
    var selectedId by rememberSaveable(songKey, mode, initialDifficulty) {
        mutableStateOf(initialRadarChart(charts, initialDifficulty)?.id)
    }
    val selected = charts.firstOrNull { it.id == selectedId } ?: initialRadarChart(charts, initialDifficulty)
    val repo = FireNetRepository.get(LocalContext.current)
    val snapshot = repo.snapshot
    val key = remember(snapshot, selected) { selected?.let { snapshot?.index?.match(it) } }
    val ratings = remember(snapshot, selected, key) {
        selected?.let { snapshot?.index?.ratings(it, key) }.orEmpty()
    }
    var radar by remember(selected, key) {
        mutableStateOf(if (key != null && selected != null) repo.recentRadar(key, selected.notes, selected.level) else null)
    }
    var loading by remember(selected, key) { mutableStateOf(false) }
    var failed by remember(selected, key) { mutableStateOf(false) }
    var attempt by remember(selected, key) { mutableStateOf(0) }
    LaunchedEffect(snapshot, selected, key, repo.username, attempt) {
        if (selected == null || key == null) return@LaunchedEffect
        loading = true
        failed = false
        try {
            radar = repo.radar(key, selected.notes, selected.level)
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (_: Exception) {
            failed = true
        } finally {
            loading = false
        }
    }
    Column(
        Modifier.fillMaxWidth().browseReveal(fromBottom = true).background(CardSurface, MaterialTheme.shapes.medium).padding(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("谱面详情", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (charts.isNotEmpty()) {
                SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                    charts.forEachIndexed { index, chart ->
                        SegmentedButton(
                            modifier = Modifier.semantics { contentDescription = "${difficultyName(chart.difficulty)} ${chart.level}" },
                            selected = selected?.id == chart.id,
                            onClick = { selectedId = chart.id },
                            shape = SegmentedButtonDefaults.itemShape(index, charts.size),
                            icon = {},
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = difficultyColor(chart.difficulty).copy(alpha = .12f),
                                activeContentColor = difficultyColor(chart.difficulty),
                            ),
                        ) { Text(chart.difficulty, fontSize = 11.sp, maxLines = 1) }
                    }
                }
            }
        }
        val currentRadar = radar
        if (currentRadar != null) {
            RadarDiagram(currentRadar, visualEffectsDisabled)
        } else {
            InlineStatus(
                when {
                    loading -> "正在加载雷达…"
                    failed -> "Firenet 雷达加载失败"
                    snapshot == null && repo.username == null -> "登录 Firenet 后可同步雷达和地力表"
                    else -> "暂无雷达数据"
                },
                loading = loading,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        }
        if (ratings.isNotEmpty()) DifficultyTableRatings(ratings)
        if (failed) {
            TextButton(onClick = { attempt++ }, enabled = !loading) { Text(if (loading) "正在重试…" else "重新加载雷达数据") }
        }
    }
}

@Composable
private fun DifficultyTableRatings(ratings: Map<TableMetric, String>) {
    val style = LocalTextStyle.current.copy(fontSize = 11.sp, lineHeight = 15.sp)
    val measurer = rememberTextMeasurer()
    val titleWidthPx = remember(measurer, style) {
        TableMetric.entries.maxOf { measurer.measure(it.title, style).size.width }
    }
    val titleWidth = with(LocalDensity.current) { titleWidthPx.toDp() }
    TableMetric.entries.forEach { metric ->
        val group = ratings[metric] ?: return@forEach
        val lamp = when (metric) {
            TableMetric.NC -> 4
            TableMetric.HC -> 5
            TableMetric.EXHC -> 6
            TableMetric.AAA -> 7
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(metric.title, modifier = Modifier.width(titleWidth), color = clearFlagColor(lamp), style = style)
            Text(group, color = Ink, style = style)
        }
    }
}

// Hue families sampled from KONAMI's arena radar selector, adapted for a light background.
// https://p.eagate.573.jp/game/2dx/33/event/arena_mode/index.html
internal fun radarColor(axis: RadarAxis): Color = when (axis) {
    RadarAxis.NOTES -> Color(0xFFC62EC8)
    RadarAxis.PEAK -> Color(0xFFBD9400)
    RadarAxis.SCRATCH -> Color(0xFFE45B29)
    RadarAxis.SOFLAN -> Color(0xFF138CAD)
    RadarAxis.CHARGE -> Color(0xFF9162DB)
    RadarAxis.CHORD -> Color(0xFF669500)
}

@Composable
internal fun RadarDiagram(radar: ChartRadar, visualEffectsDisabled: Boolean) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, lineHeight = 14.sp)
    val valueStyle = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontFeatureSettings = "tnum")
    // Reserve both columns independently of the selected values and dominant (bold) axis.
    // Measuring with the current font scale also avoids clipping in larger system fonts.
    val columnWidths = remember(textMeasurer, labelStyle, valueStyle) {
        val weights = listOf(FontWeight.Normal, FontWeight.Bold)
        val labels = weights.maxOf { weight ->
            RadarAxis.entries.maxOf { textMeasurer.measure(it.label, labelStyle.copy(fontWeight = weight)).size.width }
        }
        val values = weights.maxOf { weight ->
            (0..9).maxOf { digit ->
                textMeasurer.measure("$digit$digit$digit.$digit$digit", valueStyle.copy(fontWeight = weight)).size.width
            }
        }
        labels to values
    }
    val labelWidth = with(LocalDensity.current) { columnWidths.first.toDp() }
    val valueWidth = with(LocalDensity.current) { columnWidths.second.toDp() }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RadarPlot(radar, visualEffectsDisabled, Modifier.weight(1f), "谱面雷达图")
        Column(Modifier.padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            RadarAxis.entries.forEachIndexed { index, axis ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        axis.label, modifier = Modifier.width(labelWidth),
                        color = radarColor(axis), style = labelStyle, maxLines = 1, softWrap = false,
                        fontWeight = if (axis == radar.dominantAxis) FontWeight.Bold else FontWeight.Normal,
                    )
                    Text(
                        String.format(Locale.ROOT, "%.2f", radar.values[index]),
                        modifier = Modifier.width(valueWidth),
                        color = Ink, style = valueStyle, maxLines = 1, softWrap = false,
                        fontWeight = if (axis == radar.dominantAxis) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
internal fun RadarPlot(radar: ChartRadar, visualEffectsDisabled: Boolean, modifier: Modifier, description: String) {
    // This composition survives difficulty changes only while both charts have radar data.
    // A new radar appears at its actual values; rapid changes continue from the current shape.
    val transition = updateTransition(radar, label = "radar-difficulty")
    val animatedValues = RadarAxis.entries.mapIndexed { index, axis ->
        transition.animateFloat(
            transitionSpec = {
                if (visualEffectsDisabled) snap() else tween(BROWSE_DURATION_MS, easing = FastOutSlowInEasing)
            },
            label = axis.label,
        ) { it.values[index] / RADAR_GRID_MAX }
    }
    val animatedAccent = transition.animateColor(
        transitionSpec = {
            if (visualEffectsDisabled) snap() else tween(BROWSE_DURATION_MS, easing = FastOutSlowInEasing)
        },
        label = "radar-color",
    ) { radarColor(it.dominantAxis) }
    val textMeasurer = rememberTextMeasurer()
    Box(modifier.height(188.dp).clipToBounds().semantics { contentDescription = description }.drawWithCache {
        val center = Offset(size.width / 2, size.height / 2)
        val dotRadius = 2.5.dp.toPx()
        val axisLabels = RadarAxis.entries.map { axis ->
            listOf(FontWeight.Normal, FontWeight.Bold).map { weight ->
                textMeasurer.measure(axis.label, TextStyle(
                    color = radarColor(axis), fontSize = 8.sp, fontWeight = weight,
                ))
            }
        }
        val geometry = radarGeometry(
            size.width, size.height,
            axisLabels.maxOf { variants -> variants.maxOf { it.size.width } }.toFloat(),
            axisLabels.maxOf { variants -> variants.maxOf { it.size.height } }.toFloat(),
            edgePadding = 8.dp.toPx(), dotRadius = dotRadius,
        )
        val directions = RadarAxis.entries.indices.map { index ->
            val angle = -Math.PI / 2 + index * Math.PI / 3
            Offset(cos(angle).toFloat(), sin(angle).toFloat())
        }
        fun point(index: Int, scale: Float): Offset =
            center + directions[index] * geometry.gridRadius * scale
        fun polygon(scales: List<Float>): Path = Path().apply {
            scales.forEachIndexed { index, scale ->
                val p = point(index, scale)
                if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        val grid = (1..4).map { step -> polygon(List(6) { step / 4f }) }
        val endpoints = RadarAxis.entries.indices.map { point(it, 1f) }
        val labels = RadarAxis.entries.mapIndexed { index, axis ->
            val label = axisLabels[index][if (axis == radar.dominantAxis) 1 else 0]
            label to (center + directions[index] * geometry.labelRadius -
                Offset(label.size.width / 2f, label.size.height / 2f))
        }
        val shape = Path()
        val vertices = Array(RadarAxis.entries.size) { Offset.Zero }
        val gridStroke = Stroke(1.dp.toPx())
        val radarStroke = Stroke(2.dp.toPx())
        onDrawBehind {
            grid.forEach { drawPath(it, Muted.copy(alpha = .18f), style = gridStroke) }
            endpoints.forEach { drawLine(Muted.copy(alpha = .15f), center, it, gridStroke.width) }
            // Read animation state only when drawing, preserving cached grid/text layouts.
            val accent = if (visualEffectsDisabled) radarColor(radar.dominantAxis) else animatedAccent.value
            shape.rewind()
            vertices.indices.forEach { index ->
                // Only guard interpolation overshoot; values above the 100 grid remain proportional.
                val scale = (if (visualEffectsDisabled) radar.values[index] / RADAR_GRID_MAX else animatedValues[index].value)
                    .coerceIn(0f, RADAR_VALUE_MAX / RADAR_GRID_MAX)
                val vertex = point(index, scale)
                vertices[index] = vertex
                if (index == 0) shape.moveTo(vertex.x, vertex.y) else shape.lineTo(vertex.x, vertex.y)
            }
            shape.close()
            drawPath(shape, accent.copy(alpha = .20f))
            drawPath(shape, accent, style = radarStroke)
            vertices.forEach { drawCircle(accent, dotRadius, it) }
            labels.forEach { (label, position) -> drawText(label, topLeft = position) }
        }
    })
}
