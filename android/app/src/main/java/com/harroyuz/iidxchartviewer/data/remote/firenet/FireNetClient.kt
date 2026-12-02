package com.harroyuz.iidxchartviewer.data.remote.firenet

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.harroyuz.iidxchartviewer.domain.model.ChartRadar
import com.harroyuz.iidxchartviewer.domain.sync.isSameLocalDate
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class FireNetSnapshot(val index: FireNetTableIndex, val updatedAt: Long)

private fun AtomicFile.replace(bytes: ByteArray) {
    val stream = startWrite()
    try {
        stream.write(bytes)
        finishWrite(stream)
    } catch (error: Exception) {
        failWrite(stream)
        throw error
    }
}

private class ApiError(val status: Int) : IOException("Firenet 请求失败（HTTP $status）")

internal class FireNetClient(context: Context) {
    private val session = AtomicFile(File(context.noBackupFilesDir, "firenet-session"))
    private val tables = AtomicFile(File(context.noBackupFilesDir, "firenet-tables.gz"))
    private val userScores = AtomicFile(File(context.noBackupFilesDir, "firenet-scores.gz"))
    private val playerRadarDir = context.noBackupFilesDir
    private val radarDir = File(context.cacheDir, "firenet-radars")
    private val http = OkHttpClient.Builder().followRedirects(false).build()
    @Volatile private var tokens: JSONObject? = null
    val username: String? get() = tokens?.getString("username")

