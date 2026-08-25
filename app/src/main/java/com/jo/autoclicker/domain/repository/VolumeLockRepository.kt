package com.jo.autoclicker.domain.repository

import com.jo.autoclicker.domain.model.AudioStreamType
import com.jo.autoclicker.domain.model.VolumeLockConfig
import kotlinx.coroutines.flow.Flow

interface VolumeLockRepository {
    fun getAllVolumeLockConfigsFlow(): Flow<List<VolumeLockConfig>>
    suspend fun getAllVolumeLockConfigs(): List<VolumeLockConfig>
    suspend fun getVolumeLockConfigByStream(streamType: AudioStreamType): VolumeLockConfig?
    fun getVolumeLockConfigByStreamFlow(streamType: AudioStreamType): Flow<VolumeLockConfig?>
    suspend fun saveVolumeLockConfig(config: VolumeLockConfig)
    suspend fun saveVolumeLockConfigs(configs: List<VolumeLockConfig>)
}
