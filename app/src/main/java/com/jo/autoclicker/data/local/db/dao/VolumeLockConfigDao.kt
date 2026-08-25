package com.jo.autoclicker.data.local.db.dao

import androidx.room.*
import com.jo.autoclicker.data.local.db.entity.VolumeLockConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VolumeLockConfigDao {
    @Query("SELECT * FROM volume_lock_configs")
    fun getAllVolumeLockConfigsFlow(): Flow<List<VolumeLockConfigEntity>>

    @Query("SELECT * FROM volume_lock_configs")
    suspend fun getAllVolumeLockConfigs(): List<VolumeLockConfigEntity>

    @Query("SELECT * FROM volume_lock_configs WHERE streamType = :streamType LIMIT 1")
    suspend fun getVolumeLockConfigByStream(streamType: String): VolumeLockConfigEntity?

    @Query("SELECT * FROM volume_lock_configs WHERE streamType = :streamType LIMIT 1")
    fun getVolumeLockConfigByStreamFlow(streamType: String): Flow<VolumeLockConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolumeLockConfig(config: VolumeLockConfigEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolumeLockConfigs(configs: List<VolumeLockConfigEntity>)

    @Update
    suspend fun updateVolumeLockConfig(config: VolumeLockConfigEntity)

    @Delete
    suspend fun deleteVolumeLockConfig(config: VolumeLockConfigEntity)
}
