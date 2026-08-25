package com.jo.autoclicker.domain.usecase

import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.domain.repository.ProfileRepository
import javax.inject.Inject

class CreateProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(name: String): Long {
        val profile = Profile(name = name)
        return profileRepository.insertProfile(profile)
    }
}

class DuplicateProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profileId: Long, newName: String): Long {
        val source = profileRepository.getProfileWithTargets(profileId) ?: return -1L
        val clonedProfile = source.profile.copy(
            id = 0L,
            name = newName,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val newProfileId = profileRepository.insertProfile(clonedProfile)
        
        // Clone targets
        val clonedClicks = source.clickTargets.map { it.copy(id = 0L, profileId = newProfileId) }
        profileRepository.saveClickTargets(newProfileId, clonedClicks)
        
        val clonedSwipes = source.swipeTargets.map { it.copy(id = 0L, profileId = newProfileId) }
        profileRepository.saveSwipeTargets(newProfileId, clonedSwipes)
        
        return newProfileId
    }
}

class RenameProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profileId: Long, newName: String) {
        val profile = profileRepository.getProfileById(profileId) ?: return
        profileRepository.updateProfile(profile.copy(name = newName, updatedAt = System.currentTimeMillis()))
    }
}

class DeleteProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        profileRepository.deleteProfile(profileId)
    }
}

class SwitchProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        profileRepository.setActiveProfile(profileId)
    }
}

class UpdateProfileSettingsUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profile: Profile) {
        profileRepository.updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
    }
}
