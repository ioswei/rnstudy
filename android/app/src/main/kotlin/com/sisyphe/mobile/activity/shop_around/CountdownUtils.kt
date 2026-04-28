package com.sisyphe.mobile.activity.shop_around

import java.util.concurrent.TimeUnit

object CountdownUtils {

    fun formatCountdownText(millisecond: Long): String {
        return when {
            //3600 是 1 小时对应的秒数（因为 60 秒 × 60 分钟 = 3600 秒） 即 3 天，因为 24 小时 × 3 = 72 小时
            millisecond > 72 * 3600 * 1000 -> "剩余时间较长"
            millisecond <= 0 -> "已过期"
            millisecond > 24 * 3600 * 1000 -> formatDaysHours(millisecond)//到分钟


            else -> formatHoursMinutesSeconds(millisecond) //到秒
        }
    }

    private fun formatDaysHours(millisecond: Long): String {
        val seconds = millisecond / 1000
        val days = TimeUnit.SECONDS.toDays(seconds)
        val hours = TimeUnit.SECONDS.toHours(seconds) % 24
        val minutes = TimeUnit.SECONDS.toMinutes(seconds) % 60
        return "剩余${days}天${hours}小时${minutes}分"
    }

    private fun formatHoursMinutesSeconds(millisecond: Long): String {
        val seconds = millisecond / 1000
        val hours = TimeUnit.SECONDS.toHours(seconds)
        val minutes = TimeUnit.SECONDS.toMinutes(seconds) % 60
        val secs = seconds % 60
        return if (hours > 0) {
            "剩余${hours}小时${minutes}分${secs}秒"
        } else {
            if (minutes > 0) {
                "剩余${minutes}分${secs}秒"
            } else {
                "剩余${secs}秒"
            }
        }
    }
}