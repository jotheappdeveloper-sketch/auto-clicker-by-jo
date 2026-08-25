package com.jo.autoclicker.domain.model

/**
 * Defines how the auto-clicker iterates through configured targets.
 */
enum class TargetMode {
    /** Executes a single click/swipe target repeatedly. */
    SINGLE,

    /** Cycles through multiple targets in the configured order. */
    MULTI
}

/**
 * Determines when the automation session should stop.
 */
enum class StopMode {
    /** Runs until manually stopped by the user. */
    INDEFINITE,

    /** Stops after completing a specified number of cycles. */
    CYCLE_COUNT,

    /** Stops after a specified duration has elapsed. */
    TIMER
}

/**
 * Android audio stream types that can be volume-locked.
 *
 * Each entry maps to its corresponding [android.media.AudioManager] stream constant.
 */
enum class AudioStreamType(val streamConstant: Int) {
    /** Music and media playback. Maps to [android.media.AudioManager.STREAM_MUSIC]. */
    MUSIC(3),

    /** Phone call audio. Maps to [android.media.AudioManager.STREAM_VOICE_CALL]. */
    VOICE_CALL(0),

    /** Ringer and notification volume. Maps to [android.media.AudioManager.STREAM_RING]. */
    RING(2),

    /** Alarm volume. Maps to [android.media.AudioManager.STREAM_ALARM]. */
    ALARM(4),

    /** Notification volume. Maps to [android.media.AudioManager.STREAM_NOTIFICATION]. */
    NOTIFICATION(5),

    /** System sounds (key clicks, etc.). Maps to [android.media.AudioManager.STREAM_SYSTEM]. */
    SYSTEM(1),

    /** Bluetooth SCO audio. Maps to [android.media.AudioManager.STREAM_BLUETOOTH_SCO]. */
    BLUETOOTH_SCO(6)
}
