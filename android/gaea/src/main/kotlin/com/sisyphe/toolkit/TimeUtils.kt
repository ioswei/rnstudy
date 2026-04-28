package com.sisyphe.toolkit

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)

fun String.convert(format: String = "M.d"): String {
    return if (this.isNotEmpty()) {
        val date = sdf.parse(this)?.time ?: System.currentTimeMillis()
        SimpleDateFormat(format, Locale.CHINA).format(date)
    } else {
        ""
    }
}

fun String.convertToTimestamp(): Long {
    return if (this.isNotEmpty()) {
        sdf.parse(this)?.time ?: System.currentTimeMillis()
    } else {
        0
    }
}

@Deprecated(
    message = "该方法范围只有365天，如超出范围请使用 intervalHeavyAggregate",
    replaceWith = ReplaceWith(expression = "intervalHeavyAggregate()", imports = arrayOf("com.sisyphe.toolkit.intervalHeavyAggregate")),
    level = DeprecationLevel.WARNING
)
@Synchronized
fun Long.interval(): Interval {
    return when (val time = this / 1000) {
        in 0L until 60L -> {
            Interval(
                day = 0L,
                hour = 0L,
                minute = 0L,
                second = time
            )
        }

        in 60L until 60L * 60L -> {
            val minute = time / 60L
            val second = time - (minute * 60L)
            String.format(Locale.CHINA, "%d分%d秒", minute, second)

            Interval(
                day = 0L,
                hour = 0L,
                minute = minute,
                second = second
            )
        }

        in 60L * 60L until (24 * 60L * 60L) -> {
            val hour = time / (60L * 60L)
            val minute = (time - (hour * 60L * 60L)) / 60L
            val second = time - (hour * 60L * 60L) - (minute * 60L)
            String.format(Locale.CHINA, "%d时%d分%d秒", hour, minute, second)

            Interval(
                day = 0L,
                hour = hour,
                minute = minute,
                second = second
            )
        }

        in (24 * 60L * 60L) until (365 * 24 * 60L * 60L) -> {
            val day = time / (60L * 60L * 24L)
            val hour = (time - day * 60 * 60 * 24L) / (60L * 60L)
            val minute = (time - (day * 60L * 60L * 24L) - (hour * 60L * 60L)) / 60L
            val second = time - (day * 60 * 60 * 24L) - (hour * 60L * 60L) - (minute * 60L)
            String.format(Locale.CHINA, "%d天%d时%d分%d秒", day, hour, minute, second)

            Interval(
                day = day,
                hour = hour,
                minute = minute,
                second = second
            )
        }

        else -> {
            Interval(
                day = 0L,
                hour = 0L,
                minute = 0L,
                second = 0L
            )
        }
    }
}


@Synchronized
fun Long.intervalHeavyAggregate(): Interval {
    val totalSeconds = this / 1000
    val yearToDays = (totalSeconds / (365 * 24 * 60 * 60)) * 365
    val remainingSeconds = totalSeconds % (365 * 24 * 60 * 60)
    val day = yearToDays + (remainingSeconds / (24 * 60 * 60))
    val hour = (remainingSeconds % (24 * 60 * 60)) / (60 * 60)
    val minute = (remainingSeconds % (60 * 60)) / 60
    val second = remainingSeconds % 60

    return Interval(
        day = day,
        hour = hour,
        minute = minute,
        second = second
    )
}

data class Interval(
    val day: Long,
    val hour: Long,
    val minute: Long,
    val second: Long,
)

fun Long.convertToWeek(): String {
    val cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"))
    cd.time = Date(this)
    return when (cd[Calendar.DAY_OF_WEEK]) { //获取星期
        Calendar.SUNDAY -> "周日"
        Calendar.MONDAY -> "周一"
        Calendar.TUESDAY -> "周二"
        Calendar.WEDNESDAY -> "周三"
        Calendar.THURSDAY -> "周四"
        Calendar.FRIDAY -> "周五"
        else -> "周六"
    }
}

/**
 * 判断给定的年、月是否是当前年、月
 */
