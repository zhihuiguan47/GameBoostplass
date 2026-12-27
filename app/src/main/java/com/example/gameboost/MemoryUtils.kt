package com.example.gameboost

import android.app.ActivityManager
import android.content.Context

object MemoryUtils {

    fun availMemMb(ctx: Context): Int {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.availMem / 1024 / 1024).toInt()
    }

    fun cleanBackground(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val running = am.runningAppProcesses ?: return
            val myPid = android.os.Process.myPid()
            for (p in running) {
                if (p.pid != myPid &&
                    p.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_BACKGROUND
                ) {
                    am.killBackgroundProcesses(p.processName)
                }
            }
        } catch (e: Exception) {
            // 部分进程无权限清理时忽略
        }
    }
}
