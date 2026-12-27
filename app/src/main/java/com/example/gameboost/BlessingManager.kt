package com.example.gameboost

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Random

object BlessingManager {

    private const val PREF = "gb_pref"
    private const val KEY_SHOWN_YEAR = "blessing_shown_year"
    private val FMT = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.CHINA)

    fun handleConfig(ctx: Context, json: String) {
        try {
            val root = JSONObject(json)
            val ny = root.optJSONObject("newYear") ?: return
            if (!ny.optBoolean("enabled", false)) return

            val start = FMT.parse(ny.optString("start", "")) ?: return
            val end = FMT.parse(ny.optString("end", "")) ?: return
            val now = Date()
            if (now.before(start) || now.after(end)) return

            val onlyOnce = ny.optBoolean("onlyOnce", true)
            val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            val thisYear = Calendar.getInstance().get(Calendar.YEAR).toString()
            if (onlyOnce && sp.getString(KEY_SHOWN_YEAR, "") == thisYear) return

            // 优先用 newYear.messages，没有则回退 blessings
            var text: String? = null
            val mArr = ny.optJSONArray("messages")
            if (mArr != null && mArr.length() > 0) {
                text = mArr.getString(Random().nextInt(mArr.length()))
            } else {
                val bArr = root.optJSONArray("blessings")
                if (bArr != null && bArr.length() > 0) {
                    text = bArr.getString(Random().nextInt(bArr.length()))
                }
            }
            if (!text.isNullOrEmpty()) {
                NotifyUtils.sendBlessing(ctx, text)
                sp.edit().putString(KEY_SHOWN_YEAR, thisYear).apply()
            }
        } catch (e: Exception) {
            // 配置异常静默忽略
        }
    }
}
