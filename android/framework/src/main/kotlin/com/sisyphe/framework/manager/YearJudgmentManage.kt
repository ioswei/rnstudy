package com.sisyphe.framework.manager

import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone


/**
 * 2025跨年判断
 */
object YearJudgmentManage {

    /**
     * 年度判断逻辑
     */
    private fun hasReachedTargetDate(): Boolean {
        val standTimestamp = System.currentTimeMillis() - Poseidon.getLong(
            CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
            0L
        ) * 1000L
        return hasReachedTargetDate(standTimestamp)
    }


    /**
     * 是否是相同一天
     */
    fun areSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val date1 = Date(timestamp1)
        val sdf = SimpleDateFormat("yyyy-MM-dd")
        val dateStr1 = sdf.format(date1)

        val date2 = Date(timestamp2)
        val dateStr2 = sdf.format(date2)

        return dateStr1 == dateStr2
    }


    /**
     * inputDate:yyyy-MM-dd
     */
    fun standardDateTransitionTimestamp(inputDate: String):Long{
        val format = SimpleDateFormat("yyyy-MM-dd")
        format.timeZone = TimeZone.getDefault() // 使用系统时区
        val date = format.parse(inputDate)
        return date.time // 毫秒时间戳
    }


    fun formatToStandardDate(inputDate: String): String {
        // 定义输入日期格式
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        // 解析输入的日期字符串
        val dateTime = LocalDateTime.parse(inputDate, inputFormatter)
        // 定义输出日期格式
        val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        // 格式化日期
        return dateTime.format(outputFormatter)
    }


    /**
     * 当前日期是否大于龙年最后一分钟
     */
    fun hasReachedTargetDate(targetTime: Long = 0L): Boolean {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val lastTime = dateFormat.parse("2024-12-31 23:59:00")
        val nowTime = lastTime?.time ?: 0L
        return targetTime > nowTime
    }

    /**
     * 时间转时间戳
     */
    fun stringToTimestamp(dateString: String, pattern: String = "yyyy-MM-dd HH:mm:ss"): Long {
        if (dateString.isBlank()) {
            return 0L
        }
        val dateFormat = SimpleDateFormat(pattern, Locale.getDefault())
        val date = dateFormat.parse(dateString) // 将字符串解析为 Date 对象
        return date?.time ?: 0 // 返回时间戳，如果解析失败则返回 0
    }

    /**
     * 年份
     */
    var isNewYear: Boolean = hasReachedTargetDate()

}