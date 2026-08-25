package com.jo.autoclicker.domain.usecase

import android.content.Context
import com.jo.autoclicker.util.AccessibilityHelper
import com.jo.autoclicker.util.PermissionHelper
import javax.inject.Inject

class CheckPermissionsUseCase @Inject constructor() {
    
    data class PermissionStatus(
        val isAccessibilityEnabled: Boolean,
        val isOverlayGranted: Boolean,
        val isNotificationGranted: Boolean
    ) {
        val allGranted: Boolean
            get() = isAccessibilityEnabled && isOverlayGranted && isNotificationGranted
    }

    operator fun invoke(context: Context): PermissionStatus {
        return PermissionStatus(
            isAccessibilityEnabled = AccessibilityHelper.isAccessibilityServiceEnabled(context),
            isOverlayGranted = PermissionHelper.hasOverlayPermission(context),
            isNotificationGranted = PermissionHelper.hasNotificationPermission(context)
        )
    }
}
