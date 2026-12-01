package com.harroyuz.iidxchartviewer.ui.settings

import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.harroyuz.iidxchartviewer.BuildConfig
import com.harroyuz.iidxchartviewer.domain.model.TextageSyncProgress
import com.harroyuz.iidxchartviewer.domain.sync.DataSyncTarget
import com.harroyuz.iidxchartviewer.ui.components.AppTopBar
import com.harroyuz.iidxchartviewer.ui.components.DataSyncProgressBanner
import com.harroyuz.iidxchartviewer.ui.components.TextageSyncBanner
import com.harroyuz.iidxchartviewer.ui.history.formatBjmHistoryTime
import com.harroyuz.iidxchartviewer.ui.theme.Background
import com.harroyuz.iidxchartviewer.ui.theme.CardSurface
import com.harroyuz.iidxchartviewer.ui.theme.Ink
import com.harroyuz.iidxchartviewer.ui.theme.Muted
import com.harroyuz.iidxchartviewer.ui.theme.Orange
import com.harroyuz.iidxchartviewer.ui.theme.Outline
import com.harroyuz.iidxchartviewer.ui.theme.Purple

private fun formatDataSourceLastSync(value: Long): String =
    if (value <= 0L) {
        "最后更新：未同步"
    } else {
        "最后更新：${formatBjmHistoryTime(value)}"
    }

