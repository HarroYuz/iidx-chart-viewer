package com.harroyuz.iidxchartviewer.ui.history

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun difficultyCode(noteId: Int): String = when (noteId) {
    0 -> "B"
    1 -> "N"
    2 -> "H"
    3 -> "A"
    4 -> "L"
    else -> "?"
}

internal fun formatBjmHistoryTime(value: Long): String {
    if (value <= 0L) return "时间未知"
    val millis = when {
        value < 10_000_000_000L -> value * 1_000L
        value > 100_000_000_000_000L -> value / 1_000L
        else -> value
    }
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
    }.getOrElse { "时间 $value" }
}

internal fun radarScoreLabel(hundredths: Int, exScore: Int?, notes: Int): String {
    val value = String.format(Locale.ROOT, "%.2f", hundredths / 100.0)
    val rate = if (notes > 0 && exScore != null && exScore.toLong() in 0..2L * notes) {
        String.format(Locale.ROOT, "%.2f%%", exScore * 100.0 / (2L * notes))
    } else "—"
    return "$value ($rate)"
}
