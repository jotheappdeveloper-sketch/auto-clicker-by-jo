package com.jo.autoclicker.domain.usecase

import com.jo.autoclicker.domain.model.*
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import com.jo.autoclicker.util.DataExporter
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ExportProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dataExporter: DataExporter
) {
    suspend operator fun invoke(profileId: Long): String? {
        val profileWithTargets = profileRepository.getProfileWithTargets(profileId) ?: return null
        return dataExporter.exportProfile(profileWithTargets)
    }
}

class ExportAllDataUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val volumeLockRepository: VolumeLockRepository,
    private val preferencesRepository: PreferencesRepository,
    private val dataExporter: DataExporter
) {
    suspend operator fun invoke(): String {
        val profiles = profileRepository.getAllProfiles().map {
            profileRepository.getProfileWithTargets(it.id)!!
        }
        val volumeLocks = volumeLockRepository.getAllVolumeLockConfigs()
        val markersVisible = preferencesRepository.markersVisible.first()
        val animationVisible = preferencesRepository.animationVisible.first()
        val emergencyStop = preferencesRepository.emergencyStopEnabled.first()
        val stopOnLock = preferencesRepository.stopOnLock.first()

        return dataExporter.exportAllData(
            profiles = profiles,
            volumeLocks = volumeLocks,
            markersVisible = markersVisible,
            animationVisible = animationVisible,
            emergencyStop = emergencyStop,
            stopOnLock = stopOnLock
        )
    }
}

class ImportDataUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val volumeLockRepository: VolumeLockRepository,
    private val preferencesRepository: PreferencesRepository,
    private val dataExporter: DataExporter
) {
    suspend operator fun invoke(jsonString: String, replaceAll: Boolean): Boolean {
        return try {
            val backup = dataExporter.importData(jsonString)
            
            if (replaceAll) {
                val existing = profileRepository.getAllProfiles()
                existing.forEach { profileRepository.deleteProfile(it.id) }
            }

            backup.profiles.forEach { profileExport ->
                val profile = Profile(
                    name = profileExport.name,
                    mode = try { TargetMode.valueOf(profileExport.mode) } catch (e: Exception) { TargetMode.SINGLE },
                    clickDelayMs = profileExport.clickDelayMs,
                    swipeDelayMs = profileExport.swipeDelayMs,
                    swipeDurationMs = profileExport.swipeDurationMs,
                    stopMode = try { StopMode.valueOf(profileExport.stopMode) } catch (e: Exception) { StopMode.INDEFINITE },
                    stopCycles = profileExport.stopCycles,
                    stopTimeMinutes = profileExport.stopTimeMinutes
                )
                val newProfileId = profileRepository.insertProfile(profile)
                
                val clickTargets = profileExport.clickTargets.map {
                    ClickTarget(
                        profileId = newProfileId,
                        x = it.x,
                        y = it.y,
                        delayMs = it.delayMs,
                        label = it.label,
                        order = it.order
                    )
                }
                profileRepository.saveClickTargets(newProfileId, clickTargets)

                val swipeTargets = profileExport.swipeTargets.map {
                    SwipeTarget(
                        profileId = newProfileId,
                        startX = it.startX,
                        startY = it.startY,
                        endX = it.endX,
                        endY = it.endY,
                        delayMs = it.delayMs,
                        durationMs = it.durationMs,
                        label = it.label,
                        order = it.order
                    )
                }
                profileRepository.saveSwipeTargets(newProfileId, swipeTargets)
            }

            if (backup.volumeLockConfigs.isNotEmpty()) {
                val locks = backup.volumeLockConfigs.map {
                    VolumeLockConfig(
                        streamType = try { AudioStreamType.valueOf(it.streamType) } catch (e: Exception) { AudioStreamType.MUSIC },
                        targetVolume = it.targetVolume,
                        isLocked = it.isLocked
                    )
                }
                volumeLockRepository.saveVolumeLockConfigs(locks)
            }

            backup.preferences?.let { prefs ->
                preferencesRepository.setMarkersVisible(prefs.markersVisible)
                preferencesRepository.setAnimationVisible(prefs.animationVisible)
                preferencesRepository.setEmergencyStopEnabled(prefs.emergencyStopEnabled)
                preferencesRepository.setStopOnLock(prefs.stopOnLock)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
