package com.jo.autoclicker.ui.screen.volumelock

import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.model.AudioStreamType
import com.jo.autoclicker.domain.model.VolumeLockConfig
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import com.jo.autoclicker.domain.usecase.LockVolumeUseCase
import com.jo.autoclicker.domain.usecase.UnlockVolumeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VolumeLockViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val volumeLockRepository: VolumeLockRepository,
    private val lockVolumeUseCase: LockVolumeUseCase,
    private val unlockVolumeUseCase: UnlockVolumeUseCase
) : ViewModel() {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    val volumeLockConfigs = volumeLockRepository.getAllVolumeLockConfigsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentVolumes = MutableStateFlow<Map<AudioStreamType, Int>>(emptyMap())
    val currentVolumes: StateFlow<Map<AudioStreamType, Int>> = _currentVolumes

    init {
        ensureAllStreamsExist()
        refreshCurrentVolumes()
    }

    private fun ensureAllStreamsExist() {
        viewModelScope.launch {
            val currentConfigs = volumeLockRepository.getAllVolumeLockConfigs()
            val existingStreams = currentConfigs.map { it.streamType }.toSet()
            val missingStreams = AudioStreamType.entries.filter { it !in existingStreams }
            
            if (missingStreams.isNotEmpty()) {
                val newConfigs = missingStreams.map { stream ->
                    VolumeLockConfig(streamType = stream, isLocked = false, targetVolume = 0)
                }
                volumeLockRepository.saveVolumeLockConfigs(newConfigs)
            }
        }
    }

    fun refreshCurrentVolumes() {
        val volumes = AudioStreamType.entries.associateWith { stream ->
            try {
                audioManager.getStreamVolume(stream.streamConstant)
            } catch (e: Exception) {
                0
            }
        }
        _currentVolumes.value = volumes
    }

    fun getStreamMaxVolume(streamType: AudioStreamType): Int {
        return try {
            audioManager.getStreamMaxVolume(streamType.streamConstant)
        } catch (e: Exception) {
            15
        }
    }

    fun toggleLock(streamType: AudioStreamType, isLocked: Boolean, currentVolumeValue: Int) {
        viewModelScope.launch {
            if (isLocked) {
                lockVolumeUseCase(streamType, currentVolumeValue)
            } else {
                unlockVolumeUseCase(streamType)
            }
            refreshCurrentVolumes()
            checkAndSyncService()
        }
    }

    fun updateTargetVolume(streamType: AudioStreamType, targetVolume: Int) {
        viewModelScope.launch {
            val existing = volumeLockRepository.getVolumeLockConfigByStream(streamType)
            val isLocked = existing?.isLocked ?: false
            val config = VolumeLockConfig(
                streamType = streamType,
                targetVolume = targetVolume,
                isLocked = isLocked
            )
            volumeLockRepository.saveVolumeLockConfig(config)
            refreshCurrentVolumes()
            checkAndSyncService()
        }
    }

    private fun checkAndSyncService() {
        viewModelScope.launch {
            val configs = volumeLockRepository.getAllVolumeLockConfigs()
            val anyLocked = configs.any { it.isLocked }
            if (anyLocked) {
                if (!com.jo.autoclicker.service.VolumeLockService.isServiceRunning) {
                    com.jo.autoclicker.service.VolumeLockService.start(context)
                }
            } else {
                if (com.jo.autoclicker.service.VolumeLockService.isServiceRunning) {
                    com.jo.autoclicker.service.VolumeLockService.stop(context)
                }
            }
        }
    }
}
