package com.harroyuz.iidxchartviewer.data.local

import com.harroyuz.iidxchartviewer.domain.model.ArcadeStatus
import android.util.AtomicFile
import android.content.Context
import android.util.Base64
import com.harroyuz.iidxchartviewer.domain.model.BjmIndex
import com.harroyuz.iidxchartviewer.domain.model.BjmScore
import com.harroyuz.iidxchartviewer.domain.model.BjmUser
import com.harroyuz.iidxchartviewer.domain.model.BpmChange
import com.harroyuz.iidxchartviewer.domain.model.ChartNote
import com.harroyuz.iidxchartviewer.domain.model.IidxAppState
import com.harroyuz.iidxchartviewer.domain.model.IidxChart
import com.harroyuz.iidxchartviewer.domain.model.TextageChartData
import com.harroyuz.iidxchartviewer.domain.player.PLAYER_GREEN_NUMBER_DEFAULT
import com.harroyuz.iidxchartviewer.domain.player.PLAYER_GREEN_NUMBER_MAX
import com.harroyuz.iidxchartviewer.domain.player.PLAYER_GREEN_NUMBER_MIN
import com.harroyuz.iidxchartviewer.domain.player.PLAYER_SPEED_MODE_FLOATING
import com.harroyuz.iidxchartviewer.domain.player.PLAYER_SPEED_MODE_HI
import com.harroyuz.iidxchartviewer.domain.player.PlayerSettings
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

class IidxLocalStore(context: Context) {
    private companion object {
        // Increment when chart timing/position decoding changes so old
        // parsed charts are refreshed automatically on first access.
        const val CHART_CACHE_VERSION = 11
        const val CATALOG_HEADER = "#iidx-catalog-v6"
        const val TEXTAGE_CATALOG_PARSER_VERSION = 5
        const val BJM_INDEX_VERSION = 5
        const val BJM_MUSIC_TEXT_VERSION = 1
        const val SONG_GROUPS_VERSION = 2
    }

    private val preferences = context.getSharedPreferences("iidx-local-state", Context.MODE_PRIVATE)
    private val catalogFile = File(context.filesDir, "textage-catalog.tsv")
    private val chartCacheDirectory = File(context.filesDir, "textage-chart-cache")

    fun load(): IidxAppState {
        val confirmed = preferences.getStringSet("confirmed", emptySet()).orEmpty()
        val charts = runCatching {
            if (catalogFile.isFile) {
                val local = readCatalogFile()
                if (local.isNotEmpty() && catalogFile.readLines().firstOrNull() != CATALOG_HEADER) writeCatalogFile(local)
                local
            } else {
                val array = JSONArray(preferences.getString("charts", "[]"))
                val legacy = buildList {
                    for (index in 0 until array.length()) {
                        val chart = array.getJSONObject(index).toChart().decodeLegacyTextageEntities()
                        if (!chart.id.startsWith("demo-")) add(chart)
                    }
                }
                if (legacy.isNotEmpty()) writeCatalogFile(legacy)
                legacy
            }
        }.getOrElse { emptyList() }
            .map { chart -> chart.copy(confirmed = chart.confirmed || chart.id in confirmed) }
        val scores = runCatching {
            val array = JSONArray(preferences.getString("bjm_scores", "[]"))
            buildList {
                for (index in 0 until array.length()) add(array.getJSONObject(index).toScore())
            }
        }.getOrDefault(emptyList())
        val bjmMusic = runCatching {
            val array = JSONArray(preferences.getString("bjm_music", "[]"))
            val migrateText = preferences.getInt("bjm_music_text_version", 0) < BJM_MUSIC_TEXT_VERSION
            buildList {
                for (index in 0 until array.length()) {
                    val music = array.getJSONObject(index).toBjmMusic()
                    add(if (migrateText) music.decodeLegacyBjmEntities() else music)
                }
            }
        }.getOrDefault(emptyList())
        val songGroups = runCatching {
            if (preferences.getInt("song_groups_version", 0) != SONG_GROUPS_VERSION) {
                emptyList()
            } else {
                val array = JSONArray(preferences.getString("song_groups", "[]"))
                buildList {
                    for (index in 0 until array.length()) add(array.getJSONObject(index).toSongGroup())
                }
            }
        }.getOrDefault(emptyList())
        val user = preferences.getString("bjm_user", null)?.let {
            runCatching {
                val json = JSONObject(it)
                BjmUser(json.optString("id"), json.optString("name"), json.optString("email"))
            }.getOrNull()
        }
        return IidxAppState(
            charts = charts,
            songGroups = songGroups,
            bjmScores = scores,
            bjmMusic = bjmMusic,
            bjmUser = user,
            bjmSyncedAt = preferences.getLong("bjm_synced_at", 0L).takeIf { it > 0L },
        )
    }

