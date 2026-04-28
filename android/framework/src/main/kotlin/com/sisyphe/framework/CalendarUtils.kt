package com.sisyphe.framework

import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val fullSdf by lazy { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }

fun Calendar.isSpecialDay(): Boolean {
    return this.getSpecialDayName().isNotEmpty()
}

fun Calendar.getSpecialDayName(): String {
    return fullSdf.format(this.time).getSpecialDayName()
}

fun String.getSpecialDayName(): String {
    return when (this) {
        "2021-02-11", "2022-01-31", "2023-01-21", "2024-02-09", "2025-01-28", "2026-02-16", "2027-02-06", "2028-01-25", "2029-02-12", "2030-02-02" -> "除夕"
        "2021-02-12", "2022-02-01", "2023-01-22", "2024-02-10", "2025-01-29", "2026-02-17", "2027-02-07", "2028-01-26", "2029-02-13", "2030-02-03" -> "春节"
        "2021-02-26", "2022-02-15", "2023-02-05", "2024-02-24", "2025-02-12", "2026-03-03", "2027-02-20", "2028-02-09", "2029-02-27", "2030-02-17" -> "元宵"
        "2021-04-04", "2022-04-05", "2023-04-05", "2024-04-04", "2025-04-04", "2026-04-05", "2027-04-05", "2028-04-04", "2029-04-04", "2030-04-05" -> "清明"
        "2021-06-14", "2022-06-03", "2023-06-22", "2024-06-10", "2025-05-31", "2026-06-19", "2027-06-09", "2028-05-28", "2029-06-16", "2030-06-05" -> "端午"
        "2021-08-14", "2022-08-04", "2023-08-22", "2024-08-10", "2025-08-29", "2026-08-19", "2027-08-08", "2028-08-26", "2029-08-16", "2030-08-05" -> "七夕"
        "2021-09-21", "2022-09-10", "2023-09-29", "2024-09-17", "2025-10-06", "2026-09-25", "2027-09-15", "2028-10-03", "2029-09-22", "2030-09-12" -> "中秋"
        "2021-10-01", "2022-10-01", "2023-10-01", "2024-10-01", "2025-10-01", "2026-10-01", "2027-10-01", "2028-10-01", "2029-10-01", "2030-10-01" -> "国庆"
        "2021-10-14", "2022-10-04", "2023-10-23", "2024-10-11", "2025-10-29", "2026-10-18", "2027-10-08", "2028-10-26", "2029-10-16", "2030-10-05" -> "重阳"
        else -> ""
    }
}

fun String.getWeekDay(): String {
    return try {
        val date = fullSdf.parse(this)
        return SimpleDateFormat("EEEE", Locale.CHINA).format(date!!)
    } catch (e: Exception) {
        this
    }
}

/**
 * 判断两个 Calendar 以天为最小单位时的大小
 * @param srcCalendar
 * @param dstCalendar
 * @return srcCalendar < dstCalendar -> -1； srcCalendar == dstCalendar -> 0； srcCalendar > dstCalendar -> 1
 */
fun judgeEqual(srcCalendar: Calendar, dstCalendar: Calendar): Int {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
    val srcDate = sdf.format(srcCalendar.timeInMillis)
    val dstDate = sdf.format(dstCalendar.timeInMillis)
    return try {
        when {
            sdf.parse(srcDate)?.time ?: 0L < sdf.parse(dstDate)?.time ?: 0L -> {
                -1
            }

            sdf.parse(srcDate)?.time ?: 0L == sdf.parse(dstDate)?.time ?: 0L -> {
                0
            }

            else -> {
                1
            }
        }
    } catch (e: NullPointerException) {
        0
    }
}

private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

private fun todayDate(timestamp: Long): String {
    return sdf.format(timestamp)
}

private fun yesterdayDate(timestamp: Long): String {
    return sdf.format(timestamp - 24 * 60 * 60 * 1000)
}

fun String.isTodayOrYesterday(timestamp: Long): String {
    return when {
        this == todayDate(timestamp) -> {
            "今天"
        }

        this == yesterdayDate(timestamp) -> {
            "昨天"
        }

        else -> {
            this.splitDate()
        }
    }
}


/**
 * 当前日期是否是今天或者昨天
 * 新版，老版本暂时保留
 */
fun String.isTodayOrYesterdayNewVersion(timestamp: Long): String {
    return when {
        this == todayDate(timestamp) -> {
            "今天"
        }

        this == yesterdayDate(timestamp) -> {
            "昨天"
        }

        else -> {
            this.splitDateToDayAndMonth()
        }
    }
}


/**
 * 日期转换成以下模式
 * 23/3
 */
fun String.splitDateToDayAndMonth(): String {
    val dateList = this.split("-")
    return dateList[2] + "/" + dateList[1]
}


fun String.splitDate(): String {
    val dateList = this.split("-")
    return String.format("%s月%s日", dateList[1], dateList[2])
}

