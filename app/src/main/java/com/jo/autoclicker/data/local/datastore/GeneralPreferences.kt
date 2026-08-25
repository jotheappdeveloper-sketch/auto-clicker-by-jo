package com.jo.autoclicker.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.generalDataStore: DataStore<Preferences> by preferencesDataStore(name = "general_preferences")

class GeneralPreferences(private val context: Context) {
    companion object {
        val KEY_LAST_ACTIVE_PROFILE_ID = longPreferencesKey("last_active_profile_id")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_ACCESSIBILITY_DISCLOSURE_ACCEPTED = booleanPreferencesKey("accessibility_disclosure_accepted")
        val KEY_OVERLAY_DISCLOSURE_ACCEPTED = booleanPreferencesKey("overlay_disclosure_accepted")
        val KEY_APP_LANGUAGE_CODE = stringPreferencesKey("app_language_code")
    }

    val lastActiveProfileId: Flow<Long?> = context.generalDataStore.data.map { prefs ->
        prefs[KEY_LAST_ACTIVE_PROFILE_ID]
    }

    val onboardingCompleted: Flow<Boolean> = context.generalDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val accessibilityDisclosureAccepted: Flow<Boolean> = context.generalDataStore.data.map { prefs ->
        prefs[KEY_ACCESSIBILITY_DISCLOSURE_ACCEPTED] ?: false
    }

    val overlayDisclosureAccepted: Flow<Boolean> = context.generalDataStore.data.map { prefs ->
        prefs[KEY_OVERLAY_DISCLOSURE_ACCEPTED] ?: false
    }

    val appLanguageCode: Flow<String> = context.generalDataStore.data.map { prefs ->
        prefs[KEY_APP_LANGUAGE_CODE] ?: ""
    }

    suspend fun saveLastActiveProfileId(profileId: Long) {
        context.generalDataStore.edit { prefs ->
            prefs[KEY_LAST_ACTIVE_PROFILE_ID] = profileId
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.generalDataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean) {
        context.generalDataStore.edit { prefs ->
            prefs[KEY_ACCESSIBILITY_DISCLOSURE_ACCEPTED] = accepted
        }
    }

    suspend fun setOverlayDisclosureAccepted(accepted: Boolean) {
        context.generalDataStore.edit { prefs ->
            prefs[KEY_OVERLAY_DISCLOSURE_ACCEPTED] = accepted
        }
    }

    suspend fun setAppLanguageCode(languageCode: String) {
        context.generalDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE_CODE] = languageCode
        }
    }

    suspend fun reset() {
        context.generalDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
