package com.cubyy.timer.data

import com.cubyy.timer.smartcube.SmartCubeManager
import org.json.JSONObject

internal data class FullAppBackupDocument(
    val settings: SettingsRepositoryBackupSnapshot,
    val solveData: SolveRepositoryBackupSnapshot,
    val smartCubeData: JSONObject
)

internal object FullAppBackup {
    private const val FORMAT = "cubyy-full-backup"
    private const val VERSION = 1

    fun export(
        settingsRepository: SettingsRepository,
        solveRepository: SolveRepository,
        smartCubeManager: SmartCubeManager
    ): String = JSONObject()
        .put("format", FORMAT)
        .put("version", VERSION)
        .put("createdAt", System.currentTimeMillis())
        .put("settings", settingsRepository.exportFullBackupData())
        .put("solveData", solveRepository.exportFullBackupData())
        .put("smartCubeConnection", smartCubeManager.exportConnectionBackupData())
        .toString(2)

    fun parse(
        json: String,
        settingsRepository: SettingsRepository,
        solveRepository: SolveRepository
    ): FullAppBackupDocument {
        val root = JSONObject(json.removePrefix("\uFEFF").trim())
        require(root.optString("format") == FORMAT) { "This file is not a Cubyy full backup." }
        require(root.optInt("version", -1) == VERSION) { "This Cubyy backup version is not supported." }
        val settings = root.optJSONObject("settings")
            ?: throw IllegalArgumentException("The backup does not contain app settings.")
        val solveData = root.optJSONObject("solveData")
            ?: throw IllegalArgumentException("The backup does not contain session data.")
        val smartCubeData = root.optJSONObject("smartCubeConnection") ?: JSONObject()
        val cubeAddress = smartCubeData.optString("address")
            .takeUnless { smartCubeData.isNull("address") || it.isBlank() }
        require(cubeAddress == null || cubeAddress.matches(Regex("(?i)^[0-9A-F]{2}(:[0-9A-F]{2}){5}$"))) {
            "The saved smart cube address in this backup is invalid."
        }
        return FullAppBackupDocument(
            settings = settingsRepository.parseFullBackupData(settings),
            solveData = solveRepository.parseFullBackupData(solveData),
            smartCubeData = smartCubeData
        )
    }
}
