package com.jo.autoclicker.domain.model

/**
 * Aggregate model that bundles a [Profile] together with all of its associated targets.
 *
 * This is the primary data structure consumed by the automation engine and
 * by export/import operations, providing a complete snapshot of a profile's
 * configuration.
 *
 * @property profile The profile containing timing and mode settings.
 * @property clickTargets All click targets belonging to this profile, ordered by [ClickTarget.order].
 * @property swipeTargets All swipe targets belonging to this profile, ordered by [SwipeTarget.order].
 */
data class ProfileWithTargets(
    val profile: Profile,
    val clickTargets: List<ClickTarget>,
    val swipeTargets: List<SwipeTarget>
)
