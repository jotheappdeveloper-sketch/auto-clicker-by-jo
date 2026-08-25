package com.jo.autoclicker.data.local.db.dao

import androidx.room.*
import com.jo.autoclicker.data.local.db.entity.SwipeTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SwipeTargetDao {
    @Query("SELECT * FROM swipe_targets WHERE profileId = :profileId ORDER BY orderIndex ASC")
    fun getSwipeTargetsForProfileFlow(profileId: Long): Flow<List<SwipeTargetEntity>>

    @Query("SELECT * FROM swipe_targets WHERE profileId = :profileId ORDER BY orderIndex ASC")
    suspend fun getSwipeTargetsForProfile(profileId: Long): List<SwipeTargetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwipeTarget(target: SwipeTargetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwipeTargets(targets: List<SwipeTargetEntity>)

    @Update
    suspend fun updateSwipeTarget(target: SwipeTargetEntity)

    @Delete
    suspend fun deleteSwipeTarget(target: SwipeTargetEntity)

    @Query("DELETE FROM swipe_targets WHERE profileId = :profileId")
    suspend fun deleteSwipeTargetsForProfile(profileId: Long)
}
