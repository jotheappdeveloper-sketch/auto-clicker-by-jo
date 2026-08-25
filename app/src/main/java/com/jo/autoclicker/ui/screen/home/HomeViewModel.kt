package com.jo.autoclicker.ui.screen.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.usecase.CheckPermissionsUseCase
import com.jo.autoclicker.ui.overlay.OverlayManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val preferencesRepository: PreferencesRepository,
    private val checkPermissionsUseCase: CheckPermissionsUseCase,
    private val overlayManager: OverlayManager
) : ViewModel() {

    private val _permissionStatus = MutableStateFlow(
        CheckPermissionsUseCase.PermissionStatus(
            isAccessibilityEnabled = false,
            isOverlayGranted = false,
            isNotificationGranted = false
        )
    )
    val permissionStatus: StateFlow<CheckPermissionsUseCase.PermissionStatus> = _permissionStatus.asStateFlow()

    val activeProfile = profileRepository.getActiveProfileWithTargetsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProfiles = profileRepository.getAllProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isServiceRunning = overlayManager.isServiceRunning

    val batteryFullAlarmEnabled = preferencesRepository.batteryFullAlarmEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            val lastActiveId = preferencesRepository.lastActiveProfileId.first()
            if (lastActiveId != null) {
                profileRepository.setActiveProfile(lastActiveId)
            } else {
                val profiles = profileRepository.getAllProfiles()
                if (profiles.isNotEmpty()) {
                    profileRepository.setActiveProfile(profiles.first().id)
                }
            }
        }
    }

    fun checkPermissions(context: Context) {
        _permissionStatus.value = checkPermissionsUseCase(context)
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            profileRepository.setActiveProfile(profileId)
            preferencesRepository.saveLastActiveProfileId(profileId)
        }
    }

    fun updateProfileSettings(profile: Profile) {
        viewModelScope.launch {
            profileRepository.updateProfile(profile)
        }
    }

    fun setBatteryFullAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setBatteryFullAlarmEnabled(enabled)
        }
    }
}
