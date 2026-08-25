package com.jo.autoclicker.ui.screen.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.usecase.CreateProfileUseCase
import com.jo.autoclicker.domain.usecase.DeleteProfileUseCase
import com.jo.autoclicker.domain.usecase.DuplicateProfileUseCase
import com.jo.autoclicker.domain.usecase.RenameProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileListViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val createProfileUseCase: CreateProfileUseCase,
    private val duplicateProfileUseCase: DuplicateProfileUseCase,
    private val renameProfileUseCase: RenameProfileUseCase,
    private val deleteProfileUseCase: DeleteProfileUseCase
) : ViewModel() {

    val profiles = profileRepository.getAllProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createProfile(name: String) {
        viewModelScope.launch {
            createProfileUseCase(name)
        }
    }

    fun duplicateProfile(profileId: Long, newName: String) {
        viewModelScope.launch {
            duplicateProfileUseCase(profileId, newName)
        }
    }

    fun renameProfile(profileId: Long, newName: String) {
        viewModelScope.launch {
            renameProfileUseCase(profileId, newName)
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            deleteProfileUseCase(profileId)
        }
    }

    fun selectProfile(profileId: Long) {
        viewModelScope.launch {
            profileRepository.setActiveProfile(profileId)
        }
    }
}
