package com.jo.autoclicker.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Room relationship wrapper that bundles a [ProfileEntity] together with
 * every [ClickTargetEntity] and [SwipeTargetEntity] that belongs to it.
 *
 * Used with `@Transaction` DAO queries so that Room fetches the parent
 * profile and both child lists in a single consistent read.
 *
 * @property profile The parent profile row.
 * @property clickTargets All click targets whose `profileId` matches
 *   [profile]'s `id`.
 * @property swipeTargets All swipe targets whose `profileId` matches
 *   [profile]'s `id`.
 */
data class ProfileWithTargets(
    @Embedded
    val profile: ProfileEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "profileId",
    )
    val clickTargets: List<ClickTargetEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "profileId",
    )
    val swipeTargets: List<SwipeTargetEntity>,
)
