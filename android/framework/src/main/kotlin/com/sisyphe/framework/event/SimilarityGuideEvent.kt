package com.sisyphe.framework.event

import android.icu.util.Calendar
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.CommonConstant.GeneralConfig.SIMILARITY_SHOW_COUNT
import com.sisyphe.toolkit.CommonConstant.GeneralConfig.SIMILARITY_SYSTEM_TIME

data class SimilarityGuideEvent(val type: GuideType)

enum class GuideType {
    HOME,
    MARKET
}


object SimilarityGuideLogic {
    /**
     *首页、商城的书封进入商详页后退出，出现「长按找相似」提示
     * 1、当用户长按使用后，该提示当天不再出现
     * 2、若用户没有长按，5s消失，全局出现3次当天不在出现
     */
    fun isSimilarityGuide(isAllowGuide: Boolean): Boolean {

        if (isAllowGuide) {
            //从图书详情返回，则允许显示（需要继续判断长按和次数）
            var showCount = Poseidon.getInt(SIMILARITY_SHOW_COUNT, 1)
            var isLongClick =
                Poseidon.getBoolean(CommonConstant.GeneralConfig.SIMILARITY_LONG_CLICK, false)
            val lastTime =
                Poseidon.getLong(SIMILARITY_SYSTEM_TIME, 0L)
            //最后一次记录时间是否为当天:不是当天重置计数以及长按记录
            if (!isTimestampToday(lastTime)) {
                Poseidon.putInt(SIMILARITY_SHOW_COUNT, 1)
                Poseidon.putBoolean(CommonConstant.GeneralConfig.SIMILARITY_LONG_CLICK, false)

                showCount = 1
                isLongClick = false
            }
            //当天未长按，则允许显示引导（需要继续判断次数）
            if (!isLongClick) {
                //显示3次
                if (showCount <= 3) {
                    //记录显示次数
                    ++showCount
                    Poseidon.putInt(SIMILARITY_SHOW_COUNT, showCount)
                    //记录显示时间
                    Poseidon.putLong(
                        SIMILARITY_SYSTEM_TIME,
                        System.currentTimeMillis()
                    )
                    return true
                }
            }
        }
        return false
    }

    /**
     * 判断指定时间戳是否为今天
     */
    fun isTimestampToday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        // 将时间戳转换为日期
        calendar.timeInMillis = timestamp
        // 获取今天的日期
        val today = Calendar.getInstance()
        // 比较日期是否相同
        return calendar[Calendar.YEAR] == today[Calendar.YEAR] &&
                calendar[Calendar.MONTH] == today[Calendar.MONTH] &&
                calendar[Calendar.DAY_OF_MONTH] == today[Calendar.DAY_OF_MONTH]
    }

}
