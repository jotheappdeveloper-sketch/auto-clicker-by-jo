package com.jo.autoclicker.data.local.db.dao

import androidx.room.*
import com.jo.autoclicker.data.local.db.entity.ProfileEntity
import com.jo.autoclicker.data.local.db.entity.ProfileWithTargets
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY updatedAt DESC")
    fun getAllProfilesFlow(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles ORDER BY updatedAt DESC")
    suspend fun getAllProfiles(): List<ProfileEntity>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): ProfileEntity?

    @Transaction
    @Query("SELECT * FROM profiles WHERE id = :id")
    fun getProfileWithTargetsFlow(id: Long): Flow<ProfileWithTargets?>

    @Transaction
    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileWithTargets(id: Long): ProfileWithTargets?

    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfileFlow(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfile(): ProfileEntity?

    @Transaction
    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfileWithTargetsFlow(): Flow<ProfileWithTargets?>

    @Transaction
    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfileWithTargets(): ProfileWithTargets?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET isActive = 0")
    suspend fun clearActiveProfile()

    @Transaction
    suspend fun setActiveProfile(profileId: Long) {
        clearActiveProfile()
        val profile = getProfileById(profileId)
        if (profile != null) {
            updateProfile(profile.copy(isActive = true, updatedAt = System.currentTimeMillis()))
        }
    }
}
