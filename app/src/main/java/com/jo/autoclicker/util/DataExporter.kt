package com.jo.autoclicker.util

import com.jo.autoclicker.domain.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.*

@Serializable
data class ClickTargetExport(
    val x: Float,
    val y: Float,
    val delayMs: Long,
    val label: String,
    val order: Int
)

@Serializable
data class SwipeTargetExport(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val delayMs: Long,
    val durationMs: Long,
    val label: String,
    val order: Int
)

@Serializable
data class ProfileExport(
    val name: String,
    val mode: String,
    val clickDelayMs: Long,
    val swipeDelayMs: Long,
    val swipeDurationMs: Long,
    val stopMode: String,
    val stopCycles: Int,
    val stopTimeMinutes: Int,
    val clickTargets: List<ClickTargetExport>,
    val swipeTargets: List<SwipeTargetExport>
)

@Serializable
data class VolumeLockConfigExport(
    val streamType: String,
    val targetVolume: Int,
    val isLocked: Boolean
)

@Serializable
data class PreferencesExport(
    val markersVisible: Boolean = true,
    val animationVisible: Boolean = true,
    val emergencyStopEnabled: Boolean = true,
    val stopOnLock: Boolean = true
)

@Serializable
data class AppBackup(
    val version: Int = 1,
    val type: String = "full_backup", // "full_backup" or "single_profile"
    val exportedAt: String,
    val profiles: List<ProfileExport>,
    val volumeLockConfigs: List<VolumeLockConfigExport>,
    val preferences: PreferencesExport? = null
)

class DataExporter {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun exportProfile(profileWithTargets: ProfileWithTargets): String {
        val backup = AppBackup(
            version = 1,
            type = "single_profile",
            exportedAt = getCurrentTimestamp(),
            profiles = listOf(mapProfile(profileWithTargets)),
            volumeLockConfigs = emptyList()
        )
        return json.encodeToString(AppBackup.serializer(), backup)
    }

    fun exportAllData(
        profiles: List<ProfileWithTargets>,
        volumeLocks: List<VolumeLockConfig>,
        markersVisible: Boolean,
        animationVisible: Boolean,
        emergencyStop: Boolean,
        stopOnLock: Boolean
    ): String {
        val backup = AppBackup(
            version = 1,
            type = "full_backup",
            exportedAt = getCurrentTimestamp(),
            profiles = profiles.map { mapProfile(it) },
            volumeLockConfigs = volumeLocks.map {
                VolumeLockConfigExport(it.streamType.name, it.targetVolume, it.isLocked)
            },
            preferences = PreferencesExport(
                markersVisible = markersVisible,
                animationVisible = animationVisible,
                emergencyStopEnabled = emergencyStop,
                stopOnLock = stopOnLock
            )
        )
        return json.encodeToString(AppBackup.serializer(), backup)
    }

    fun importData(jsonString: String): AppBackup {
        return json.decodeFromString(AppBackup.serializer(), jsonString)
    }

    private fun mapProfile(p: ProfileWithTargets): ProfileExport {
        return ProfileExport(
            name = p.profile.name,
            mode = p.profile.mode.name,
            clickDelayMs = p.profile.clickDelayMs,
            swipeDelayMs = p.profile.swipeDelayMs,
            swipeDurationMs = p.profile.swipeDurationMs,
            stopMode = p.profile.stopMode.name,
            stopCycles = p.profile.stopCycles,
            stopTimeMinutes = p.profile.stopTimeMinutes,
            clickTargets = p.clickTargets.map {
                ClickTargetExport(it.x, it.y, it.delayMs, it.label, it.order)
            },
            swipeTargets = p.swipeTargets.map {
                SwipeTargetExport(it.startX, it.startY, it.endX, it.endY, it.delayMs, it.durationMs, it.label, it.order)
            }
        )
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }
}
