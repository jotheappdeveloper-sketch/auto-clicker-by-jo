package com.jo.autoclicker.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Small corner radius – chips, badges, compact items. */
val SmallShape: Shape = RoundedCornerShape(8.dp)

/** Medium corner radius – cards, dialogs. */
val MediumShape: Shape = RoundedCornerShape(12.dp)

/** Large corner radius – bottom-sheets, prominent cards. */
val LargeShape: Shape = RoundedCornerShape(16.dp)

/** Extra-large corner radius – hero cards, onboarding panels. */
val ExtraLargeShape: Shape = RoundedCornerShape(24.dp)

/** Fully rounded pill – segmented-control segments, tag chips. */
val PillShape: Shape = RoundedCornerShape(50)

/** Circular shape – FABs, avatar containers. */
val FabShape: Shape = CircleShape

/**
 * Material3 [Shapes] set wired to the custom radii above.
 *
 * Material components automatically pick from these when rendering
 * small / medium / large surfaces.
 */
val AutoClickerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
