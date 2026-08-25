package com.jo.autoclicker.domain.usecase

import android.content.Context
import android.content.Intent
import com.jo.autoclicker.domain.repository.ProfileRepository
import javax.inject.Inject

class StartAutomationUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(context: Context): Boolean {
        val activeProfile = profileRepository.getActiveProfileWithTargets() ?: return false
        val clickCount = activeProfile.clickTargets.size
        val swipeCount = activeProfile.swipeTargets.size
        if (clickCount == 0 && swipeCount == 0) return false

        val intent = Intent("com.jo.autoclicker.ACTION_START_AUTOMATION").apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)
        return true
    }
}

class StopAutomationUseCase @Inject constructor() {
    operator fun invoke(context: Context) {
        val intent = Intent("com.jo.autoclicker.ACTION_STOP_AUTOMATION").apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)
    }
}
