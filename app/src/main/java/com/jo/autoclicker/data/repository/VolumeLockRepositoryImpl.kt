package com.jo.autoclicker.data.repository

import com.jo.autoclicker.data.local.db.dao.VolumeLockConfigDao
import com.jo.autoclicker.data.mapper.toDomain
import com.jo.autoclicker.data.mapper.toEntity
import com.jo.autoclicker.domain.model.AudioStreamType
import com.jo.autoclicker.domain.model.VolumeLockConfig
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VolumeLockRepositoryImpl @Inject constructor(
    private val volumeLockConfigDao: VolumeLockConfigDao
) : VolumeLockRepository {

    override fun getAllVolumeLockConfigsFlow(): Flow<List<VolumeLockConfig>> {
        return volumeLockConfigDao.getAllVolumeLockConfigsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllVolumeLockConfigs(): List<VolumeLockConfig> {
        return volumeLockConfigDao.getAllVolumeLockConfigs().map { it.toDomain() }
    }

    override suspend fun getVolumeLockConfigByStream(streamType: AudioStreamType): VolumeLockConfig? {
        return volumeLockConfigDao.getVolumeLockConfigByStream(streamType.name)?.toDomain()
    }

    override fun getVolumeLockConfigByStreamFlow(streamType: AudioStreamType): Flow<VolumeLockConfig?> {
        return volumeLockConfigDao.getVolumeLockConfigByStreamFlow(streamType.name).map { it?.toDomain() }
    }

    override suspend fun saveVolumeLockConfig(config: VolumeLockConfig) {
        val existing = volumeLockConfigDao.getVolumeLockConfigByStream(config.streamType.name)
        val id = existing?.id ?: 0L
        volumeLockConfigDao.insertVolumeLockConfig(config.toEntity().copy(id = id))
    }

    override suspend fun saveVolumeLockConfigs(configs: List<VolumeLockConfig>) {
        configs.forEach { saveVolumeLockConfig(it) }
    }
}