@Composable
internal fun UpdateSettingsScreen(
    visualEffectsDisabled: Boolean,
    onVisualEffectsDisabledChange: (Boolean) -> Unit,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    textageProgress: TextageSyncProgress?,
    textageError: String?,
    textageLastSyncAt: Long,
    bjmMusicLastSyncAt: Long,
    bjmScoresLastSyncAt: Long,
    syncTarget: DataSyncTarget?,
    syncStage: String?,
    syncProgress: Float?,
    bjmUser: com.harroyuz.iidxchartviewer.domain.model.BjmUser?,
    onBjmLogin: () -> Unit,
    onBjmLogout: () -> Unit,
    onCheckForUpdates: () -> Unit,
    updateChecking: Boolean,
    onOpenGithub: () -> Unit,
    onFullDataSync: () -> Unit,
    onSyncTextage: () -> Unit,
    onSyncBjmMusic: () -> Unit,
    onSyncBjmScores: () -> Unit,
    onClearChartCache: () -> Unit,
) {
    val repo = FireNetRepository.get(androidx.compose.ui.platform.LocalContext.current)
    val bjmLoggedIn = bjmUser != null
    val syncing = syncTarget != null
    var confirmBjmLogout by rememberSaveable { mutableStateOf(false) }

    if (confirmBjmLogout && bjmLoggedIn) AlertDialog(
        onDismissRequest = { confirmBjmLogout = false },
        title = { Text("登出 BJM") },
        text = { Text("确定要退出当前 BJM 账号吗？") },
        confirmButton = { TextButton(onClick = { confirmBjmLogout = false; onBjmLogout() }) { Text("登出") } },
        dismissButton = { TextButton(onClick = { confirmBjmLogout = false }) { Text("取消") } },
    )

    Column(Modifier.fillMaxSize().background(Background)) {
        AppTopBar(title = "设置")
        HorizontalDivider(color = Outline)
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(16.dp).clip(MaterialTheme.shapes.large).background(CardSurface),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("自动检查更新", color = Ink, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("每天检查 GitHub Release 是否有新版本", color = Muted, fontSize = 12.sp)
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
            HorizontalDivider(color = Outline)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("禁用视觉效果", color = Ink, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("关闭曲目和谱面页面的展开动画，直接切换页面", color = Muted, fontSize = 12.sp)
                }
                Switch(checked = visualEffectsDisabled, onCheckedChange = onVisualEffectsDisabledChange)
            }
            HorizontalDivider(color = Outline)
            SettingsGroupTitle("账号管理")
            SettingsActionRow("BJM 账号", subtitle = bjmUser?.let { it.name.ifBlank { it.id } } ?: "未登录",
                actionLabel = if (bjmLoggedIn) "登出" else "登录", enabled = !syncing,
                onClick = if (bjmLoggedIn) ({ confirmBjmLogout = true }) else onBjmLogin)
            FireNetSettings(repo)
            HorizontalDivider(color = Outline)
            SettingsActionRow(
                title = "全量数据同步",
                subtitle = "同步曲库、地力表和已登录账号的成绩",
                actionLabel = if (syncTarget == DataSyncTarget.FULL) "同步中…" else "同步",
                enabled = !syncing,
                onClick = onFullDataSync,
            )
            if (!syncStage.isNullOrBlank()) {
                Text(
                    syncStage,
                    color = Purple,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp),
                )
            }
            HorizontalDivider(color = Outline)
            SettingsGroupTitle("数据源")
            SettingsActionRow(
                title = "Textage 曲目库",
                lastUpdatedAt = textageLastSyncAt,
                actionLabel = if (syncTarget == DataSyncTarget.TEXTAGE) "同步中…" else "同步",
                enabled = !syncing,
                onClick = onSyncTextage,
            )
            SettingsActionRow(
                title = "BJM 曲目库",
                lastUpdatedAt = bjmMusicLastSyncAt,
                actionLabel = if (syncTarget == DataSyncTarget.BJM_MUSIC) "同步中…" else "同步",
                enabled = !syncing,
                onClick = onSyncBjmMusic,
            )
            SettingsActionRow(
                title = "BJM 成绩表",
                lastUpdatedAt = bjmScoresLastSyncAt,
                actionLabel = when {
                    syncTarget == DataSyncTarget.BJM_SCORES -> "同步中…"
                    !bjmLoggedIn -> "需登录"
                    else -> "同步"
                },
                enabled = !syncing && bjmLoggedIn,
                onClick = onSyncBjmScores,
            )
            SettingsActionRow("Firenet 地力表", lastUpdatedAt = repo.snapshot?.updatedAt ?: 0,
                actionLabel = if (repo.username == null) "需登录" else "同步", enabled = !repo.busy && repo.username != null,
                onClick = repo::refresh)
            SettingsActionRow("Firenet 成绩表", lastUpdatedAt = repo.scores?.updatedAt ?: 0,
                actionLabel = if (repo.username == null) "需登录" else "同步", enabled = !repo.busy && repo.username != null,
                onClick = repo::refreshScores)
            repo.status?.let { Text(it, Modifier.padding(horizontal = 24.dp), color = Muted, fontSize = 12.sp) }
            HorizontalDivider(color = Outline)
            SettingsActionRow("检查更新", subtitle = "当前版本 ${BuildConfig.VERSION_NAME}",
                actionLabel = if (updateChecking) "检查中…" else "检查", enabled = !updateChecking, onClick = onCheckForUpdates)
            SettingsActionRow("项目主页", actionLabel = "GitHub", enabled = true, onClick = onOpenGithub)
            HorizontalDivider(color = Outline)
            SettingsActionRow(
                title = "清除谱面缓存",
                subtitle = "下次打开谱面时重新解析",
                actionLabel = "清除",
                enabled = !syncing,
                onClick = onClearChartCache,
            )
            if (syncTarget == DataSyncTarget.FULL && syncProgress != null) {
                DataSyncProgressBanner(syncStage, syncProgress)
            } else if (textageProgress != null) {
                TextageSyncBanner(textageProgress)
            }
            Text(
                "IIDX Data  ·  ${BuildConfig.VERSION_NAME}",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                textAlign = TextAlign.Center,
            )
            if (!textageError.isNullOrBlank()) {
                Text(
                    textageError,
                    color = Orange,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupTitle(title: String) {
    Text(title, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp))
}

@Composable
internal fun SettingsActionRow(
    title: String,
    subtitle: String? = null,
    lastUpdatedAt: Long? = null,
    actionLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = MaterialTheme.typography.titleMedium)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            if (lastUpdatedAt != null) {
                Spacer(Modifier.height(2.dp))
                Text(formatDataSourceLastSync(lastUpdatedAt), color = Muted, fontSize = 11.sp)
            }
        }
        TextButton(onClick = onClick, enabled = enabled) {
            Text(actionLabel, color = if (enabled) Purple else Muted)
        }
    }
}
