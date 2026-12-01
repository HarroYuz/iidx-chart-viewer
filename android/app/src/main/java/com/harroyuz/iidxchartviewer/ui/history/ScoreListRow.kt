package com.harroyuz.iidxchartviewer.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.ui.components.AutoScrollingText
import com.harroyuz.iidxchartviewer.ui.components.difficultyColor
import com.harroyuz.iidxchartviewer.ui.components.difficultyName
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import com.harroyuz.iidxchartviewer.ui.theme.Outline

@Composable
internal fun ScoreListRow(
    title: String, subtitle: String?, difficulty: String, mode: String, level: Int?, time: String?,
    rank: Int? = null, onClick: (() -> Unit)? = null,
    result: @Composable () -> Unit,
) {
    val rowHeight = if (subtitle != null) 72.dp else 62.dp
    Column(
        Modifier.fillMaxWidth()
            .height(rowHeight)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 5.dp),
    ) {
        Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (rank != null) Text(rank.toString(), Modifier.width(30.dp), color = Muted, fontSize = 12.sp)
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = if (subtitle == null) Arrangement.SpaceBetween else Arrangement.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    AutoScrollingText(title, color = Ink, fontSize = 14.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold)
                    subtitle?.let {
                        AutoScrollingText(it, color = Muted, fontSize = 10.sp, lineHeight = 11.sp)
                    }
                }
                if (subtitle != null) Spacer(Modifier.weight(1f))
                Text(
                    listOfNotNull(mode, difficultyName(difficulty), level?.takeIf { it > 0 }?.toString()).joinToString(" "),
                    color = difficultyColor(difficulty),
                    fontSize = 11.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (!time.isNullOrBlank()) Text(time, color = Muted, fontSize = 10.sp, lineHeight = 11.sp)
            }
            result()
        }
        HorizontalDivider(color = Outline)
    }
}