    fun save(state: IidxAppState) {
        writeCatalogFile(state.charts)
        val scores = JSONArray().apply { state.bjmScores.forEach { put(it.toJson()) } }
        val bjmMusic = JSONArray().apply { state.bjmMusic.forEach { put(it.toJson()) } }
        val songGroups = JSONArray().apply { state.songGroups.forEach { put(it.toJson()) } }
        val user = state.bjmUser?.let {
            JSONObject().apply {
                put("id", it.id)
                put("name", it.name)
                put("email", it.email)
            }.toString()
        }
        preferences.edit()
            .remove("charts")
            .putBoolean("textage_catalog_present", state.charts.isNotEmpty())
            .putStringSet("confirmed", state.charts.filter { it.confirmed }.map { it.id }.toSet())
            .putInt("song_groups_version", SONG_GROUPS_VERSION)
            .putString("song_groups", songGroups.toString())
            .putString("bjm_scores", scores.toString())
            .putString("bjm_music", bjmMusic.toString())
            .putInt("bjm_music_text_version", BJM_MUSIC_TEXT_VERSION)
            .putString("bjm_user", user)
            .also { editor -> state.bjmUser?.id?.let { editor.putString("bjm_score_owner", it) } }
            .putLong("bjm_synced_at", state.bjmSyncedAt ?: 0L)
            .apply()
    }

    fun lastBjmScoreOwner(): String? = preferences.getString("bjm_score_owner", null)

    /**
     * BJM history is intentionally kept outside IidxAppState's best-score
     * record. The current score list may replace old best records, while this
     * list must retain every later update returned by BJM.
     */
    fun loadBjmHistory(owner: String? = lastBjmScoreOwner()): List<BjmScore> = runCatching {
        val stored = owner?.let { preferences.getString("bjm_history_$it", null) }
            ?: if (owner == null || owner == lastBjmScoreOwner() || lastBjmScoreOwner() == null)
                preferences.getString("bjm_history", "[]") else "[]"
        val array = JSONArray(stored)
        buildList {
            for (index in 0 until array.length()) {
                add(array.getJSONObject(index).toScore())
            }
        }
    }.getOrDefault(emptyList())

    fun saveBjmHistory(history: List<BjmScore>, owner: String? = lastBjmScoreOwner()) {
        val records = JSONArray().apply { history.forEach { put(it.toJson()) } }
        val key = owner?.let { "bjm_history_$it" } ?: "bjm_history"
        preferences.edit().putString(key, records.toString()).also { editor ->
            if (owner != null && lastBjmScoreOwner() == null) editor.putString("bjm_score_owner", owner)
        }.apply()
    }

