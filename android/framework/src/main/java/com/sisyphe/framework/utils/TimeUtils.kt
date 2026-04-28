package com.sisyphe.framework.utils

import com.sisyphe.framework.R


/**
 * 获取绿色阅历日的图片
 */
fun UInt.getGreenCalendarDayPic(): Int {
    return when(this) {
        0U -> R.drawable.lib_framework_calendar_anim_ic_day_1_norm
        1U -> R.drawable.lib_framework_calendar_anim_ic_day_2_norm
        2U -> R.drawable.lib_framework_calendar_anim_ic_day_3_norm
        3U -> R.drawable.lib_framework_calendar_anim_ic_day_4_norm
        4U -> R.drawable.lib_framework_calendar_anim_ic_day_5_norm
        5U -> R.drawable.lib_framework_calendar_anim_ic_day_6_norm
        6U -> R.drawable.lib_framework_calendar_anim_ic_day_7_norm
        7U -> R.drawable.lib_framework_calendar_anim_ic_day_8_norm
        8U -> R.drawable.lib_framework_calendar_anim_ic_day_9_norm
        9U -> R.drawable.lib_framework_calendar_anim_ic_day_10_norm
        10U -> R.drawable.lib_framework_calendar_anim_ic_day_11_norm
        11U -> R.drawable.lib_framework_calendar_anim_ic_day_12_norm
        12U -> R.drawable.lib_framework_calendar_anim_ic_day_13_norm
        13U -> R.drawable.lib_framework_calendar_anim_ic_day_14_norm
        14U -> R.drawable.lib_framework_calendar_anim_ic_day_15_norm
        15U -> R.drawable.lib_framework_calendar_anim_ic_day_16_norm
        16U -> R.drawable.lib_framework_calendar_anim_ic_day_17_norm
        17U -> R.drawable.lib_framework_calendar_anim_ic_day_18_norm
        18U -> R.drawable.lib_framework_calendar_anim_ic_day_19_norm
        19U -> R.drawable.lib_framework_calendar_anim_ic_day_20_norm
        20U -> R.drawable.lib_framework_calendar_anim_ic_day_21_norm
        21U -> R.drawable.lib_framework_calendar_anim_ic_day_22_norm
        22U -> R.drawable.lib_framework_calendar_anim_ic_day_23_norm
        23U -> R.drawable.lib_framework_calendar_anim_ic_day_24_norm
        24U -> R.drawable.lib_framework_calendar_anim_ic_day_25_norm
        25U -> R.drawable.lib_framework_calendar_anim_ic_day_26_norm
        26U -> R.drawable.lib_framework_calendar_anim_ic_day_27_norm
        27U -> R.drawable.lib_framework_calendar_anim_ic_day_28_norm
        28U -> R.drawable.lib_framework_calendar_anim_ic_day_29_norm
        29U -> R.drawable.lib_framework_calendar_anim_ic_day_30_norm
        30U -> R.drawable.lib_framework_calendar_anim_ic_day_31_norm
        else -> R.drawable.lib_framework_calendar_anim_ic_day_1_norm
    }
}

/**
 * 获取橙色阅历日的图片
 */
fun UInt.getOrangeCalendarDayPic(): Int {
    return when(this) {
        0U -> R.drawable.lib_framework_calendar_anim_ic_day_1
        1U -> R.drawable.lib_framework_calendar_anim_ic_day_2
        2U -> R.drawable.lib_framework_calendar_anim_ic_day_3
        3U -> R.drawable.lib_framework_calendar_anim_ic_day_4
        4U -> R.drawable.lib_framework_calendar_anim_ic_day_5
        5U -> R.drawable.lib_framework_calendar_anim_ic_day_6
        6U -> R.drawable.lib_framework_calendar_anim_ic_day_7
        7U -> R.drawable.lib_framework_calendar_anim_ic_day_8
        8U -> R.drawable.lib_framework_calendar_anim_ic_day_9
        9U -> R.drawable.lib_framework_calendar_anim_ic_day_10
        10U -> R.drawable.lib_framework_calendar_anim_ic_day_11
        11U -> R.drawable.lib_framework_calendar_anim_ic_day_12
        12U -> R.drawable.lib_framework_calendar_anim_ic_day_13
        13U -> R.drawable.lib_framework_calendar_anim_ic_day_14
        14U -> R.drawable.lib_framework_calendar_anim_ic_day_15
        15U -> R.drawable.lib_framework_calendar_anim_ic_day_16
        16U -> R.drawable.lib_framework_calendar_anim_ic_day_17
        17U -> R.drawable.lib_framework_calendar_anim_ic_day_18
        18U -> R.drawable.lib_framework_calendar_anim_ic_day_19
        19U -> R.drawable.lib_framework_calendar_anim_ic_day_20
        20U -> R.drawable.lib_framework_calendar_anim_ic_day_21
        21U -> R.drawable.lib_framework_calendar_anim_ic_day_22
        22U -> R.drawable.lib_framework_calendar_anim_ic_day_23
        23U -> R.drawable.lib_framework_calendar_anim_ic_day_24
        24U -> R.drawable.lib_framework_calendar_anim_ic_day_25
        25U -> R.drawable.lib_framework_calendar_anim_ic_day_26
        26U -> R.drawable.lib_framework_calendar_anim_ic_day_27
        27U -> R.drawable.lib_framework_calendar_anim_ic_day_28
        28U -> R.drawable.lib_framework_calendar_anim_ic_day_29
        29U -> R.drawable.lib_framework_calendar_anim_ic_day_30
        30U -> R.drawable.lib_framework_calendar_anim_ic_day_31
        else -> R.drawable.lib_framework_calendar_anim_ic_day_1
    }
}