package com.jo.autoclicker.data.repository

import com.jo.autoclicker.data.local.db.dao.ClickTargetDao
import com.jo.autoclicker.data.local.db.dao.ProfileDao
import com.jo.autoclicker.data.local.db.dao.SwipeTargetDao
import com.jo.autoclicker.data.mapper.toDomain
import com.jo.autoclicker.data.mapper.toEntity
import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.domain.model.ProfileWithTargets
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
    private val clickTargetDao: ClickTargetDao,
    private val swipeTargetDao: SwipeTargetDao
) : ProfileRepository {

    override fun getAllProfilesFlow(): Flow<List<Profile>> {
        return profileDao.getAllProfilesFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllProfiles(): List<Profile> {
        return profileDao.getAllProfiles().map { it.toDomain() }
    }

    override suspend fun getProfileById(id: Long): Profile? {
        return profileDao.getProfileById(id)?.toDomain()
    }

    override fun getProfileWithTargetsFlow(id: Long): Flow<ProfileWithTargets?> {
        return profileDao.getProfileWithTargetsFlow(id).map { it?.toDomain() }
    }

    override suspend fun getProfileWithTargets(id: Long): ProfileWithTargets? {
        return profileDao.getProfileWithTargets(id)?.toDomain()
    }

    override fun getActiveProfileFlow(): Flow<Profile?> {
        return profileDao.getActiveProfileFlow().map { it?.toDomain() }
    }

    override suspend fun getActiveProfile(): Profile? {
        return profileDao.getActiveProfile()?.toDomain()
    }

    override fun getActiveProfileWithTargetsFlow(): Flow<ProfileWithTargets?> {
        return profileDao.getActiveProfileWithTargetsFlow().map { it?.toDomain() }
    }

    override suspend fun getActiveProfileWithTargets(): ProfileWithTargets? {
        return profileDao.getActiveProfileWithTargets()?.toDomain()
    }

    override suspend fun insertProfile(profile: Profile): Long {
        return profileDao.insertProfile(profile.toEntity())
    }

    override suspend fun updateProfile(profile: Profile) {
        val existing = profileDao.getProfileById(profile.id)
        val isActive = existing?.isActive ?: false
        profileDao.updateProfile(profile.toEntity(isActive = isActive))
    }

    override suspend fun deleteProfile(profileId: Long) {
        val profile = profileDao.getProfileById(profileId)
        if (profile != null) {
            profileDao.deleteProfile(profile)
        }
    }

    override suspend fun setActiveProfile(profileId: Long) {
        profileDao.setActiveProfile(profileId)
    }

    // Click targets
    override fun getClickTargetsForProfileFlow(profileId: Long): Flow<List<ClickTarget>> {
        return clickTargetDao.getClickTargetsForProfileFlow(profileId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getClickTargetsForProfile(profileId: Long): List<ClickTarget> {
        return clickTargetDao.getClickTargetsForProfile(profileId).map { it.toDomain() }
    }

    override suspend fun insertClickTarget(target: ClickTarget): Long {
        return clickTargetDao.insertClickTarget(target.toEntity())
    }

    override suspend fun updateClickTarget(target: ClickTarget) {
        clickTargetDao.updateClickTarget(target.toEntity())
    }

    override suspend fun deleteClickTarget(target: ClickTarget) {
        clickTargetDao.deleteClickTarget(target.toEntity())
    }

    override suspend fun saveClickTargets(profileId: Long, targets: List<ClickTarget>) {
        clickTargetDao.deleteClickTargetsForProfile(profileId)
        clickTargetDao.insertClickTargets(targets.map { it.toEntity().copy(profileId = profileId) })
    }

    // Swipe targets
    override fun getSwipeTargetsForProfileFlow(profileId: Long): Flow<List<SwipeTarget>> {
        return swipeTargetDao.getSwipeTargetsForProfileFlow(profileId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSwipeTargetsForProfile(profileId: Long): List<SwipeTarget> {
        return swipeTargetDao.getSwipeTargetsForProfile(profileId).map { it.toDomain() }
    }

    override suspend fun insertSwipeTarget(target: SwipeTarget): Long {
        return swipeTargetDao.insertSwipeTarget(target.toEntity())
    }

    override suspend fun updateSwipeTarget(target: SwipeTarget) {
        swipeTargetDao.updateSwipeTarget(target.toEntity())
    }

    override suspend fun deleteSwipeTarget(target: SwipeTarget) {
        swipeTargetDao.deleteSwipeTarget(target.toEntity())
    }

    override suspend fun saveSwipeTargets(profileId: Long, targets: List<SwipeTarget>) {
        swipeTargetDao.deleteSwipeTargetsForProfile(profileId)
        swipeTargetDao.insertSwipeTargets(targets.map { it.toEntity().copy(profileId = profileId) })
    }

    override suspend fun deleteAllTargetsForProfile(profileId: Long) {
        clickTargetDao.deleteClickTargetsForProfile(profileId)
        swipeTargetDao.deleteSwipeTargetsForProfile(profileId)
    }
}
