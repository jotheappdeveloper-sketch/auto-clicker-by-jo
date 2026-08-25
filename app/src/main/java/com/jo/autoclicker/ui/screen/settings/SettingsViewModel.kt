package com.jo.autoclicker.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val profileRepository: ProfileRepository,
    private val volumeLockRepository: VolumeLockRepository
) : ViewModel() {

    val emergencyStopEnabled = preferencesRepository.emergencyStopEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val stopOnLock = preferencesRepository.stopOnLock
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val batteryFullAlarmEnabled = preferencesRepository.batteryFullAlarmEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val markersVisible = preferencesRepository.markersVisible
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val animationVisible = preferencesRepository.animationVisible
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setEmergencyStopEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setEmergencyStopEnabled(enabled)
        }
    }

    fun setStopOnLock(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setStopOnLock(enabled)
        }
    }

    fun setBatteryFullAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setBatteryFullAlarmEnabled(enabled)
        }
    }

    fun setMarkersVisible(visible: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setMarkersVisible(visible)
        }
    }

    fun setAnimationVisible(visible: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAnimationVisible(visible)
        }
    }

    fun resetOverlaySettings() {
        viewModelScope.launch {
            preferencesRepository.resetOverlayPreferences()
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            preferencesRepository.resetAllPreferences()
            
            val profiles = profileRepository.getAllProfiles()
            profiles.forEach { profileRepository.deleteProfile(it.id) }
            
            val locks = volumeLockRepository.getAllVolumeLockConfigs()
            locks.forEach { volumeLockRepository.saveVolumeLockConfig(it.copy(isLocked = false, targetVolume = 0)) }
        }
    }
}
