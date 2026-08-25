package com.jo.autoclicker.domain.repository

import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.domain.model.ProfileWithTargets
import com.jo.autoclicker.domain.model.SwipeTarget
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getAllProfilesFlow(): Flow<List<Profile>>
    suspend fun getAllProfiles(): List<Profile>
    suspend fun getProfileById(id: Long): Profile?
    fun getProfileWithTargetsFlow(id: Long): Flow<ProfileWithTargets?>
    suspend fun getProfileWithTargets(id: Long): ProfileWithTargets?
    fun getActiveProfileFlow(): Flow<Profile?>
    suspend fun getActiveProfile(): Profile?
    fun getActiveProfileWithTargetsFlow(): Flow<ProfileWithTargets?>
    suspend fun getActiveProfileWithTargets(): ProfileWithTargets?
    
    suspend fun insertProfile(profile: Profile): Long
    suspend fun updateProfile(profile: Profile)
    suspend fun deleteProfile(profileId: Long)
    suspend fun setActiveProfile(profileId: Long)
    
    // Click targets
    fun getClickTargetsForProfileFlow(profileId: Long): Flow<List<ClickTarget>>
    suspend fun getClickTargetsForProfile(profileId: Long): List<ClickTarget>
    suspend fun insertClickTarget(target: ClickTarget): Long
    suspend fun updateClickTarget(target: ClickTarget)
    suspend fun deleteClickTarget(target: ClickTarget)
    suspend fun saveClickTargets(profileId: Long, targets: List<ClickTarget>)

    // Swipe targets
    fun getSwipeTargetsForProfileFlow(profileId: Long): Flow<List<SwipeTarget>>
    suspend fun getSwipeTargetsForProfile(profileId: Long): List<SwipeTarget>
    suspend fun insertSwipeTarget(target: SwipeTarget): Long
    suspend fun updateSwipeTarget(target: SwipeTarget)
    suspend fun deleteSwipeTarget(target: SwipeTarget)
    suspend fun saveSwipeTargets(profileId: Long, targets: List<SwipeTarget>)

    suspend fun deleteAllTargetsForProfile(profileId: Long)
}
