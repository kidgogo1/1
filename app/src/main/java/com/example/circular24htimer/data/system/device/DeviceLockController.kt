package com.example.circular24htimer.data.system.device

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

interface DeviceLockController {
    fun canLockNow(): Boolean
    fun lockNow(): Boolean
    fun createEnableAdminIntent(): Intent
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

    override fun createEnableAdminIntent(): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminReceiver)
        putExtra(
            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            "타이머 종료 시 화면 잠금을 사용하려면 기기 관리자 권한이 필요합니다."
        )
    }
}