    private fun sessionKey(): SecretKey {
        val alias = "firenet-session"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance("AES", "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }

    @Synchronized fun restoreLogin() {
        try {
            val bytes = session.readFully()
            if (bytes.size < 12 + 16) {
                clearSession()
                return
            }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, sessionKey(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
            tokens = JSONObject(String(cipher.doFinal(bytes, 12, bytes.size - 12), Charsets.UTF_8))
        } catch (_: java.io.FileNotFoundException) {
            return
        } catch (_: org.json.JSONException) {
            clearSession()
        } catch (_: java.security.GeneralSecurityException) {
            clearSession()
        }
    }

    private fun saveTokens(reply: JSONObject, name: String) {
        val updated = JSONObject().put("username", name)
            .put("access", if (!reply.isNull("accessToken")) reply.getString("accessToken") else reply.getString("token"))
            .put("refresh", reply.getString("refreshToken"))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, sessionKey())
        session.replace(cipher.iv + cipher.doFinal(updated.toString().toByteArray()))
        tokens = updated
    }

    private fun request(path: String, body: JSONObject? = null, bearer: String? = null): JSONObject {
        val req = Request.Builder().url("https://firenet.iidx.pro/api/$path")
        body?.let { req.post(it.toString().toRequestBody("application/json".toMediaType())) }
        bearer?.let { req.header("Authorization", "Bearer $it") }
        return http.newCall(req.build()).execute().use { response ->
            if (!response.isSuccessful) throw ApiError(response.code)
            val raw = response.body?.string().orEmpty()
            when {
                raw.isEmpty() -> JSONObject()
                path == "iidx/catalog" && raw.trimStart().startsWith("[") -> JSONObject().put("items", JSONArray(raw))
                else -> JSONObject(raw)
            }
        }
    }

    @Synchronized fun login(name: String, password: String, qqOnly: Boolean) {
        val reply = request("auth/login", JSONObject().put("username", name)
            .put("password", password).put("qqOnly", qqOnly))
        saveTokens(reply, reply.getString("username"))
    }

    private fun clearSession() {
        session.delete()
        tokens = null
    }

    @Synchronized fun logout() {
        val old = tokens ?: return
        try {
            request("auth/logout", JSONObject().put("refreshToken", old.getString("refresh")), old.getString("access"))
        } finally {
            clearSession()
        }
    }

    private fun authenticated(path: String): JSONObject {
        val current = tokens ?: error("请先登录 Firenet")
        try {
            return request(path, bearer = current.getString("access"))
        } catch (error: ApiError) {
            if (error.status != 401) throw error
        }
        return request(path, bearer = refreshAccess(current))
    }

    @Synchronized private fun refreshAccess(current: JSONObject): String {
        check(username == current.getString("username")) { "Firenet 账号已切换" }
        if (tokens !== current) return requireNotNull(tokens).getString("access")
        try {
            val refreshed = request("auth/refresh", JSONObject().put("refreshToken", current.getString("refresh")))
            saveTokens(refreshed, current.getString("username"))
        } catch (error: ApiError) {
            if (error.status !in listOf(401, 403)) throw error
            clearSession()
            throw IOException("Firenet 登录已过期，请重新登录")
        }
        return requireNotNull(tokens).getString("access")
    }

    private fun cachedScores(owner: String): JSONObject? = try {
        userScores.openRead().use { input ->
            GZIPInputStream(input).bufferedReader().use { JSONObject(it.readText()) }
        }.takeIf { it.optString("owner") == owner }
    } catch (_: IOException) { null } catch (_: org.json.JSONException) { null }

    fun restoreScores(): FireNetScores? = try {
        username?.let { owner -> cachedScores(owner)?.let(::parseScores) }
    } catch (_: org.json.JSONException) { null }

    fun loadMaxima(): Map<FireNetChartKey, RadarMaximum> = catalogMaxima(authenticated("iidx/catalog").getJSONArray("items"))

    fun syncScores(fullDownload: Boolean, progress: (String, Int, Int?) -> Unit): FireNetScores {
        val owner = requireNotNull(username)
        val cache = if (fullDownload) null else cachedScores(owner)
        val data = syncScoreSnapshot(owner, cache) { feed, source, musicId, page ->
            val path = if (feed == ScoreFeed.HISTORY) "history?state=ACTIVE&sort=time" else "bests?scope=ALL_ACTIVE&sort=lastPlay"
            val filter = source?.let { "&source=${android.net.Uri.encode(it)}" }.orEmpty() +
                musicId?.let { "&mid=$it" }.orEmpty()
            authenticated("iidx/scores/$path&direction=desc&page=$page&size=100$filter").also { response ->
                val total = if (fullDownload) response.getInt("totalPages").coerceAtLeast(1) else null
                progress(listOfNotNull(feed.label, source).joinToString(" · "), page + 1, total)
            }
        }
        check(username == owner) { "Firenet 账号已切换" }
        val parsed = parseScores(data)
        val compressed = java.io.ByteArrayOutputStream()
        GZIPOutputStream(compressed).bufferedWriter().use { it.write(data.toString()) }
        userScores.replace(compressed.toByteArray())
        return parsed
    }

    fun playerRadar(style: Int, revision: Long): com.harroyuz.iidxchartviewer.domain.score.PlayerRadar {
        require(style in 0..1)
        val owner = requireNotNull(username)
        val file = AtomicFile(File(playerRadarDir, "firenet-player-radar-$style.json"))
        val old = try {
            JSONObject(file.openRead().bufferedReader().use { it.readText() }).takeIf { it.optString("owner") == owner }
        } catch (_: IOException) { null } catch (_: org.json.JSONException) { null }
        val cached = old?.let { parsePlayerRadar(it.getJSONObject("radar"), style) }
        if (cached != null && old.optLong("revision") == revision && isSameLocalDate(old.optLong("checkedAt"))) return cached
        val data = try {
            authenticated("iidx/analyzer/radar?style=$style")
        } catch (error: IOException) {
            return cached?.takeIf { username == owner } ?: throw error
        }
        check(owner == username) { "Firenet 账号已切换" }
        val radar = parsePlayerRadar(data, style)
        file.replace(JSONObject().put("owner", owner).put("revision", revision).put("checkedAt", System.currentTimeMillis())
            .put("radar", data).toString().toByteArray())
        return radar
    }

    fun radar(key: FireNetChartKey, notes: Int, level: Int): ChartRadar? {
        if (notes <= 0) return null
        val cache = AtomicFile(File(radarDir, "${key.musicId}-${key.type}.json"))
        val cached = try {
            JSONObject(cache.openRead().bufferedReader().use { it.readText() })
        } catch (_: IOException) { null } catch (_: org.json.JSONException) { null }
        val stored = cached?.optJSONObject("chart")
        if (username == null || (cached != null && isSameLocalDate(cached.optLong("checkedAt")))) {
            return stored?.let { parseFireNetRadar(it, key, notes, level) }
        }
        val detail = try {
            authenticated("iidx/scores/charts/${key.musicId}/${key.type}?scope=ALL_ACTIVE")
        } catch (e: IOException) {
            if (e is ApiError && e.status == 404) return null
            return stored?.let { parseFireNetRadar(it, key, notes, level) } ?: throw e
        }
        require(detail.getJSONObject("song").getInt("musicId") == key.musicId)
        val chart = detail.getJSONObject("chart")
        require(chart.getInt("chartType") == key.type)
        val fields = JSONObject(chart, arrayOf("chartType", "notes", "level", "radar"))
        val radar = parseFireNetRadar(fields, key, notes, level)
        radarDir.mkdirs()
        cache.replace(JSONObject().put("chart", fields).put("checkedAt", System.currentTimeMillis()).toString().toByteArray())
        return radar
    }

    private fun cached(): JSONObject? = try {
        tables.openRead().use { file -> GZIPInputStream(file).bufferedReader().use { JSONObject(it.readText()) } }
    } catch (_: IOException) { null } catch (_: org.json.JSONException) { null }

    private fun snapshot(data: JSONObject): FireNetSnapshot {
        val entries = buildList {
            val all = data.getJSONObject("tables")
            for (id in all.keys()) {
                val table = all.getJSONObject(id).getJSONObject("table")
                addAll(parseTable(table, requireNotNull(TableSpec.fromTitle(table.getString("title")))))
            }
        }
        val catalog = data.optJSONArray("catalog")
        return FireNetSnapshot(FireNetTableIndex(entries, catalog?.let(::parseFireNetCatalog).orEmpty()),
            if (catalog == null) 0L else data.getLong("syncedAt"))
    }

    fun restoreTables(): FireNetSnapshot? = try {
        cached()?.let(::snapshot)
    } catch (_: org.json.JSONException) {
        tables.delete()
        null
    } catch (_: IllegalArgumentException) {
        tables.delete()
        null
    }

    fun sync(progress: (Int, Int) -> Unit): FireNetSnapshot {
        val path = "iidx/analyzer/published-difficulty-tables"
        val official = authenticated("$path/catalog").getJSONArray("officialTables")
        val selected = (0 until official.length()).map(official::getJSONObject)
            .filter { TableSpec.fromTitle(it.getString("title")) != null }
        require(selected.isNotEmpty()) { "Firenet 目录中没有目标地力表" }
        val previous = cached()?.optJSONObject("tables")
        val result = JSONObject()
        selected.forEachIndexed { i, summary ->
            val id = summary.getInt("id")
            val revision = summary.getString("updatedAt")
            val old = previous?.optJSONObject(id.toString())
            val record = if (old != null && old.optString("updatedAt") == revision) old else {
                val table = authenticated("$path/$id/export")
                require(table.getString("title") == summary.getString("title") && table.optInt("sourceTableId", id) == id)
                val groups = table.getJSONArray("groups")
                val count = (0 until groups.length()).sumOf { groups.getJSONObject(it).getJSONArray("charts").length() }
                require(count == summary.getInt("entryCount")) { "Firenet 地力表下载不完整（$id）" }
                JSONObject().put("updatedAt", revision).put("table", table)
            }
            result.put(id.toString(), record)
            progress(i + 1, selected.size)
        }
        val catalog = authenticated("iidx/catalog")
        val items = catalog.getJSONArray("items")
        require(items.length() > 0 && catalog.optInt("total", items.length()) == items.length()) { "Firenet 曲库下载不完整" }
        val catalogRows = JSONArray()
        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val song = JSONObject(item, arrayOf("musicId", "title", "englishTitle", "artist", "genre"))
            val charts = item.optJSONArray("charts") ?: JSONArray()
            val chartRows = JSONArray()
            for (j in 0 until charts.length()) {
                chartRows.put(JSONObject(charts.getJSONObject(j), arrayOf("chartType", "level", "notes")))
            }
            catalogRows.put(song.put("charts", chartRows))
        }
        val data = JSONObject().put("catalog", catalogRows).put("tables", result).put("syncedAt", System.currentTimeMillis())
        val parsed = snapshot(data)
        val bytes = java.io.ByteArrayOutputStream()
        GZIPOutputStream(bytes).bufferedWriter().use { it.write(data.toString()) }
        tables.replace(bytes.toByteArray())
        return parsed
    }
}
