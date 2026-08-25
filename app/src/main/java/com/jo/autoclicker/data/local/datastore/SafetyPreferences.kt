package com.jo.autoclicker.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.safetyDataStore: DataStore<Preferences> by preferencesDataStore(name = "safety_preferences")

class SafetyPreferences(private val context: Context) {
    companion object {
        val KEY_EMERGENCY_STOP_ENABLED = booleanPreferencesKey("emergency_stop_enabled")
        val KEY_MAX_RUN_TIME_ACKNOWLEDGED = booleanPreferencesKey("max_run_time_acknowledged")
        val KEY_STOP_ON_LOCK = booleanPreferencesKey("stop_on_lock")
        val KEY_BATTERY_FULL_ALARM_ENABLED = booleanPreferencesKey("battery_full_alarm_enabled")
    }

    val emergencyStopEnabled: Flow<Boolean> = context.safetyDataStore.data.map { prefs ->
        prefs[KEY_EMERGENCY_STOP_ENABLED] ?: true
    }

    val maxRunTimeAcknowledged: Flow<Boolean> = context.safetyDataStore.data.map { prefs ->
        prefs[KEY_MAX_RUN_TIME_ACKNOWLEDGED] ?: false
    }

    val stopOnLock: Flow<Boolean> = context.safetyDataStore.data.map { prefs ->
        prefs[KEY_STOP_ON_LOCK] ?: true
    }

    val batteryFullAlarmEnabled: Flow<Boolean> = context.safetyDataStore.data.map { prefs ->
        prefs[KEY_BATTERY_FULL_ALARM_ENABLED] ?: false
    }

    suspend fun setEmergencyStopEnabled(enabled: Boolean) {
        context.safetyDataStore.edit { prefs ->
            prefs[KEY_EMERGENCY_STOP_ENABLED] = enabled
        }
    }

    suspend fun setMaxRunTimeAcknowledged(acknowledged: Boolean) {
        context.safetyDataStore.edit { prefs ->
            prefs[KEY_MAX_RUN_TIME_ACKNOWLEDGED] = acknowledged
        }
    }

    suspend fun setStopOnLock(stopOnLock: Boolean) {
        context.safetyDataStore.edit { prefs ->
            prefs[KEY_STOP_ON_LOCK] = stopOnLock
        }
    }

    suspend fun setBatteryFullAlarmEnabled(enabled: Boolean) {
        context.safetyDataStore.edit { prefs ->
            prefs[KEY_BATTERY_FULL_ALARM_ENABLED] = enabled
        }
    }

    suspend fun reset() {
        context.safetyDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
