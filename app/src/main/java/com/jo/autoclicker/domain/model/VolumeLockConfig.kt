package com.jo.autoclicker.domain.model

/**
 * Configuration for locking a specific audio stream to a target volume level.
 *
 * When [isLocked] is `true`, the volume-lock service will continuously enforce
 * [targetVolume] for the given [streamType], reverting any user or system changes.
 *
 * @property streamType The audio stream this configuration applies to.
 * @property targetVolume The volume level to enforce (0 to stream max).
 * @property isLocked Whether the volume lock is currently active.
 */
data class VolumeLockConfig(
    val streamType: AudioStreamType,
    val targetVolume: Int = 0,
    val isLocked: Boolean = false
)
