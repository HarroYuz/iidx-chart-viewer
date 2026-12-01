package com.harroyuz.iidxchartviewer.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import com.harroyuz.iidxchartviewer.ui.motion.browseSharedBounds
import com.harroyuz.iidxchartviewer.ui.motion.keepSharedSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Purple

@Composable
internal fun AppTopBar(
    title: String,
    onNavigate: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onNavigate != null) IconButton(onClick = onNavigate, modifier = Modifier.semantics { contentDescription = "返回" }) {
            Canvas(Modifier.size(24.dp)) {
                val stroke = 2.dp.toPx()
                drawLine(Ink, Offset(size.width * .75f, size.height * .5f), Offset(size.width * .2f, size.height * .5f), stroke, StrokeCap.Round)
                drawLine(Ink, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .5f, size.height * .2f), stroke, StrokeCap.Round)
                drawLine(Ink, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .5f, size.height * .8f), stroke, StrokeCap.Round)
            }
        }
        Text(title, color = Ink, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
internal fun PlayStyleButton(mode: String, onToggle: () -> Unit) {
    HeaderToggle(mode, "play-style", 64, onToggle)
}

@Composable
internal fun ScoreSourceButton(source: ScoreSource, onSelect: (ScoreSource) -> Unit) {
    HeaderToggle(source.label, "score-source", 76) {
        onSelect(if (source == ScoreSource.BJM) ScoreSource.FIRENET else ScoreSource.BJM)
    }
}

@Composable
private fun HeaderToggle(label: String, key: String, width: Int, onToggle: () -> Unit) {
    Box(
        Modifier.browseSharedBounds(key, stable = true).keepSharedSize().size(width = width.dp, height = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        OutlinedButton(
            onClick = onToggle,
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier.fillMaxWidth().height(36.dp),
        ) {
            Text(label, color = Purple)
        }
    }
}
