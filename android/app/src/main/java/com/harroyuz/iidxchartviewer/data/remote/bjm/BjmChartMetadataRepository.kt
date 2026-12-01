package com.harroyuz.iidxchartviewer.data.remote.bjm

import android.content.Context
import android.util.AtomicFile
import android.util.Base64
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/** Public assets use their own client; this repository never reads or changes login cookies. */
internal class BjmChartMetadataRepository(context: Context) {
    private val radarCache = AtomicFile(File(context.filesDir, "bjm-score-radars.json"))
    private val cache = AtomicFile(File(context.filesDir, "bjm_chart_metadata_v1.json"))
    private val mutex = Mutex()
    private val client = OkHttpClient.Builder().callTimeout(30, TimeUnit.SECONDS).build()
    private var cachedJson: JSONObject? = null
    private var cachedData: Map<String, Int>? = null

    private fun loadDisk(): Map<String, Int>? {
        if (cachedData != null) return cachedData
        return runCatching {
            val json = cache.openRead().use { JSONObject(it.readBytes().toString(Charsets.UTF_8)) }
            decode(json).also { cachedJson = json; cachedData = it }
        }.getOrNull()
    }

    suspend fun refresh(): Map<String, Int> = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadDisk()
            val now = System.currentTimeMillis()
            val old = cachedJson
            if (cachedData != null && old != null && now - old.optLong("checkedAt") in 0 until 86_400_000L) {
                return@withLock cachedData!!
            }
            val versions = JSONObject(fetch("ver.json").toString(Charsets.UTF_8)).getJSONObject("LDJ")
            val noteVersions = versions.getJSONObject("notecount")
            val noteVersion = noteVersions.keys().asSequence().mapNotNull(String::toIntOrNull)
                .maxOrNull() ?: throw BjmException("BJM 没有 NOTE 数据版本")
            val noteRevision = noteVersions.getString(noteVersion.toString())
            val unchanged = old != null && old.optInt("noteVersion", old.optInt("version")) == noteVersion &&
                old.optString("noteRevision") == noteRevision
            val next = if (unchanged) JSONObject(old.toString()).apply { remove("radar") } else JSONObject().apply {
                put("noteVersion", noteVersion)
                put("noteRevision", noteRevision)
                put("notes", Base64.encodeToString(fetch("LDJ_notecount_$noteVersion.bin"), Base64.NO_WRAP))
            }
            next.put("checkedAt", now)
            val data = if (unchanged) cachedData!! else decode(next)
            val output = cache.startWrite()
            try {
                output.write(next.toString().toByteArray(Charsets.UTF_8))
                cache.finishWrite(output)
            } catch (error: Exception) {
                cache.failWrite(output)
                throw error
            }
            cachedJson = next
            cachedData = data
            data
        }
    }

    suspend fun scoreRadars() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val old = try {
                JSONObject(radarCache.openRead().bufferedReader().use { it.readText() })
            } catch (_: java.io.IOException) { null } catch (_: org.json.JSONException) { null }
            fun decodeRadar(json: JSONObject) = BjmChartMetadataProto.decodeRadars(
                Base64.decode(json.getString("data"), Base64.DEFAULT))
            if (old != null && com.harroyuz.iidxchartviewer.domain.sync.isSameLocalDate(old.optLong("checkedAt"))) {
                return@withLock decodeRadar(old)
            }
            try {
                val versions = JSONObject(fetch("ver.json").toString(Charsets.UTF_8)).getJSONObject("LDJ").getJSONObject("radar")
                val version = versions.keys().asSequence().mapNotNull(String::toIntOrNull).maxOrNull()
                    ?: throw BjmException("BJM 没有雷达版本")
                val revision = "$version-${versions.getString(version.toString())}"
                val record = if (old != null && old.optString("revision") == revision) old else JSONObject()
                    .put("revision", revision).put("data", Base64.encodeToString(fetch("LDJ_radar_$version.bin"), Base64.NO_WRAP))
                val radars = decodeRadar(record)
                require(radars.isNotEmpty()) { "BJM 谱面雷达为空" }
                record.put("checkedAt", System.currentTimeMillis())
                val stream = radarCache.startWrite()
                try {
                    stream.write(record.toString().toByteArray())
                    radarCache.finishWrite(stream)
                } catch (error: Exception) {
                    radarCache.failWrite(stream)
                    throw error
                }
                radars
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException || old == null) throw error
                decodeRadar(old)
            }
        }
    }

    private fun decode(json: JSONObject): Map<String, Int> {
        val notes = BjmChartMetadataProto.decodeNoteCounts(Base64.decode(json.getString("notes"), Base64.DEFAULT))
        if (notes.isEmpty()) throw BjmException("BJM 谱面数据库为空")
        return notes
    }

    private fun fetch(path: String): ByteArray = client.newCall(
        Request.Builder().url("https://assets.bjmania.com/mdb/$path").build(),
    ).execute().use { response ->
        if (!response.isSuccessful) throw BjmException("BJM 谱面数据库下载失败：HTTP ${response.code}")
        response.body?.bytes() ?: throw BjmException("BJM 谱面数据库返回为空")
    }
}
