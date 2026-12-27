package com.example.gameboost

import android.app.Activity
import android.webkit.JavascriptInterface
import android.widget.Toast

class Bridge(private val activity: Activity) {

    /** 网页读取到远程配置后转发给原生，原生据此判断是否发跨年系统通知 */
    @JavascriptInterface
    fun onRemoteConfig(json: String) {
        BlessingManager.handleConfig(activity, json)
    }

    /** 一键加速 */
    @JavascriptInterface
    fun boostNow() {
        activity.runOnUiThread {
            MemoryUtils.cleanBackground(activity)
            val freed = MemoryUtils.availMemMb(activity)
            Toast.makeText(activity, "已加速，可用内存 ${freed}MB", Toast.LENGTH_SHORT).show()
        }
    }

    /** 游戏模式（勿扰） */
    @JavascriptInterface
    fun setGameMode(enabled: Boolean) {
        activity.runOnUiThread {
            GameModeUtils.setGameMode(activity, enabled)
            Toast.makeText(
                activity,
                if (enabled) "游戏模式已开启" else "游戏模式已关闭",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** 悬浮窗开关 */
    @JavascriptInterface
    fun toggleFloat(enabled: Boolean) {
        activity.runOnUiThread {
            if (enabled) {
                FloatService.start(activity)
            } else {
                FloatService.stop(activity)
            }
        }
    }

    /** 调试：手动弹一条测试通知 */
    @JavascriptInterface
    fun sendTestBlessing(text: String) {
        activity.runOnUiThread {
            NotifyUtils.sendBlessing(activity, text)
        }
    }
}