fun Long.judgeIsThisMonth(year: Int, month: Int): Boolean {
    return SimpleDateFormat("yyyy-M", Locale.CHINA).format(this) == String.format(Locale.CHINA, "%d-%d", year, month)
}

fun timeStampToFormat(timeStamp: Long, format: String = "yyyy-MM-dd HH:mm:ss"): String {
    val simpleDateFormat = SimpleDateFormat(format, Locale.CHINA)
    return simpleDateFormat.format(Date(timeStamp))
}

/**
 * 转换位视频播放标准时间
 */
fun covertStandPlayTime(time: Long): String {
    val sec = time % 60L
    val min = (time / 60L) % 60L
    val hours = time / 3600L
    val secVal = if (sec < 10) {
        "0${sec}"
    } else {
        "$sec"
    }
    val minVal = if (min < 10) {
        "0${min}"
    } else {
        "$min"
    }
    val hoursVal = if (hours < 10) {
        "0${hours}"
    } else {
        "$hours"
    }

    return "${hoursVal}:${minVal}:${secVal}"
}

/**
 * 获取上个月
 */
fun Calendar.getLastMonth(): Int {
    val currentMonth = this.get(Calendar.MONTH) + 1
    return (currentMonth - 1).let {
        if (it <= 0) 12 else it
    }
}

/**
 * 获取上个月的年份
 */
fun Calendar.getYearForLastMonth(): Int {
    val currentMonth = this.get(Calendar.MONTH) + 1
    val currentYear = this.get(Calendar.YEAR)
    return (currentMonth - 1).let {
        if (it <= 0) currentYear - 1 else currentYear
    }
}

/**
 * 获取上个月的月份和年份
 */
fun Calendar.getMonthAndYearForLastMonth(separator: String = "-", isShowFatMonth: Boolean = true): String {
    return if (isShowFatMonth) {
        "${this.getYearForLastMonth()}$separator${
            if (this.getLastMonth() > 9) {
                "${this.getLastMonth()}"
            } else {
                "0${this.getLastMonth()}"
            }
        }"
    } else {
        "${this.getYearForLastMonth()}$separator${this.getLastMonth()}"
    }
}

/**
 * 获取下个月
 */
fun Calendar.getNextMonth(): Int {
    val currentMonth = this.get(Calendar.MONTH) + 1
    return (currentMonth + 1).let {
        if (it > 12) 1 else it
    }
}

/**
 * 获取下个月的年份
 */
fun Calendar.getYearForNextMonth(): Int {
    val currentMonth = this.get(Calendar.MONTH) + 1
    val currentYear = this.get(Calendar.YEAR)
    return (currentMonth + 1).let {
        if (it > 12) currentYear + 1 else currentYear
    }
}

/**
 * 获取下个月的月份和年份
 */
fun Calendar.getMonthAndYearForNextMonth(separator: String = "-", isShowFatMonth: Boolean = true): String {
    return if (isShowFatMonth) {
        "${this.getYearForNextMonth()}$separator${
            if (this.getNextMonth() > 9) {
                "${this.getNextMonth()}"
            } else {
                "0${this.getNextMonth()}"
            }
        }"
    } else {
        "${this.getYearForNextMonth()}$separator${this.getNextMonth()}"
    }
}

/**
 * 获取当前月份
 */
fun Calendar.getCurrentMonth(): Int {
    return this.get(Calendar.MONTH) + 1
}

/**
 * 获取当前月份的年份
 */
fun Calendar.getYearForCurrentMonth(): Int {
    return this.get(Calendar.YEAR)
}

/**
 * 获取当月的月份和年份
 */
fun Calendar.getMonthAndYearForCurrentMonth(separator: String = "-", isShowFatMonth: Boolean = true): String {
    return if (isShowFatMonth) {
        "${this.getYearForCurrentMonth()}$separator${
            if (this.getCurrentMonth() > 9) {
                "${this.getCurrentMonth()}"
            } else {
                "0${this.getCurrentMonth()}"
            }
        }"
    } else {
        "${this.getYearForCurrentMonth()}$separator${this.getCurrentMonth()}"
    }
}