package com.harroyuz.iidxchartviewer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.domain.score.scoreRankName
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import com.harroyuz.iidxchartviewer.ui.theme.NormalBlue

@Composable
internal fun ScoreResult(clearFlag: Int?, missCount: Int?, exScore: Int?, noteCount: Int, radarLabel: String? = null) {
    Column(horizontalAlignment = Alignment.End) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StrokedText(
                text = clearFlag?.let(::clearFlagDetailName) ?: "—",
                fillColor = clearFlag?.let(::clearFlagColor) ?: Muted,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            )
            missCount?.takeIf { it >= 0 }?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(" (", color = Muted, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text(it.toString(), color = NormalBlue, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text(" BP)", color = Muted, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val scoreText = buildAnnotatedString {
                append(radarLabel ?: exScore?.toString() ?: "—")
                if (radarLabel != null) addStyle(SpanStyle(color = ComposeColor.Black), radarLabel.indexOf('('), length)
            }
            Text(scoreText, color = NormalBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (radarLabel == null && exScore != null && noteCount > 0) {
                Spacer(Modifier.width(4.dp))
                Text("(", color = Muted, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                StrokedText(
                    text = scoreRankName(exScore, noteCount),
                    fillColor = ComposeColor.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    strokeWidth = 1.3f,
                )
                rankDeltaText(exScore, noteCount)
                    .takeIf { it.isNotBlank() }
                    ?.let {
                        Spacer(Modifier.width(3.dp))
                        Text(it, color = rankDeltaColor(it), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    }
                Text(")", color = Muted, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
