package com.harroyuz.iidxchartviewer.data.remote.firenet

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.harroyuz.iidxchartviewer.domain.model.RadarAxis
import com.harroyuz.iidxchartviewer.domain.score.RadarEntry
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.sync.DataSyncProgress
import com.harroyuz.iidxchartviewer.domain.sync.isSameLocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

internal class FireNetRepository private constructor(private val context: Context) {
    private val client = FireNetClient(context)
    private data class RadarReference(val key: FireNetChartKey, val notes: Int, val level: Int)
    private val recentRadars = LruCache<RadarReference, ChartRadar>(32)
    private val lock = Mutex()
    private val playerRadarLock = Mutex()
    private val chartLocks = List(16) { Mutex() }
    private val maximaLock = Mutex()
    private var maximaDate = 0L
    private var maxima = emptyMap<FireNetChartKey, RadarMaximum>()
    private data class RankingKey(val owner: String, val revision: Long, val style: Int,
        val axis: RadarAxis, val counted: Set<Int>)
    private val rankings = LruCache<RankingKey, List<RadarEntry>>(24)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var restored = false
    var username by mutableStateOf<String?>(null)
        private set
    var snapshot by mutableStateOf<FireNetSnapshot?>(null)
        private set
    var scores by mutableStateOf<FireNetScores?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var syncProgress by mutableStateOf<DataSyncProgress?>(null)
        private set
    var status by mutableStateOf<String?>(null)
        private set

    companion object {
        private var instance: FireNetRepository? = null
        @Synchronized fun get(context: Context): FireNetRepository =
            instance ?: FireNetRepository(context.applicationContext).also { instance = it }
        private const val JOB_ID = 8201
    }

    private fun updateSchedule() {
        val scheduler = context.getSystemService(JobScheduler::class.java)
        if (client.username == null) {
            scheduler.cancel(JOB_ID)
        } else if (scheduler.getPendingJob(JOB_ID) == null) {
            val result = scheduler.schedule(JobInfo.Builder(JOB_ID, ComponentName(context, FireNetSyncJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(TimeUnit.DAYS.toMillis(1)).setPersisted(true).build())
            check(result == JobScheduler.RESULT_SUCCESS) { "Android 未能登记地力表每日同步任务" }
        }
    }

    private suspend fun operation(action: suspend () -> Unit): Boolean = lock.withLock {
        withContext(Dispatchers.IO) {
            busy = true
            try {
                if (!restored) {
                    client.restoreLogin()
                    username = client.username
                    scores = client.restoreScores()
                    snapshot = client.restoreTables()
                    restored = true
                }
                try {
                    action()
                } finally {
                    username = client.username
                    if (scores?.owner != username) scores = null
                    updateSchedule()
                }
                true
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                status = error.message ?: "Firenet 同步失败"
                false
            } finally {
                syncProgress = null
                busy = false
            }
        }
    }

    private suspend fun fetch() {
        val job = currentCoroutineContext()
        status = null
        syncProgress = DataSyncProgress("正在同步 Firenet 地力表")
        snapshot = client.sync { completed, total ->
            job.ensureActive()
            syncProgress = if (completed == total) DataSyncProgress("正在同步 Firenet 曲库")
            else DataSyncProgress("正在同步 Firenet 地力表", completed.toFloat() / total, "$completed/$total")
        }
        status = null
    }

    private suspend fun fetchScores(fullDownload: Boolean = false) {
        val job = currentCoroutineContext()
        var pages = 0
        status = null
        syncProgress = DataSyncProgress("正在同步 Firenet 成绩表")
        scores = client.syncScores(fullDownload) { kind, page, total ->
            pages++
            job.ensureActive()
            syncProgress = DataSyncProgress("正在同步 Firenet $kind", total?.let { page.toFloat() / it },
                count = if (total == null) "已读取 $page 页" else "$page/$total 页")
        }
        status = "Firenet 成绩同步完成 · 共请求 $pages 页"
    }

    suspend fun sync(force: Boolean = false): Boolean {
        val tablesOk = syncTables(force)
        val scoresOk = operation {
            if (client.username != null && (force || !isSameLocalDate(scores?.updatedAt ?: 0L))) fetchScores()
        }
        return tablesOk && scoresOk
    }

    private suspend fun syncTables(force: Boolean) = operation {
        if (client.username != null && (force || !isSameLocalDate(snapshot?.updatedAt ?: 0L))) fetch()
    }

    suspend fun playerRadar(owner: String, style: Int, revision: Long) = playerRadarLock.withLock {
        withContext(Dispatchers.IO) {
            check(owner == client.username) { "Firenet 账号已切换" }
            try {
                client.playerRadar(style, revision)
            } finally {
                if (username != client.username) {
                    username = client.username
                    if (scores?.owner != username) scores = null
                    updateSchedule()
                }
            }
        }
    }

    suspend fun outside(scores: FireNetScores, style: Int, axis: RadarAxis, counted: Set<Int>,
        progress: (Int, Int, List<RadarEntry>?) -> Unit): List<RadarEntry> = withContext(Dispatchers.IO) {
        val key = RankingKey(scores.owner, scores.updatedAt, style, axis, counted)
        rankings.get(key)?.let { return@withContext it }
        val bounds = maximaLock.withLock {
            if (!isSameLocalDate(maximaDate)) {
                maxima = client.loadMaxima()
                maximaDate = System.currentTimeMillis()
            }
            maxima
        }
        outsideTopTen(scores.bests, style, axis, counted, bounds, { score ->
            check(client.username == scores.owner) { "Firenet 账号已切换" }
            radar(score.key, score.notes, score.level)
        }, progress).also { rankings.put(key, it) }
    }

    fun recentRadar(key: FireNetChartKey, notes: Int, level: Int): ChartRadar? =
        recentRadars.get(RadarReference(key, notes, level))

    suspend fun radar(key: FireNetChartKey, notes: Int, level: Int) = chartLocks[Math.floorMod(key.hashCode(), chartLocks.size)].withLock {
        withContext(Dispatchers.IO) {
            try {
                val reference = RadarReference(key, notes, level)
                client.radar(key, notes, level).also { radar ->
                    if (radar == null) recentRadars.remove(reference) else recentRadars.put(reference, radar)
                }
            } finally {
                if (username != client.username) {
                    username = client.username
                    if (scores?.owner != username) scores = null
                    updateSchedule()
                }
            }
        }
    }

    fun refresh() {
        scope.launch { syncTables(force = true) }
    }

    fun refreshScores(fullDownload: Boolean = false) {
        scope.launch { operation { fetchScores(fullDownload) } }
    }

    fun signIn(name: String, password: String, qqOnly: Boolean) {
        scope.launch {
            val loggedIn = operation {
                client.login(name, password, qqOnly)
                scores = client.restoreScores()
                status = null
            }
            if (loggedIn) sync(force = true)
        }
    }

    fun signOut() {
        scope.launch {
            operation {
                client.logout()
                status = null
            }
        }
    }
}

class FireNetSyncJob : JobService() {
    private var task: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        task = CoroutineScope(Dispatchers.Main).launch {
            val ok = FireNetRepository.get(this@FireNetSyncJob).sync()
            jobFinished(params, !ok)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        task?.cancel()
        return true
    }
}
