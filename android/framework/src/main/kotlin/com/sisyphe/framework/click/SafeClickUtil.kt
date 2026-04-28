package com.sisyphe.framework.click

/**
 * 防重复点击工具类
 */
object SafeClickUtil {

    // 默认的点击间隔时间（单位：毫秒）
    private var defaultInterval = 1000L

    // 最后一次点击的时间
    private var lastClickTime = 0L

    /**
     * 设置全局默认的点击间隔时间
     * @param interval 时间间隔（单位：毫秒）
     */
    fun setDefaultInterval(interval: Long) {
        defaultInterval = interval
    }

    /**
     * 判断是否快速点击
     * @return true：是快速点击；false：不是快速点击
     */
    fun isFastClick(): Boolean {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < defaultInterval) {
            return true
        }
        lastClickTime = currentTime
        return false
    }

}
