package com.jo.autoclicker.ui.screen.targets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.usecase.ManageClickTargetsUseCase
import com.jo.autoclicker.domain.usecase.ManageSwipeTargetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TargetManagementViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val manageClickTargetsUseCase: ManageClickTargetsUseCase,
    private val manageSwipeTargetsUseCase: ManageSwipeTargetsUseCase
) : ViewModel() {

    val activeProfile = profileRepository.getActiveProfileWithTargetsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addClickTarget(x: Float, y: Float) {
        val currentProfile = activeProfile.value?.profile ?: return
        val currentClicks = activeProfile.value?.clickTargets ?: emptyList()
        val order = currentClicks.size
        viewModelScope.launch {
            manageClickTargetsUseCase.addClickTarget(
                ClickTarget(
                    profileId = currentProfile.id,
                    x = x,
                    y = y,
                    delayMs = 0L,
                    label = "Click ${order + 1}",
                    order = order
                )
            )
        }
    }

    fun addSwipeTarget(startX: Float, startY: Float, endX: Float, endY: Float) {
        val currentProfile = activeProfile.value?.profile ?: return
        val currentSwipes = activeProfile.value?.swipeTargets ?: emptyList()
        val order = currentSwipes.size
        viewModelScope.launch {
            manageSwipeTargetsUseCase.addSwipeTarget(
                SwipeTarget(
                    profileId = currentProfile.id,
                    startX = startX,
                    startY = startY,
                    endX = endX,
                    endY = endY,
                    delayMs = 0L,
                    durationMs = 500L,
                    label = "Swipe ${order + 1}",
                    order = order
                )
            )
        }
    }

    fun updateClickTarget(target: ClickTarget) {
        viewModelScope.launch {
            manageClickTargetsUseCase.updateClickTarget(target)
        }
    }

    fun deleteClickTarget(target: ClickTarget) {
        viewModelScope.launch {
            manageClickTargetsUseCase.deleteClickTarget(target)
            activeProfile.value?.let { active ->
                val remaining = active.clickTargets.filter { it.id != target.id }
                manageClickTargetsUseCase.updateClickTargetsOrder(active.profile.id, remaining)
            }
        }
    }

    fun updateSwipeTarget(target: SwipeTarget) {
        viewModelScope.launch {
            manageSwipeTargetsUseCase.updateSwipeTarget(target)
        }
    }

    fun deleteSwipeTarget(target: SwipeTarget) {
        viewModelScope.launch {
            manageSwipeTargetsUseCase.deleteSwipeTarget(target)
            activeProfile.value?.let { active ->
                val remaining = active.swipeTargets.filter { it.id != target.id }
                manageSwipeTargetsUseCase.updateSwipeTargetsOrder(active.profile.id, remaining)
            }
        }
    }
}
