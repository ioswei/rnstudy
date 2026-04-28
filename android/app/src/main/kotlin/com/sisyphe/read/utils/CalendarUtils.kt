package com.sisyphe.read.utils


import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CalendarUtils {

    /**
     * yyyy-MM-dd HH:mm:ss 转时间戳
     */
    fun timeStringToLong(timeString: String): Long {
        try {
            // 定义时间格式
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            // 将时间字符串转换为Date对象
            val date: Date? = sdf.parse(timeString)
            // 获取对应的时间戳
            date?.let {
                return date.time
            }
        } catch (e: Exception) {
        }
        return 0
    }

    /**
     * yyyy-MM-dd HH:mm:ss 转时间戳
     */
    fun timeStringToLongNorm(timeString: String): Long {
        try {
            // 定义时间格式
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            // 将时间字符串转换为Date对象
            val date: Date? = sdf.parse(timeString)
            // 获取对应的时间戳
            date?.let {
                return date.time
            }
        } catch (e: Exception) {
        }
        return 0
    }


    /**
     * 判断2个时间戳是否是当天
     */
    fun areTimestampsOnSameDay(timestampOne: Long, timestampTwo: Long): Boolean {
        val calendarOne = Calendar.getInstance().apply { timeInMillis = timestampOne }
        val calendarTwo = Calendar.getInstance().apply { timeInMillis = timestampTwo }

        return calendarOne.get(Calendar.YEAR) == calendarTwo.get(Calendar.YEAR) &&
                calendarOne.get(Calendar.DAY_OF_YEAR) == calendarTwo.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * 判断2天是不是同一天
     */
    fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        // 将时间戳转换为 LocalDateTime
        val dateTime1 = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp1), ZoneId.systemDefault())
        val dateTime2 = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp2), ZoneId.systemDefault())

        // 比较年、月、日是否相等
        return dateTime1.year == dateTime2.year && dateTime1.dayOfYear == dateTime2.dayOfYear
    }

}