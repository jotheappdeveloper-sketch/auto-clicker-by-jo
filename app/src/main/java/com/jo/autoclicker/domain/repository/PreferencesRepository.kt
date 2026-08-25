package com.jo.autoclicker.domain.repository

import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    // Overlay preferences
    val fabPositionX: Flow<Int>
    val fabPositionY: Flow<Int>
    val markersVisible: Flow<Boolean>
    val animationVisible: Flow<Boolean>
    suspend fun saveFabPosition(x: Int, y: Int)
    suspend fun setMarkersVisible(visible: Boolean)
    suspend fun setAnimationVisible(visible: Boolean)
    suspend fun resetOverlayPreferences()

    // General preferences
    val lastActiveProfileId: Flow<Long?>
    val onboardingCompleted: Flow<Boolean>
    val accessibilityDisclosureAccepted: Flow<Boolean>
    val overlayDisclosureAccepted: Flow<Boolean>
    val appLanguageCode: Flow<String>
    suspend fun saveLastActiveProfileId(profileId: Long)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean)
    suspend fun setOverlayDisclosureAccepted(accepted: Boolean)
    suspend fun setAppLanguageCode(languageCode: String)
    suspend fun resetGeneralPreferences()

    // Safety preferences
    val emergencyStopEnabled: Flow<Boolean>
    val maxRunTimeAcknowledged: Flow<Boolean>
    val stopOnLock: Flow<Boolean>
    val batteryFullAlarmEnabled: Flow<Boolean>
    suspend fun setEmergencyStopEnabled(enabled: Boolean)
    suspend fun setMaxRunTimeAcknowledged(acknowledged: Boolean)
    suspend fun setStopOnLock(stopOnLock: Boolean)
    suspend fun setBatteryFullAlarmEnabled(enabled: Boolean)
    suspend fun resetSafetyPreferences()

    suspend fun resetAllPreferences()
}
