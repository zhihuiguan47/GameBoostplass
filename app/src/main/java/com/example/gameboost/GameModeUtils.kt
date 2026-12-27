package com.example.gameboost

import android.app.NotificationManager
import android.content.Context
import android.os.Build

object GameModeUtils {

    fun setGameMode(ctx: Context, enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(
                    if (enabled)
                        NotificationManager.INTERRUPTION_FILTER_ALARMS
                    else
                        NotificationManager.INTERRUPTION_FILTER_ALL
                )
            }
        }
    }
}
