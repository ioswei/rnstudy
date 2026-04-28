package com.sisyphe.mobile.model

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class CalendarEntity<T>(
    val calendarType: CalendarType,
    @Contextual val calendarList: SnapshotStateList<CalendarBean<T>> = mutableStateListOf()
) {

    @Serializable
    data class CalendarBean<T>(
        val year: Int = 0,
        val month: Int = 0,
        val day: Int = 0,
        val week: Int = 0,
        /**
         * 是否是本月的日期
         */
        val actual: Boolean,
        var extraData: MutableState<T?> = mutableStateOf(null),
    )

    enum class CalendarType {
        CALENDAR_HEAVY_TITLE,
        CALENDAR_HEAVY,
        CALENDAR_MONTH,
        CALENDAR_DAY,
    }
}