    fun loadBjmIndex(): BjmIndex? = runCatching {
        val json = JSONObject(preferences.getString("bjm_index", null) ?: return null)
        if (json.optInt("version") != BJM_INDEX_VERSION) return null
        val songMusicIds = buildMap {
            val array = json.optJSONArray("song_music_ids") ?: JSONArray()
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                put(item.optString("song_key"), item.optInt("music_id"))
            }
        }
        val scoresByKey = buildMap {
            val array = json.optJSONArray("scores") ?: JSONArray()
            for (index in 0 until array.length()) {
                val score = array.getJSONObject(index).toScore()
                put(score.key, score)
            }
        }
        BjmIndex(
            songMusicIds = songMusicIds,
            scoresByKey = scoresByKey,
            textageRevision = json.optLong("textage_revision"),
            musicRevision = json.optLong("music_revision"),
            scoresRevision = json.optLong("scores_revision"),
            built = json.optBoolean("built"),
        )
    }.getOrNull()

    fun saveBjmIndex(index: BjmIndex) {
        val songMusicIds = JSONArray().apply {
            index.songMusicIds.forEach { (songKey, musicId) ->
                put(JSONObject().put("song_key", songKey).put("music_id", musicId))
            }
        }
        val scores = JSONArray().apply {
            index.scoresByKey.values.forEach { put(it.toJson()) }
        }
        preferences.edit()
            .putString(
                "bjm_index",
                JSONObject()
                    .put("version", BJM_INDEX_VERSION)
                    .put("song_music_ids", songMusicIds)
                    .put("scores", scores)
                    .put("textage_revision", index.textageRevision)
                    .put("music_revision", index.musicRevision)
                    .put("scores_revision", index.scoresRevision)
                    .put("built", index.built)
                    .toString(),
            )
            .apply()
    }

    fun bjmMusicRevision(): Long = preferences.getLong(
        "bjm_music_revision",
        preferences.getLong("bjm_synced_at", 0L),
    )

    fun bjmScoresNeedNoteReference(): Boolean = preferences.getInt("bjm_score_reference_version", 0) < 1

    fun markBjmScoreReferencesSynced() {
        preferences.edit().putInt("bjm_score_reference_version", 1).apply()
    }

    fun bjmScoresRevision(): Long = preferences.getLong(
        "bjm_scores_revision",
        preferences.getLong("bjm_synced_at", 0L),
    )

    fun setBjmMusicRevision(timestamp: Long = System.currentTimeMillis()) {
        preferences.edit().putLong("bjm_music_revision", timestamp).apply()
    }

    fun setBjmScoresRevision(timestamp: Long = System.currentTimeMillis()) {
        preferences.edit().putLong("bjm_scores_revision", timestamp).apply()
    }

    fun hasTextageCatalogMarker(): Boolean = preferences.getBoolean("textage_catalog_present", false)

    fun isTextageSyncComplete(): Boolean =
        preferences.getBoolean("textage_sync_complete", false) &&
            preferences.getInt("textage_catalog_parser_version", 0) >= TEXTAGE_CATALOG_PARSER_VERSION

    fun setTextageSyncComplete(complete: Boolean) {
        preferences.edit()
            .putBoolean("textage_sync_complete", complete)
            .putInt("textage_catalog_parser_version", if (complete) TEXTAGE_CATALOG_PARSER_VERSION else 0)
            .apply()
    }

    fun textageLastSyncAt(): Long = preferences.getLong("textage_last_sync_at", 0L)

    fun setTextageLastSyncAt(timestamp: Long = System.currentTimeMillis()) {
        preferences.edit().putLong("textage_last_sync_at", timestamp).apply()
    }

    fun loadFavoriteSongKeys(): Set<String> = preferences.getStringSet("favorite_song_keys", emptySet()).orEmpty()
        .mapNotNull { encoded -> runCatching { String(java.util.Base64.getDecoder().decode(encoded), Charsets.UTF_8) }.getOrNull() }
        .toSet()

    fun saveFavoriteSongKeys(keys: Set<String>) {
        // Group keys contain NUL separators, which cannot be written directly into preference XML.
        preferences.edit().putStringSet("favorite_song_keys", keys.map {
            java.util.Base64.getEncoder().encodeToString(it.toByteArray(Charsets.UTF_8))
        }.toSet()).apply()
    }

    fun visualEffectsDisabled(): Boolean = preferences.getBoolean("visual_effects_disabled", false)

    fun setVisualEffectsDisabled(disabled: Boolean) {
        preferences.edit().putBoolean("visual_effects_disabled", disabled).apply()
    }

    fun autoUpdateEnabled(): Boolean = preferences.getBoolean("auto_update_enabled", true)

    fun setAutoUpdateEnabled(enabled: Boolean) {
        preferences.edit().putBoolean("auto_update_enabled", enabled).apply()
    }

    fun updateLastCheckAt(): Long = preferences.getLong("update_last_check_at", 0L)

    fun setUpdateLastCheckAt(timestamp: Long = System.currentTimeMillis()) {
        preferences.edit().putLong("update_last_check_at", timestamp).apply()
    }

    fun loadPlayerSettings(mode: String): PlayerSettings {
        migrateLegacyPlayerSettings()
        val suffix = playerModeSuffix(mode)
        val speedKey = playerKey("speed", suffix)
        val option = preferences.getString(playerKey("option", suffix), null)
            ?.takeIf(::isPlayerOption)
            ?: "NONE"
        val option1P = preferences.getString(playerKey("option_1p", suffix), null)
            ?.takeIf(::isPlayerOption)
            ?: option
        val option2P = preferences.getString(playerKey("option_2p", suffix), null)
            ?.takeIf(::isPlayerOption)
            ?: option
        return PlayerSettings(
        speed = if (preferences.contains(playerKey("speed_hundredths", suffix))) {
            preferences.getInt(playerKey("speed_hundredths", suffix), 100).coerceIn(100, 10000) / 100f
        } else preferences.getInt(speedKey, 1).coerceIn(1, 100).toFloat(),
        whiteNumber = preferences.getInt(playerKey("white_number", suffix), 0).coerceIn(0, 1000),
        speedMode = preferences.getString(playerKey("speed_mode", suffix), PLAYER_SPEED_MODE_FLOATING)
            ?.takeIf { it == PLAYER_SPEED_MODE_HI || it == PLAYER_SPEED_MODE_FLOATING }
            ?: PLAYER_SPEED_MODE_FLOATING,
        greenNumber = preferences.getInt(playerKey("green_number", suffix), PLAYER_GREEN_NUMBER_DEFAULT)
            .coerceIn(PLAYER_GREEN_NUMBER_MIN, PLAYER_GREEN_NUMBER_MAX),
        keepSpeedAcrossBpm = preferences.getBoolean(playerKey("keep_speed_across_bpm", suffix), false),
        showBarLines = preferences.getBoolean(playerKey("show_bar_lines", suffix), true),
        showBpmChanges = preferences.getBoolean(playerKey("show_bpm_changes", suffix), true),
        showMeasureNumbers = preferences.getBoolean(playerKey("show_measure_numbers", suffix), true),
        side = preferences.getString(playerKey("side", suffix), "1P")?.takeIf { it == "1P" || it == "2P" } ?: "1P",
        flip = preferences.getBoolean(playerKey("flip", suffix), false),
        playOption = option,
        playOption1P = option1P,
        playOption2P = option2P,
        randomMapping1P = loadRandomMapping(playerKey("random_1p", suffix)),
        randomMapping2P = loadRandomMapping(playerKey("random_2p", suffix)),
        )
    }

    private fun migrateLegacyPlayerSettings() {
        if (preferences.getInt("player_settings_mode_version", 0) >= 1) return
        val legacy = loadLegacyPlayerSettings()
        preferences.edit()
            .putPlayerSettings("sp", legacy)
            .putPlayerSettings("dp", legacy)
            .putInt("player_settings_mode_version", 1)
            .apply()
    }

    private fun loadLegacyPlayerSettings(): PlayerSettings {
        val legacyOption = preferences.getString("player_option", null)
            ?.takeIf(::isPlayerOption)
            ?: if (preferences.getBoolean("player_mirror", false)) "MIRROR" else "NONE"
        val option1P = preferences.getString("player_option_1p", null)
            ?.takeIf(::isPlayerOption)
            ?: legacyOption
        val option2P = preferences.getString("player_option_2p", null)
            ?.takeIf(::isPlayerOption)
            ?: legacyOption
        return PlayerSettings(
            speed = loadPlayerSpeed().toFloat(),
            speedMode = preferences.getString("player_speed_mode", PLAYER_SPEED_MODE_FLOATING)
                ?.takeIf { it == PLAYER_SPEED_MODE_HI || it == PLAYER_SPEED_MODE_FLOATING }
                ?: PLAYER_SPEED_MODE_FLOATING,
            greenNumber = preferences.getInt("player_green_number", PLAYER_GREEN_NUMBER_DEFAULT)
                .coerceIn(PLAYER_GREEN_NUMBER_MIN, PLAYER_GREEN_NUMBER_MAX),
            keepSpeedAcrossBpm = preferences.getBoolean("player_keep_speed_across_bpm", false),
            showBarLines = preferences.getBoolean("player_show_bar_lines", true),
            showBpmChanges = preferences.getBoolean("player_show_bpm_changes", true),
            showMeasureNumbers = preferences.getBoolean("player_show_measure_numbers", true),
            side = preferences.getString("player_side", "1P")?.takeIf { it == "1P" || it == "2P" } ?: "1P",
            playOption = legacyOption,
            playOption1P = option1P,
            playOption2P = option2P,
            randomMapping1P = loadRandomMapping("player_random_1p"),
            randomMapping2P = loadRandomMapping("player_random_2p"),
        )
    }

    private fun loadPlayerSpeed(): Int {
        val migrated = if (preferences.getInt("player_speed_scale_version", 0) >= 2) {
            preferences.getInt("player_speed", 1)
        } else {
            val oldSpeed = preferences.getInt("player_speed", 4)
            // The new control stores a compact value: 1 means the old 4x
            // visual speed. Normalize both the original storage and the
            // intermediate 0.2.0 migration back to that representation.
            val nextSpeed = if (preferences.contains("player_speed")) {
                (oldSpeed + 3) / 4
            } else {
                1
            }
            preferences.edit()
                .putInt("player_speed", nextSpeed.coerceIn(1, 100))
                .putInt("player_speed_scale_version", 2)
                .remove("player_speed_v2")
                .apply()
            nextSpeed
        }
        return migrated.coerceIn(1, 100)
    }

    fun savePlayerSettings(mode: String, settings: PlayerSettings) {
        val suffix = playerModeSuffix(mode)
        preferences.edit()
            .putPlayerSettings(suffix, settings)
            .putInt("player_settings_mode_version", 1)
            .apply()
    }

    private fun playerKey(name: String, suffix: String): String = "player_${name}_$suffix"

    private fun playerModeSuffix(mode: String): String = if (mode == "DP") "dp" else "sp"

    private fun android.content.SharedPreferences.Editor.putPlayerSettings(
        suffix: String,
        settings: PlayerSettings,
    ): android.content.SharedPreferences.Editor = apply {
        putInt(playerKey("speed_hundredths", suffix), kotlin.math.round(settings.safeSpeed * 100).toInt())
        putInt(playerKey("white_number", suffix), settings.safeWhiteNumber)
        putString(playerKey("speed_mode", suffix), settings.safeSpeedMode)
        putInt(playerKey("green_number", suffix), settings.safeGreenNumber)
        putBoolean(playerKey("keep_speed_across_bpm", suffix), settings.keepSpeedAcrossBpm)
        putBoolean(playerKey("show_bar_lines", suffix), settings.showBarLines)
        putBoolean(playerKey("show_bpm_changes", suffix), settings.showBpmChanges)
        putBoolean(playerKey("show_measure_numbers", suffix), settings.showMeasureNumbers)
        putString(playerKey("side", suffix), settings.side)
        putBoolean(playerKey("flip", suffix), settings.flip)
        putString(playerKey("option", suffix), settings.safePlayOption)
        putString(playerKey("option_1p", suffix), settings.safePlayOption1P)
        putString(playerKey("option_2p", suffix), settings.safePlayOption2P)
        putString(playerKey("random_1p", suffix), settings.safeRandomMapping1P.joinToString(","))
        putString(playerKey("random_2p", suffix), settings.safeRandomMapping2P.joinToString(","))
    }

    private fun isPlayerOption(value: String): Boolean = value == "NONE" || value == "MIRROR" || value == "RANDOM"

    private fun loadRandomMapping(key: String): List<Int> = preferences.getString(key, null)
        ?.split(',')
        ?.mapNotNull { it.toIntOrNull() }
        ?.takeIf { it.size == 7 && it.toSet() == (1..7).toSet() }
        ?: (1..7).toList()

    fun loadChartData(chart: IidxChart): TextageChartData? = runCatching {
        val json = JSONObject(chartCacheFile(chart.id).readText())
        if (json.optInt("parser_version", 0) != CHART_CACHE_VERSION) return@runCatching null
        val array = json.optJSONArray("notes") ?: JSONArray()
        val notes = buildList {
            for (index in 0 until array.length()) {
                val note = array.getJSONObject(index)
                add(
                    ChartNote(
                        beat = note.optDouble("beat").toFloat(),
                        lane = note.optInt("lane"),
                        holdBeats = note.optDouble("hold_beats").toFloat(),
                    ),
                )
            }
        }
        val bpmChanges = buildList {
            val changes = json.optJSONArray("bpm_changes") ?: JSONArray()
            for (index in 0 until changes.length()) {
                val change = changes.optJSONObject(index) ?: continue
                add(BpmChange(change.optDouble("beat").toFloat(), change.optDouble("bpm").toFloat()))
            }
        }
        val measureLengths = buildList {
            val lengths = json.optJSONArray("measure_lengths") ?: JSONArray()
            for (index in 0 until lengths.length()) add(lengths.optDouble(index, 4.0).toFloat())
        }
        TextageChartData(
            chart = chart.copy(notes = json.optInt("notes_count", chart.notes)),
            notes = notes,
            durationBeats = json.optDouble("duration_beats").toFloat(),
            parsed = json.optBoolean("parsed"),
            bpm = json.optDouble("bpm", 150.0).toFloat(),
            bpmChanges = bpmChanges,
            measureLengths = measureLengths,
            parserMessage = json.optString("parser_message").takeIf { it.isNotBlank() },
        )
    }.getOrNull()

    fun saveChartData(data: TextageChartData) {
        if (!chartCacheDirectory.exists()) chartCacheDirectory.mkdirs()
        val notes = JSONArray().apply {
            data.notes.forEach { note ->
                put(
                    JSONObject().apply {
                        put("beat", note.beat)
                        put("lane", note.lane)
                        put("hold_beats", note.holdBeats)
                    },
                )
            }
        }
        val json = JSONObject().apply {
            put("parser_version", CHART_CACHE_VERSION)
            put("notes", notes)
            put("notes_count", data.chart.notes)
            put("duration_beats", data.durationBeats)
            put("parsed", data.parsed)
            put("bpm", data.bpm)
            put("bpm_changes", JSONArray().apply {
                data.bpmChanges.forEach { change ->
                    put(JSONObject().apply {
                        put("beat", change.beat)
                        put("bpm", change.bpm)
                    })
                }
            })
            put("measure_lengths", JSONArray().apply {
                data.measureLengths.forEach { put(it) }
            })
            put("parser_message", data.parserMessage ?: JSONObject.NULL)
        }
        chartCacheFile(data.chart.id).writeText(json.toString())
    }

    fun clearChartCache() {
        chartCacheDirectory.listFiles()?.forEach { file -> file.deleteRecursively() }
    }

    @Synchronized
    private fun readCatalogFile(): List<IidxChart> = AtomicFile(catalogFile).openRead().bufferedReader().useLines { lines ->
        val allLines = lines.toList()
        val header = allLines.firstOrNull()
        val compact = header in setOf(CATALOG_HEADER, "#iidx-catalog-v5", "#iidx-catalog-v4", "#iidx-catalog-v3")
        allLines.drop(if (compact) 1 else 0).mapNotNull { line ->
            val values = line.split('\t')
            if (values.size !in 14..18) return@mapNotNull null
            runCatching {
                val text = if (compact) ::unescapeField else ::decodeField
                val number = if (compact) String::toInt else ::decodeIntField
                val version = text(values[10])
                IidxChart(
                    id = text(values[0]),
                    title = text(values[1]),
                    subtitle = text(values[2]),
                    genre = text(values[3]),
                    composer = text(values[4]),
                    bpm = text(values[5]),
                    mode = text(values[6]),
                    difficulty = text(values[7]),
                    level = number(values[8]),
                    notes = number(values[9]),
                    version = version,
                    arcadeStatus = ArcadeStatus.fromStored(values.getOrNull(15)),
                    textageIndex = values.getOrNull(16)?.toIntOrNull(),
                    textageVersion = values.getOrNull(17)?.toIntOrNull(),
                    sourceLabel = values.getOrNull(14)?.takeIf { it.isNotEmpty() }?.let(text).orEmpty(),
                    score = values[11].takeIf { it.isNotEmpty() }?.let(number),
                    confirmed = number(values[12]) == 1,
                    textageUrl = values[13].takeIf { it.isNotEmpty() }?.let(text)?.normalizeTextageUrl(version),
                ).let { if (header in setOf(CATALOG_HEADER, "#iidx-catalog-v5")) it else it.decodeLegacyTextageEntities() }
            }.getOrNull()
        }.toList()
    }

    @Synchronized
    private fun writeCatalogFile(charts: List<IidxChart>) {
        val atomic = AtomicFile(catalogFile)
        val output = atomic.startWrite()
        try {
            val writer = output.bufferedWriter(Charsets.UTF_8)
            writer.append(CATALOG_HEADER)
            writer.newLine()
            charts.filterNot { it.id.startsWith("demo-") }.forEachIndexed { index, chart ->
                if (index > 0) writer.newLine()
                writer.append(
                    listOf(
                        escapeField(chart.id),
                        escapeField(chart.title),
                        escapeField(chart.subtitle),
                        escapeField(chart.genre),
                        escapeField(chart.composer),
                        escapeField(chart.bpm),
                        escapeField(chart.mode),
                        escapeField(chart.difficulty),
                        chart.level.toString(),
                        chart.notes.toString(),
                        escapeField(chart.version),
                        chart.score?.toString().orEmpty(),
                        if (chart.confirmed) "1" else "0",
                        chart.textageUrl?.let(::escapeField).orEmpty(),
                        escapeField(chart.sourceLabel),
                        chart.arcadeStatus.name,
                        chart.textageIndex?.toString().orEmpty(),
                        chart.textageVersion?.toString().orEmpty(),
                    ).joinToString("\t"),
                )
            }
            writer.flush()
            atomic.finishWrite(output)
        } catch (error: Exception) {
            atomic.failWrite(output)
            throw error
        }
    }

    private fun escapeField(value: String): String = buildString(value.length) {
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(char)
            }
        }
    }

    private fun unescapeField(value: String): String = buildString(value.length) {
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char == '\\' && index + 1 < value.length) {
                when (val escaped = value[index + 1]) {
                    't' -> append('\t')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    '\\' -> append('\\')
                    else -> {
                        append('\\')
                        append(escaped)
                    }
                }
                index += 2
            } else {
                append(char)
                index++
            }
        }
    }

    private fun decodeField(value: String): String = String(Base64.decode(value, Base64.NO_WRAP), Charsets.UTF_8)

    private fun decodeIntField(value: String): Int = value.toIntOrNull() ?: decodeField(value).toInt()

    private fun chartCacheFile(chartId: String): File = File(
        chartCacheDirectory,
        chartId.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".json",
    )
}
