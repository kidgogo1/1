package com.example.circular24htimer.data.system.device

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import java.lang.ref.WeakReference

class ScreenOffAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = WeakReference(this)
        Log.d(TAG, "ScreenOffAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.d(TAG, "ScreenOffAccessibilityService destroyed")
    }

    companion object {
        private const val TAG = "ScreenOffA11yService"
        private var instance: WeakReference<ScreenOffAccessibilityService>? = null

        fun requestLockScreen(): Boolean {
            val service = instance?.get() ?: run {
                Log.w(TAG, "Service instance is null, cannot lock screen")
                return false
            }
            val result = service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            if (!result) Log.w(TAG, "GLOBAL_ACTION_LOCK_SCREEN failed")
            return result
        }
    }
}
