package com.sisyphe.framework

import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 兼容新旧阅历跳转
 */
fun String.toCalendar() {

    val standTimestamp = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)

    try {
        ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
            .withLong(CommonConstant.BundleKey.CALENDAR_DATE, standTimestamp)
            .navigation()
    } catch (ignore: Exception) {

    }
}