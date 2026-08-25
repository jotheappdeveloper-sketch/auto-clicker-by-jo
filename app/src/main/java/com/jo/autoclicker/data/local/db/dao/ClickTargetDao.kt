package com.jo.autoclicker.data.local.db.dao

import androidx.room.*
import com.jo.autoclicker.data.local.db.entity.ClickTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClickTargetDao {
    @Query("SELECT * FROM click_targets WHERE profileId = :profileId ORDER BY orderIndex ASC")
    fun getClickTargetsForProfileFlow(profileId: Long): Flow<List<ClickTargetEntity>>

    @Query("SELECT * FROM click_targets WHERE profileId = :profileId ORDER BY orderIndex ASC")
    suspend fun getClickTargetsForProfile(profileId: Long): List<ClickTargetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClickTarget(target: ClickTargetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClickTargets(targets: List<ClickTargetEntity>)

    @Update
    suspend fun updateClickTarget(target: ClickTargetEntity)

    @Delete
    suspend fun deleteClickTarget(target: ClickTargetEntity)

    @Query("DELETE FROM click_targets WHERE profileId = :profileId")
    suspend fun deleteClickTargetsForProfile(profileId: Long)
}
