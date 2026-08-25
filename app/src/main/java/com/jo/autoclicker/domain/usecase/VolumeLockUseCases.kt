package com.jo.autoclicker.domain.usecase

import com.jo.autoclicker.domain.model.AudioStreamType
import com.jo.autoclicker.domain.model.VolumeLockConfig
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import javax.inject.Inject

class LockVolumeUseCase @Inject constructor(
    private val volumeLockRepository: VolumeLockRepository
) {
    suspend operator fun invoke(streamType: AudioStreamType, targetVolume: Int) {
        val config = VolumeLockConfig(
            streamType = streamType,
            targetVolume = targetVolume,
            isLocked = true
        )
        volumeLockRepository.saveVolumeLockConfig(config)
    }
}

class UnlockVolumeUseCase @Inject constructor(
    private val volumeLockRepository: VolumeLockRepository
) {
    suspend operator fun invoke(streamType: AudioStreamType) {
        val existing = volumeLockRepository.getVolumeLockConfigByStream(streamType)
        val targetVolume = existing?.targetVolume ?: 0
        val config = VolumeLockConfig(
            streamType = streamType,
            targetVolume = targetVolume,
            isLocked = false
        )
        volumeLockRepository.saveVolumeLockConfig(config)
    }
}
