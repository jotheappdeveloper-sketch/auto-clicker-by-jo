package com.jo.autoclicker.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.overlayDataStore: DataStore<Preferences> by preferencesDataStore(name = "overlay_preferences")

class OverlayPreferences(private val context: Context) {
    companion object {
        val KEY_FAB_X = intPreferencesKey("fab_x")
        val KEY_FAB_Y = intPreferencesKey("fab_y")
        val KEY_MARKERS_VISIBLE = booleanPreferencesKey("markers_visible")
        val KEY_ANIMATION_VISIBLE = booleanPreferencesKey("animation_visible")
    }

    val fabPositionX: Flow<Int> = context.overlayDataStore.data.map { prefs ->
        prefs[KEY_FAB_X] ?: -1 // -1 means uninitialized (will center on screen)
    }

    val fabPositionY: Flow<Int> = context.overlayDataStore.data.map { prefs ->
        prefs[KEY_FAB_Y] ?: -1
    }

    val markersVisible: Flow<Boolean> = context.overlayDataStore.data.map { prefs ->
        prefs[KEY_MARKERS_VISIBLE] ?: true
    }

    val animationVisible: Flow<Boolean> = context.overlayDataStore.data.map { prefs ->
        prefs[KEY_ANIMATION_VISIBLE] ?: true
    }

    suspend fun saveFabPosition(x: Int, y: Int) {
        context.overlayDataStore.edit { prefs ->
            prefs[KEY_FAB_X] = x
            prefs[KEY_FAB_Y] = y
        }
    }

    suspend fun setMarkersVisible(visible: Boolean) {
        context.overlayDataStore.edit { prefs ->
            prefs[KEY_MARKERS_VISIBLE] = visible
        }
    }

    suspend fun setAnimationVisible(visible: Boolean) {
        context.overlayDataStore.edit { prefs ->
            prefs[KEY_ANIMATION_VISIBLE] = visible
        }
    }

    suspend fun reset() {
        context.overlayDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
