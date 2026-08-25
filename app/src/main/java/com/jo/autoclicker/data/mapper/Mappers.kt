package com.jo.autoclicker.data.mapper

import com.jo.autoclicker.data.local.db.entity.ClickTargetEntity
import com.jo.autoclicker.data.local.db.entity.ProfileEntity
import com.jo.autoclicker.data.local.db.entity.ProfileWithTargets as EntityProfileWithTargets
import com.jo.autoclicker.data.local.db.entity.SwipeTargetEntity
import com.jo.autoclicker.data.local.db.entity.VolumeLockConfigEntity
import com.jo.autoclicker.domain.model.*

fun ProfileEntity.toDomain(): Profile = Profile(
    id = id,
    name = name,
    mode = try { TargetMode.valueOf(mode) } catch (e: Exception) { TargetMode.SINGLE },
    clickDelayMs = clickDelayMs,
    swipeDelayMs = swipeDelayMs,
    swipeDurationMs = swipeDurationMs,
    stopMode = try { StopMode.valueOf(stopMode) } catch (e: Exception) { StopMode.INDEFINITE },
    stopCycles = stopCycles,
    stopTimeMinutes = stopTimeMinutes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Profile.toEntity(isActive: Boolean = false): ProfileEntity = ProfileEntity(
    id = id,
    name = name,
    mode = mode.name,
    clickDelayMs = clickDelayMs,
    swipeDelayMs = swipeDelayMs,
    swipeDurationMs = swipeDurationMs,
    stopMode = stopMode.name,
    stopCycles = stopCycles,
    stopTimeMinutes = stopTimeMinutes,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ClickTargetEntity.toDomain(): ClickTarget = ClickTarget(
    id = id,
    profileId = profileId,
    x = x,
    y = y,
    delayMs = delayMs,
    label = label,
    order = orderIndex
)

fun ClickTarget.toEntity(): ClickTargetEntity = ClickTargetEntity(
    id = id,
    profileId = profileId,
    x = x,
    y = y,
    delayMs = delayMs,
    label = label,
    orderIndex = order
)

fun SwipeTargetEntity.toDomain(): SwipeTarget = SwipeTarget(
    id = id,
    profileId = profileId,
    startX = startX,
    startY = startY,
    endX = endX,
    endY = endY,
    delayMs = delayMs,
    durationMs = durationMs,
    label = label,
    order = orderIndex
)

fun SwipeTarget.toEntity(): SwipeTargetEntity = SwipeTargetEntity(
    id = id,
    profileId = profileId,
    startX = startX,
    startY = startY,
    endX = endX,
    endY = endY,
    delayMs = delayMs,
    durationMs = durationMs,
    label = label,
    orderIndex = order
)

fun VolumeLockConfigEntity.toDomain(): VolumeLockConfig = VolumeLockConfig(
    streamType = try { AudioStreamType.valueOf(streamType) } catch (e: Exception) { AudioStreamType.MUSIC },
    targetVolume = targetVolume,
    isLocked = isLocked
)

fun VolumeLockConfig.toEntity(isEnabled: Boolean = true): VolumeLockConfigEntity = VolumeLockConfigEntity(
    streamType = streamType.name,
    targetVolume = targetVolume,
    isLocked = isLocked,
    isEnabled = isEnabled
)

fun EntityProfileWithTargets.toDomain(): ProfileWithTargets = ProfileWithTargets(
    profile = profile.toDomain(),
    clickTargets = clickTargets.map { it.toDomain() }.sortedBy { it.order },
    swipeTargets = swipeTargets.map { it.toDomain() }.sortedBy { it.order }
)
