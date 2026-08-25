package com.jo.autoclicker.domain.usecase

import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.domain.repository.ProfileRepository
import javax.inject.Inject

class ManageClickTargetsUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend fun addClickTarget(target: ClickTarget): Long {
        return profileRepository.insertClickTarget(target)
    }

    suspend fun updateClickTarget(target: ClickTarget) {
        profileRepository.updateClickTarget(target)
    }

    suspend fun deleteClickTarget(target: ClickTarget) {
        profileRepository.deleteClickTarget(target)
    }

    suspend fun updateClickTargetsOrder(profileId: Long, targets: List<ClickTarget>) {
        val reordered = targets.mapIndexed { index, target ->
            target.copy(order = index)
        }
        profileRepository.saveClickTargets(profileId, reordered)
    }
}

class ManageSwipeTargetsUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend fun addSwipeTarget(target: SwipeTarget): Long {
        return profileRepository.insertSwipeTarget(target)
    }

    suspend fun updateSwipeTarget(target: SwipeTarget) {
        profileRepository.updateSwipeTarget(target)
    }

    suspend fun deleteSwipeTarget(target: SwipeTarget) {
        profileRepository.deleteSwipeTarget(target)
    }

    suspend fun updateSwipeTargetsOrder(profileId: Long, targets: List<SwipeTarget>) {
        val reordered = targets.mapIndexed { index, target ->
            target.copy(order = index)
        }
        profileRepository.saveSwipeTargets(profileId, reordered)
    }
}
