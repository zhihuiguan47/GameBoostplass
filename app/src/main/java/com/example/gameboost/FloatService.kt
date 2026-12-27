package com.example.gameboost

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class FloatService : Service() {

    private var windowManager: WindowManager? = null
    private var floatView: TextView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        // Android 8+ 用 startForegroundService 启动后必须尽快调用 startForeground，否则崩溃
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                // Android 14+(API34) 前台服务必须声明类型，specialUse 需与 manifest 一致
                startForeground(
                    NOTIF_ID,
                    buildNotification(),
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIF_ID, buildNotification())
            }
        } catch (e: Exception) {
            // 前台服务启动失败时不让服务整体崩溃
        }
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        showFloat()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 兜底：确保前台服务已注册，避免启动竞态导致 Unable to create service
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIF_ID,
                    buildNotification(),
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIF_ID, buildNotification())
            }
        } catch (e: Exception) {
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun buildNotification(): Notification {
        val chId = "gb_float"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(chId) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(chId, "悬浮监控", NotificationManager.IMPORTANCE_LOW)
                )
            }
        }
        return Notification.Builder(this, chId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("指挥官")
            .setContentText("性能悬浮监控运行中")
            .setPriority(Notification.PRIORITY_LOW)
            .build()
    }

    private fun showFloat() {
        if (floatView != null) return
        val tv = TextView(this).apply {
            text = "⚡ ${MemoryUtils.availMemMb(applicationContext)}MB"
            setBackgroundColor(0xCC10B981.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(24, 16, 24, 16)
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 200
        }
        try {
            windowManager?.addView(tv, params)
            floatView = tv
        } catch (e: Exception) {
            // 无悬浮窗权限时忽略
        }
    }

    override fun onDestroy() {
        floatView?.let { windowManager?.removeView(it) }
        floatView = null
        super.onDestroy()
    }

    companion object {
        private const val NOTIF_ID = 2002
        fun start(ctx: Context) {
            val intent = Intent(ctx, FloatService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ctx.startForegroundService(intent)
            else
                ctx.startService(intent)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, FloatService::class.java))
        }
    }
}

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, FloatService::class.java))
        }
    }
}