fun String.loadSpecialDayCover(imageView: ImageView) {
    when (this) {
        "除夕" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_chuxi)
        }

        "春节" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_chunjie)
        }

        "元宵" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_yuanxiao)
        }

        "清明" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_qingming)
        }

        "端午" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_duanwu)
        }

        "七夕" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_qixi)
        }

        "中秋" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_zhongqiu)
        }

        "国庆" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_guoqing)
        }

        "重阳" -> {
            imageView.setImageResource(R.mipmap.lib_read_ic_special_day_chongyang)
        }
    }
}

fun Int.toChineseWeek(): String {
    return when (this) {
        Calendar.MONDAY -> "星期一"
        Calendar.TUESDAY -> "星期二"
        Calendar.WEDNESDAY -> "星期三"
        Calendar.THURSDAY -> "星期四"
        Calendar.FRIDAY -> "星期五"
        Calendar.SATURDAY -> "星期六"
        Calendar.SUNDAY -> "星期日"
        else -> ""
    }
}

fun Int.toWeek(): String {
    return when (this) {
        1 -> "星期一"
        2 -> "星期二"
        3 -> "星期三"
        4 -> "星期四"
        5 -> "星期五"
        6 -> "星期六"
        7 -> "星期日"
        else -> ""
    }
}


fun String.toChineseMouth(): String {
    return when (this) {
        "1" -> "一"
        "2" -> "二"
        "3" -> "三"
        "4" -> "四"
        "5" -> "五"
        "6" -> "六"
        "7" -> "七"
        "8" -> "八"
        "9" -> "九"
        "10" -> "十"
        "11" -> "十一"
        "12" -> "十二"
        else -> ""
    }
}

/**
 * 获取某年每个月的天数
 */
fun String.getAmountDay(year: Int = 2022): Int {
    return when (this) {
        "01", "1" -> 31
        "02", "2" -> 28
        "03", "3" -> 31
        "04", "4" -> 30
        "05", "5" -> 31
        "06", "6" -> 30
        "07", "7" -> 31
        "08", "8" -> 31
        "09", "9" -> 30
        "10" -> 31
        "11" -> 30
        "12" -> 31
        else -> 0
    }
}

/**
 * 补全日期
 */
fun String.append(): String {
    return when (this) {
        "1" -> "01"
        "2" -> "02"
        "3" -> "03"
        "4" -> "04"
        "5" -> "05"
        "6" -> "06"
        "7" -> "07"
        "8" -> "08"
        "9" -> "09"
        else -> this
    }
}

/**
 * 补全日期
 */
fun Int.append(): String {
    return when (this) {
        1 -> "01"
        2 -> "02"
        3 -> "03"
        4 -> "04"
        5 -> "05"
        6 -> "06"
        7 -> "07"
        8 -> "08"
        9 -> "09"
        else -> this.toString()
    }
}

/**
 * 获取某日期的前后偏移日期，并格式化成 “xxxx-xx-xx”
 * @param offset 前后偏移天数
 */
fun Calendar.getOffsetDay(offset: Int = 1): ArrayList<String> {
    val dateList = arrayListOf<String>()
    val centerTimestamp = this.timeInMillis
    for (i in -offset..offset) {
        dateList.add(fullSdf.format(centerTimestamp + (24 * 60 * 60 * 1000) * i))
    }
    return dateList
}


/**
 * 获取某日期的前后偏移日期，并格式化成 “xxxx-xx-xx”
 * @param offset 前后偏移天数
 * @param maxTimestamp 最大不超过值
 */
fun Calendar.getOffsetDayAtMostTime(offset: Int = 1, maxTimestamp: Long): ArrayList<String> {
    val dateList = arrayListOf<String>()
    val centerTimestamp = this.timeInMillis
    for (i in -offset..offset) {
        val nextTimestamp = centerTimestamp + (24 * 60 * 60 * 1000) * i
        if (nextTimestamp <= maxTimestamp || maxTimestamp == 0L) {
            dateList.add(fullSdf.format(nextTimestamp))
        }
    }
    return dateList
}

/**
 * 获取某段数据之前
 */
fun Calendar.getOffsetBeforeDay(offset: Int = 1): ArrayList<String> {
    val dateList = arrayListOf<String>()
    val centerTimestamp = this.timeInMillis
    for (i in -offset..0) {
        dateList.add(fullSdf.format(centerTimestamp + (24 * 60 * 60 * 1000) * i))
    }
    return dateList
}

/**
 * 获取某段数据之后
 * @param maxTimestamp 最大不超过值
 */
fun Calendar.getOffsetAfterDay(offset: Int = 1, maxTimestamp: Long): ArrayList<String> {
    val dateList = arrayListOf<String>()
    val centerTimestamp = this.timeInMillis
    for (i in 0..offset) {
        val nextTimestamp = centerTimestamp + (24 * 60 * 60 * 1000) * i
        if (nextTimestamp <= maxTimestamp || maxTimestamp == 0L) {
            dateList.add(fullSdf.format(nextTimestamp))
        }
    }
    return dateList
}

/**
 * 获取某年某个月的格式化后日期 “xxxx-xx-xx”
 */
fun String.getAmountFormatDay(year: Int = 2022): ArrayList<String> {
    val dateList = arrayListOf<String>()
    for (i in 1..this.getAmountDay(year = year)) {
        dateList.add("${year}-${this.append()}-${i.append()}")
    }
    return dateList
}