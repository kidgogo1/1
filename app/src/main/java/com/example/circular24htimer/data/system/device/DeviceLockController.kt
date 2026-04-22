package com.example.circular24htimer.data.system.device

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

interface DeviceLockController {
    fun canTurnScreenOff(): Boolean
    fun turnScreenOff(): Boolean
    fun createAccessibilitySettingsIntent(): Intent
}

class DeviceLockControllerImpl(
    private val context: Context,
) : DeviceLockController {

    override fun canTurnScreenOff(): Boolean {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabledServices.any { info ->
            info.resolveInfo.serviceInfo.packageName == context.packageName &&
                info.resolveInfo.serviceInfo.name == ScreenOffAccessibilityService::class.java.name
        }
    }

    override fun turnScreenOff(): Boolean {
        if (!canTurnScreenOff()) return false
        return ScreenOffAccessibilityService.requestLockScreen()
    }

    override fun createAccessibilitySettingsIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
