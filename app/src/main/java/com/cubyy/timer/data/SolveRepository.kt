package com.cubyy.timer.data

import android.content.Context
import android.content.SharedPreferences
import com.cubyy.timer.scramble.WcaEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SolveRepository(context: Context) {

    companion object {
        private const val PREFS_NAME = "cubyy_solves_pref"
        private const val KEY_SOLVES = "solves_json"
        private const val KEY_SESSIONS = "sessions_list"
        private const val KEY_CURRENT_SESSION = "current_session"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _solves = MutableStateFlow<List<Solve>>(emptyList())
    val solves: StateFlow<List<Solve>> = _solves.asStateFlow()
    private val _sessions = MutableStateFlow<List<PuzzleSession>>(emptyList())
    val sessions: StateFlow<List<PuzzleSession>> = _sessions.asStateFlow()
    private val _currentSession = MutableStateFlow(PuzzleSession.default("333"))
    val currentSession: StateFlow<PuzzleSession> = _currentSession.asStateFlow()

    init {
        loadSessions()
        loadSolves()
        loadCurrentSession()
    }

    private fun loadSessions() {
        val loaded = mutableListOf<PuzzleSession>()
        val raw = prefs.getString(KEY_SESSIONS, null)
        if (raw != null) {
            val array = runCatching { JSONArray(raw) }.getOrNull()
            if (array != null) for (index in 0 until array.length()) {
                when (val item = array.opt(index)) {
                    is JSONObject -> {
                        val name = item.optString("name").trim()
                        val eventId = WcaEvent.fromId(item.optString("eventId")).id
                        if (name.isNotEmpty()) loaded += PuzzleSession(
                            item.optString("id").takeIf(String::isNotBlank) ?: PuzzleSession.create(name, eventId).id,
                            name,
                            eventId
                        )
                    }
                    is String -> {
                        val rawName = item.trim()
                        val name = if (rawName in setOf("3x3", "Smart Cube")) "Default" else rawName
                        if (name.isNotEmpty()) loaded += PuzzleSession.legacy(name)
                    }
                }
            }
        }
        val canonicalized = loaded.map { session ->
            if (session.name == "Default") PuzzleSession.default(session.eventId) else session
        }
        val unique = canonicalized.distinctBy { "${it.eventId}\u0000${it.name}" }.toMutableList()
        WcaEvent.all.forEach { event ->
            if (unique.none { it.eventId == event.id && it.name == "Default" }) {
                unique += PuzzleSession.default(event.id)
            }
        }
        _sessions.value = unique
        persistSessions()
    }

    private fun loadSolves() {
        val raw = prefs.getString(KEY_SOLVES, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            val list = mutableListOf<Solve>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val eventId = WcaEvent.fromId(obj.optString("eventId", "333")).id
                val storedName = obj.optString("sessionName", "Default").ifBlank { "Default" }
                val sessionName = if (storedName in setOf("3x3", "Smart Cube")) "Default" else storedName
                val session = _sessions.value.firstOrNull { it.eventId == eventId && it.name == sessionName }
                    ?: _sessions.value.firstOrNull { it.id == obj.optString("sessionId") }
                    ?: PuzzleSession.create(sessionName, eventId).also { _sessions.value = _sessions.value + it }
                list += Solve(
                    id = obj.getString("id"),
                    timestamp = obj.getLong("timestamp"),
                    timeMillis = obj.getLong("timeMillis"),
                    scramble = obj.optString("scramble", ""),
                    penalty = Penalty.valueOf(obj.optString("penalty", "NONE")),
                    moveCount = if (obj.has("moveCount")) obj.optInt("moveCount") else null,
                    reconstruction = if (obj.has("reconstruction") && !obj.isNull("reconstruction")) obj.getString("reconstruction") else null,
                    cubeName = if (obj.has("cubeName") && !obj.isNull("cubeName")) obj.getString("cubeName") else null,
                    sessionName = session.name,
                    sessionId = session.id,
                    eventId = session.eventId,
                    multiBlindAttempted = if (obj.has("multiBlindAttempted")) obj.optInt("multiBlindAttempted") else null,
                    multiBlindSolved = if (obj.has("multiBlindSolved")) obj.optInt("multiBlindSolved") else null
                )
            }
            _solves.value = list
            persistSessions()
            persistSolves()
        }
    }

    private fun loadCurrentSession() {
        val saved = prefs.getString(KEY_CURRENT_SESSION, "Default") ?: "Default"
        _currentSession.value = _sessions.value.firstOrNull { it.id == saved }
            ?: _sessions.value.firstOrNull { it.eventId == "333" && it.name == saved }
            ?: _sessions.value.first { it.id == "default:333" }
        prefs.edit().putString(KEY_CURRENT_SESSION, _currentSession.value.id).apply()
    }

    private fun persistSessions() {
        val array = JSONArray()
        _sessions.value.forEach { session ->
            array.put(JSONObject().put("id", session.id).put("name", session.name).put("eventId", session.eventId))
        }
        prefs.edit().putString(KEY_SESSIONS, array.toString()).apply()
    }

    private fun persistSolves() {
        val arr = JSONArray()
        for (solve in _solves.value) {
            val obj = JSONObject()
                .put("id", solve.id)
                .put("timestamp", solve.timestamp)
                .put("timeMillis", solve.timeMillis)
                .put("scramble", solve.scramble)
                .put("penalty", solve.penalty.name)
                .put("sessionName", solve.sessionName)
                .put("sessionId", solve.sessionId)
                .put("eventId", solve.eventId)
            solve.multiBlindAttempted?.let { obj.put("multiBlindAttempted", it) }
            solve.multiBlindSolved?.let { obj.put("multiBlindSolved", it) }
            solve.moveCount?.let { obj.put("moveCount", it) }
            solve.reconstruction?.let { obj.put("reconstruction", it) }
            solve.cubeName?.let { obj.put("cubeName", it) }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_SOLVES, arr.toString()).apply()
    }

    fun addSolve(solve: Solve) {
        val session = _currentSession.value
        val updated = solve.copy(sessionName = session.name, sessionId = session.id, eventId = session.eventId)
        _solves.value = _solves.value + updated
        persistSolves()
    }

    fun updatePenalty(solveId: String, penalty: Penalty) {
        _solves.value = _solves.value.map { if (it.id == solveId) it.copy(penalty = penalty) else it }
        persistSolves()
    }

    fun deleteSolve(solveId: String) {
        _solves.value = _solves.value.filterNot { it.id == solveId }
        persistSolves()
    }

    fun clearCurrentSession() {
        val id = _currentSession.value.id
        _solves.value = _solves.value.filterNot { it.sessionId == id }
        persistSolves()
    }

    fun switchSession(session: PuzzleSession) {
        val match = _sessions.value.firstOrNull { it.id == session.id } ?: return
        _currentSession.value = match
        prefs.edit().putString(KEY_CURRENT_SESSION, match.id).apply()
    }

    fun switchToDefaultSession(eventId: String) {
        _sessions.value.firstOrNull { it.eventId == eventId && it.name == "Default" }?.let(::switchSession)
    }

    fun addSession(name: String, eventId: String = _currentSession.value.eventId): PuzzleSession {
        val normalizedName = name.trim().ifBlank { "Default" }
        val event = WcaEvent.fromId(eventId)
        val existing = _sessions.value.firstOrNull { it.eventId == event.id && it.name == normalizedName }
        val session = existing ?: PuzzleSession.create(normalizedName, event.id).also {
            _sessions.value = _sessions.value + it
            persistSessions()
        }
        switchSession(session)
        return session
    }

    fun deleteSession(sessionId: String): Boolean {
        val target = _sessions.value.firstOrNull { it.id == sessionId } ?: return false
        if (target.name == "Default") return false
        _sessions.value = _sessions.value.filterNot { it.id == sessionId }
        _solves.value = _solves.value.filterNot { it.sessionId == sessionId }
        persistSessions()
        persistSolves()
        if (_currentSession.value.id == sessionId) switchToDefaultSession(target.eventId)
        return true
    }

    fun clearAllData() {
        val defaults = WcaEvent.all.map { PuzzleSession.default(it.id) }
        val current = PuzzleSession.default("333")
        _solves.value = emptyList()
        _sessions.value = defaults
        _currentSession.value = current
        prefs.edit().clear().apply()
        persistSessions()
        prefs.edit().putString(KEY_CURRENT_SESSION, current.id).apply()
    }

    fun exportCsTimerBackup(sessionIds: Set<String>): String = CsTimerBackup.export(
        _sessions.value.filter { it.id in sessionIds },
        _solves.value
    )

    internal fun exportFullBackupData(): JSONObject = JSONObject()
        .put("sessions", JSONArray().apply {
            _sessions.value.forEach { session ->
                put(JSONObject().put("id", session.id).put("name", session.name).put("eventId", session.eventId))
            }
        })
        .put("solves", JSONArray().apply {
            _solves.value.forEach { solve ->
                put(JSONObject()
                    .put("id", solve.id)
                    .put("timestamp", solve.timestamp)
                    .put("timeMillis", solve.timeMillis)
                    .put("scramble", solve.scramble)
                    .put("penalty", solve.penalty.name)
                    .put("sessionName", solve.sessionName)
                    .put("sessionId", solve.sessionId)
                    .put("eventId", solve.eventId)
                    .put("moveCount", solve.moveCount ?: JSONObject.NULL)
                    .put("reconstruction", solve.reconstruction ?: JSONObject.NULL)
                    .put("cubeName", solve.cubeName ?: JSONObject.NULL)
                    .put("multiBlindAttempted", solve.multiBlindAttempted ?: JSONObject.NULL)
                    .put("multiBlindSolved", solve.multiBlindSolved ?: JSONObject.NULL))
            }
        })
        .put("currentSessionId", _currentSession.value.id)

    internal fun parseFullBackupData(data: JSONObject): SolveRepositoryBackupSnapshot {
        val sessionsArray = data.optJSONArray("sessions")
            ?: throw IllegalArgumentException("The full backup does not contain sessions.")
        val backupSessions = buildList {
            for (index in 0 until sessionsArray.length()) {
                val item = sessionsArray.optJSONObject(index)
                    ?: throw IllegalArgumentException("A backup session entry is invalid.")
                val id = item.optString("id").trim()
                val name = item.optString("name").trim()
                val rawEventId = item.optString("eventId")
                require(id.isNotEmpty() && name.isNotEmpty()) { "A backup session is missing its name or ID." }
                require(WcaEvent.all.any { it.id == rawEventId }) { "A backup contains an unsupported puzzle event." }
                add(PuzzleSession(id, name, rawEventId))
            }
        }
        require(backupSessions.isNotEmpty()) { "The full backup contains no sessions." }
        require(backupSessions.map { it.id }.distinct().size == backupSessions.size) {
            "The full backup contains duplicate session IDs."
        }
        val sessionsById = backupSessions.associateBy { it.id }
        val solvesArray = data.optJSONArray("solves")
            ?: throw IllegalArgumentException("The full backup does not contain solve data.")
        val backupSolves = buildList {
            for (index in 0 until solvesArray.length()) {
                val item = solvesArray.optJSONObject(index)
                    ?: throw IllegalArgumentException("A backup solve entry is invalid.")
                val session = sessionsById[item.optString("sessionId")]
                    ?: throw IllegalArgumentException("A solve refers to a session that is missing from the backup.")
                val penalty = runCatching { Penalty.valueOf(item.optString("penalty", "NONE")) }
                    .getOrElse { throw IllegalArgumentException("A backup solve has an invalid penalty.") }
                val time = item.optLong("timeMillis", -1L)
                require(time >= 0L) { "A backup solve has an invalid time." }
                add(Solve(
                    id = item.optString("id").takeIf(String::isNotBlank)
                        ?: throw IllegalArgumentException("A backup solve is missing its ID."),
                    timestamp = item.optLong("timestamp", 0L),
                    timeMillis = time,
                    scramble = item.optString("scramble", ""),
                    penalty = penalty,
                    moveCount = item.optInt("moveCount").takeUnless { item.isNull("moveCount") || !item.has("moveCount") },
                    reconstruction = item.optString("reconstruction").takeUnless { item.isNull("reconstruction") || !item.has("reconstruction") },
                    cubeName = item.optString("cubeName").takeUnless { item.isNull("cubeName") || !item.has("cubeName") },
                    sessionName = session.name,
                    sessionId = session.id,
                    eventId = session.eventId,
                    multiBlindAttempted = item.optInt("multiBlindAttempted").takeUnless { item.isNull("multiBlindAttempted") || !item.has("multiBlindAttempted") },
                    multiBlindSolved = item.optInt("multiBlindSolved").takeUnless { item.isNull("multiBlindSolved") || !item.has("multiBlindSolved") }
                ))
            }
        }
        val currentSessionId = data.optString("currentSessionId")
        val current = sessionsById[currentSessionId]
            ?: backupSessions.firstOrNull { it.id == "default:333" }
            ?: backupSessions.first()
        return SolveRepositoryBackupSnapshot(backupSessions, backupSolves, current)
    }

    internal fun restoreFullBackupData(snapshot: SolveRepositoryBackupSnapshot) {
        _sessions.value = snapshot.sessions
        _solves.value = snapshot.solves
        _currentSession.value = snapshot.currentSession
        persistSessions()
        persistSolves()
        prefs.edit().putString(KEY_CURRENT_SESSION, snapshot.currentSession.id).apply()
    }

    fun importCsTimerBackup(json: String, mergeMatchingSessions: Boolean): CsTimerImportSummary {
        val backup = CsTimerBackup.parse(json)
        val plan = CsTimerBackup.planMerge(backup, _sessions.value, _solves.value, mergeMatchingSessions)
        _sessions.value = plan.sessions
        _solves.value = plan.solves
        persistSessions()
        persistSolves()
        return CsTimerImportSummary(plan.addedSessions, plan.addedSolves, plan.skippedDuplicates)
    }
}

internal data class SolveRepositoryBackupSnapshot(
    val sessions: List<PuzzleSession>,
    val solves: List<Solve>,
    val currentSession: PuzzleSession
)

data class CsTimerImportSummary(
    val addedSessions: Int,
    val addedSolves: Int,
    val skippedDuplicates: Int
)
