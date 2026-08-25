package com.jo.autoclicker.ui.theme

import androidx.compose.ui.graphics.Color

// ──────────────────────────────────────────────
// Primary palette
// ──────────────────────────────────────────────

/** Soft indigo accent – primary interactive color. */
val Primary = Color(0xFF7C8BFF)

/** Deeper indigo – pressed / variant state. */
val PrimaryVariant = Color(0xFF5C6AE6)

/** Teal accent – secondary highlights & toggles. */
val Secondary = Color(0xFF64DFDF)

// ──────────────────────────────────────────────
// Surface colors  (darkest → lightest)
// ──────────────────────────────────────────────

/** Deep background – main scaffold. */
val SurfaceDark = Color(0xFF0D0D14)

/** Slightly lighter background – content area. */
val SurfaceDim = Color(0xFF121218)

/** Card / container background. */
val SurfaceContainer = Color(0xFF1A1A24)

/** Elevated card background. */
val SurfaceContainerHigh = Color(0xFF222230)

/** Highest-elevation container. */
val SurfaceContainerHighest = Color(0xFF2A2A3A)

// ──────────────────────────────────────────────
// Smoked glass
// ──────────────────────────────────────────────

/** Semi-transparent smoked grey – used by FAB backgrounds. */
val SmokedGlass = Color(0x80404040)

/** Overlay backdrop for modals / bottom-sheets. */
val SmokedOverlay = Color(0x66000000)

/** Glass card fill (white @ 8 %). */
val GlassSurface = Color(0x14FFFFFF)

/** Glass card border (white @ 20 %). */
val GlassBorder = Color(0x33FFFFFF)

// ──────────────────────────────────────────────
// Text / On-surface
// ──────────────────────────────────────────────

/** Primary text – high emphasis. */
val OnSurfacePrimary = Color(0xFFE8E8F0)

/** Secondary text – medium emphasis. */
val OnSurfaceSecondary = Color(0xFF9898A8)

/** Tertiary / hint text – low emphasis. */
val OnSurfaceTertiary = Color(0xFF6A6A78)

// ──────────────────────────────────────────────
// Status colors
// ──────────────────────────────────────────────

/** Running / active / success. */
val StatusActive = Color(0xFF66D9A0)

/** Stop / error / destructive. */
val StatusStop = Color(0xFFFF6B6B)

/** Warning / caution. */
val StatusWarning = Color(0xFFFFB74D)

/** Informational. */
val StatusInfo = Color(0xFF64B5F6)

// ──────────────────────────────────────────────
// Marker colors  (overlay touch indicators)
// ──────────────────────────────────────────────

/** Click marker – white. */
val MarkerClick = Color(0xFFFFFFFF)

/** Swipe-start marker – green tint. */
val MarkerSwipeStart = Color(0xFF66D9A0)

/** Swipe-end marker – red tint. */
val MarkerSwipeEnd = Color(0xFFFF6B6B)
