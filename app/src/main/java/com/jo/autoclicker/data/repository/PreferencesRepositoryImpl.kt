package com.jo.autoclicker.data.repository

import com.jo.autoclicker.data.local.datastore.GeneralPreferences
import com.jo.autoclicker.data.local.datastore.OverlayPreferences
import com.jo.autoclicker.data.local.datastore.SafetyPreferences
import com.jo.autoclicker.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val overlayPrefs: OverlayPreferences,
    private val generalPrefs: GeneralPreferences,
    private val safetyPrefs: SafetyPreferences
) : PreferencesRepository {

    // Overlay preferences
    override val fabPositionX: Flow<Int> = overlayPrefs.fabPositionX
    override val fabPositionY: Flow<Int> = overlayPrefs.fabPositionY
    override val markersVisible: Flow<Boolean> = overlayPrefs.markersVisible
    override val animationVisible: Flow<Boolean> = overlayPrefs.animationVisible

    override suspend fun saveFabPosition(x: Int, y: Int) = overlayPrefs.saveFabPosition(x, y)
    override suspend fun setMarkersVisible(visible: Boolean) = overlayPrefs.setMarkersVisible(visible)
    override suspend fun setAnimationVisible(visible: Boolean) = overlayPrefs.setAnimationVisible(visible)
    override suspend fun resetOverlayPreferences() = overlayPrefs.reset()

    // General preferences
    override val lastActiveProfileId: Flow<Long?> = generalPrefs.lastActiveProfileId
    override val onboardingCompleted: Flow<Boolean> = generalPrefs.onboardingCompleted
    override val accessibilityDisclosureAccepted: Flow<Boolean> = generalPrefs.accessibilityDisclosureAccepted
    override val overlayDisclosureAccepted: Flow<Boolean> = generalPrefs.overlayDisclosureAccepted
    override val appLanguageCode: Flow<String> = generalPrefs.appLanguageCode

    override suspend fun saveLastActiveProfileId(profileId: Long) = generalPrefs.saveLastActiveProfileId(profileId)
    override suspend fun setOnboardingCompleted(completed: Boolean) = generalPrefs.setOnboardingCompleted(completed)
    override suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean) = generalPrefs.setAccessibilityDisclosureAccepted(accepted)
    override suspend fun setOverlayDisclosureAccepted(accepted: Boolean) = generalPrefs.setOverlayDisclosureAccepted(accepted)
    override suspend fun setAppLanguageCode(languageCode: String) = generalPrefs.setAppLanguageCode(languageCode)
    override suspend fun resetGeneralPreferences() = generalPrefs.reset()

    // Safety preferences
    override val emergencyStopEnabled: Flow<Boolean> = safetyPrefs.emergencyStopEnabled
    override val maxRunTimeAcknowledged: Flow<Boolean> = safetyPrefs.maxRunTimeAcknowledged
    override val stopOnLock: Flow<Boolean> = safetyPrefs.stopOnLock
    override val batteryFullAlarmEnabled: Flow<Boolean> = safetyPrefs.batteryFullAlarmEnabled

    override suspend fun setEmergencyStopEnabled(enabled: Boolean) = safetyPrefs.setEmergencyStopEnabled(enabled)
    override suspend fun setMaxRunTimeAcknowledged(acknowledged: Boolean) = safetyPrefs.setMaxRunTimeAcknowledged(acknowledged)
    override suspend fun setStopOnLock(stopOnLock: Boolean) = safetyPrefs.setStopOnLock(stopOnLock)
    override suspend fun setBatteryFullAlarmEnabled(enabled: Boolean) = safetyPrefs.setBatteryFullAlarmEnabled(enabled)
    override suspend fun resetSafetyPreferences() = safetyPrefs.reset()

    override suspend fun resetAllPreferences() {
        overlayPrefs.reset()
        generalPrefs.reset()
        safetyPrefs.reset()
    }
}
