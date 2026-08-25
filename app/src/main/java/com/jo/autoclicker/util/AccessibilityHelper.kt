package com.jo.autoclicker.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

object AccessibilityHelper {

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        
        for (service in enabledServices) {
            val enabledServiceId = service.id
            // Service ID is usually "package.name/.ServiceClass" or "package.name/package.name.ServiceClass"
            if (enabledServiceId.contains(context.packageName) && 
                enabledServiceId.contains("AutoClickerService")) {
                return true
            }
        }
        
        // Fallback to settings check
        val expectedComponentName = "${context.packageName}/com.jo.autoclicker.service.AutoClickerService"
        val enabledServicesSetting = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServicesSetting.split(':').any { it.equals(expectedComponentName, ignoreCase = true) }
    }

    fun getAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }
}
