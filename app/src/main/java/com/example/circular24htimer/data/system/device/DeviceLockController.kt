package com.example.circular24htimer.data.system.device

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

interface DeviceLockController {
    fun canLockNow(): Boolean
    fun lockNow(): Boolean
}

class DeviceLockControllerImpl(
    private val context: Context,
    private val adminReceiver: ComponentName,
) : DeviceLockController {
    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    override fun canLockNow(): Boolean = dpm.isAdminActive(adminReceiver)

    override fun lockNow(): Boolean {
        if (!canLockNow()) return false
        dpm.lockNow()
        return true
    }
}
