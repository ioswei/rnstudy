package com.sisyphe.mobile.viewModel

import android.app.Application
import androidx.annotation.IntRange
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastFlatMap
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.poseidon.Poseidon
import com.sisyphe.framework.location.LocationUtils
import com.sisyphe.gaea.pojo.request.HeavyCalendarRequest
import com.sisyphe.gaea.pojo.request.HeavyCalendarResponse.HeavyCalendarEntity.HeavyCalendar
import com.sisyphe.mobile.model.CalendarEntity
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * 重磅日历 ViewModel
 */
internal class HeavyCalendarViewModel(application: Application) : HeavyAggregateModel(application) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 判断给定格式的日期（20240708）是不是今天
     */
    fun isToday(calendarDate: String): Boolean {
        val standardTimestamp = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
        return SimpleDateFormat("yyyyMd", Locale.CHINA).format(standardTimestamp) == calendarDate
    }

    /**
     * 判断给定的日期是否和外部传递进来的日期是同一天
     */
    fun isChecked(calendarDate: String): Boolean {
        return calendarDate == "${initData[YEAR]}${initData[MONTH]}${initData[DAY]}"
    }

    private val initData = SnapshotStateMap<String, Int>()

    companion object {
        const val CATEGORY_ID = "CATEGORY_ID"
        const val YEAR = "YEAR"
        const val MONTH = "MONTH"
        const val DAY = "DAY"
    }

    val heavyCalendarVisible = mutableStateOf(false)

    val isClickEmptyCalendar = mutableStateOf(false)

    fun clickEmptyCalendar() {
        isClickEmptyCalendar.value = true
    }

    fun closeToast() {
        isClickEmptyCalendar.value = false
    }

    /**
     * 打开日历
     */
    fun openHeavyCalendar(
        categoryId: Int = 0,
        @IntRange(from = 1970)
        year: Int,
        @IntRange(from = 1, to = 12)
        month: Int,
        @IntRange(from = 1)
        day: Int,
    ) {
        heavyCalendarVisible.value = true

        initData[CATEGORY_ID] = categoryId
        initData[YEAR] = year
        initData[MONTH] = month - 1
        initData[DAY] = day
    }

    fun dismissHeavyCalendar() {
        heavyCalendarVisible.value = false
        clearViewModelData()
    }

    /**
     * 关闭日历时清除所有数据，保证下次进入时是全新的
     */
    private fun clearViewModelData() {
        initData.clear()
        cleanCalendarForLinearList()
        clearYearMarkBit()
        prefixYear = 0
        suffixYear = 0
        prefixMonth = 0
        suffixMonth = 0
        heavyListMarkBit.clear()
        theCalendarIndexAnchor.intValue = 0
        dateRange.value = "" to ""
    }

    val calendarForLinearList = mutableStateListOf<CalendarEntity<HeavyCalendar>>()

    /**
     * 清除日历数据
     */
    private fun cleanCalendarForLinearList() {
        if (calendarForLinearList.isNotEmpty()) {
            calendarForLinearList.clear()
        }
    }

    /**
     * 日历数据请求标记位： 年份
     * 计算完该年的日历数据后将该年年份加入列表，下次触发后就不再重新计算
     */
    private val calendarListMarkBit = mutableStateListOf<String>()

    /**
     * 添加年月标记位
     *
     * @return 是否添加成功
     */
    private fun addYearMarkBit(year: Int, month: Int): Boolean {
        val checkMarkExist = calendarListMarkBit.contains("$year$month")
        if (!checkMarkExist) {
            calendarListMarkBit.add("$year$month")
        }
        return !checkMarkExist
    }

    /**
     * 清除标记位
     */
    private fun clearYearMarkBit() {
        if (calendarListMarkBit.isNotEmpty()) {
            calendarListMarkBit.clear()
        }
    }

    val inCalculation = mutableStateOf(false)

    /**
     * 切换到计算中
     */
    private fun toggleCalculationStatus(inCalculation: Boolean) {
        this.inCalculation.value = inCalculation
    }

    /**
     * 初始化一个月的日历数据
     */
    fun initCalendarList() {
        if (this.calendarForLinearList.isNotEmpty()) {
            return
        }
        clearYearMarkBit()

        prefixYear = initData[YEAR] ?: 2024
        suffixYear = initData[YEAR] ?: 2024
        prefixMonth = initData[MONTH] ?: 0
        suffixMonth = initData[MONTH] ?: 0

        trojan.debug("---------- 开始计算${prefixYear}年${prefixMonth + 1}月日历数据 ----------")

        calendarForLinearList.addAll(calculateCalendarDataOfWholeMonth(year = prefixYear, month = prefixMonth))

        calculateTheTargetIndexWithMonth()

        requestHeavyBookList(year = prefixYear, month = prefixMonth)
    }

    private var prefixYear = 0

    private var suffixYear = 0

    @IntRange(from = 0, to = 11)
    private var prefixMonth = 0

    @IntRange(from = 0, to = 11)
    private var suffixMonth = 0

    /**
     * 初始化上一月的日历数据
     */
    fun initPrefixCalendarList(block: (Int) -> Unit) {
        toggleCalculationStatus(true)

        if (0 == prefixMonth) {
            prefixYear--
            prefixMonth = 11
        } else {
            prefixMonth--
        }

        val minDate = dateRange.value.first

        /* 当最小日期为空或者99时，表示没有最小的限制 */
        if (minDate.isNotEmpty() && "99" != minDate) {
            val limitYear = minDate.substring(0, 4).toInt()
            val limitMonth = minDate.substring(4, 6).toInt()
            /* 如果当前年份小于等于最小限制年份，则中断函数，不请求 */
            if (prefixYear < limitYear) {
                toggleCalculationStatus(false)
                return
            }
            if (prefixYear == limitYear) {
                if (prefixMonth < limitMonth - 1) {
                    toggleCalculationStatus(false)
                    return
                }
            }
        }

        trojan.debug("---------- 开始计算${prefixYear}年${prefixMonth + 1}月日历数据 ----------")

        val calendarList = calculateCalendarDataOfWholeMonth(year = prefixYear, month = prefixMonth)

        calendarForLinearList.addAll(0, calendarList)

        /* 计算出来的列表是二级列表和Compose中展示的列表下标不同步，此处需要展开列表后计算长度 */
        block(calendarList.flatMap { it.calendarList.chunked(7) }.size)

        toggleCalculationStatus(false)
    }

    /**
     * 初始化下一月的日历数据
     */
    fun initSuffixCalendarList() {
        toggleCalculationStatus(true)

        if (11 == suffixMonth) {
            suffixYear++
            suffixMonth = 0
        } else {
            suffixMonth++
        }

        val maxDate = dateRange.value.second

        /* 当最大日期为空或者99时，表示没有最大的限制 */
        if (maxDate.isNotEmpty() && "99" != maxDate) {
            val limitYear = maxDate.substring(0, 4).toInt()
            val limitMonth = maxDate.substring(4, 6).toInt()
            /* suffixYear，则中断函数，不请求 */
            if (suffixYear > limitYear) {
                toggleCalculationStatus(false)
                return
            }

            if (suffixYear == limitYear) {
                if (suffixMonth > limitMonth - 1) {
                    toggleCalculationStatus(false)
                    return
                }
            }
        }

        trojan.debug("---------- 开始计算${suffixYear}年${suffixMonth + 1}月日历数据 ----------")

        calendarForLinearList.addAll(calculateCalendarDataOfWholeMonth(year = suffixYear, month = suffixMonth))
        toggleCalculationStatus(false)
    }

    /**
     * 计算一整月的日历数据
     */
    private fun calculateCalendarDataOfWholeMonth(year: Int, month: Int): List<CalendarEntity<HeavyCalendar>> {
        val calendarList = arrayListOf<CalendarEntity<HeavyCalendar>>()
        /* 只有标记位添加成功后才开始计算，否则表示该标记位已存在将返回空列表 */
        if (addYearMarkBit(year, month)) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
            }

            val minDay = calendar.getActualMinimum(Calendar.DAY_OF_MONTH)
            val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            /* 添加月头标题 */
            calendarList.add(
                CalendarEntity(
                    calendarType = CalendarEntity.CalendarType.CALENDAR_MONTH,
                    calendarList = mutableStateListOf(
                        CalendarEntity.CalendarBean(
                            year = year,
                            month = month,
                            actual = true,
                        )
                    )
                )
            )

            val dayList = SnapshotStateList<CalendarEntity.CalendarBean<HeavyCalendar>>()

            for (indexDay in minDay..maxDay) {
                calendar.set(Calendar.DAY_OF_MONTH, indexDay)
                val week = calendar.get(Calendar.DAY_OF_WEEK) - 1
                dayList.add(
                    CalendarEntity.CalendarBean(
                        year = year,
                        month = month,
                        day = indexDay,
                        week = week,
                        actual = true,
                    )
                )
            }

            when (dayList.first().week) {
                0 -> {
                    repeat(6) {
                        dayList.add(
                            0,
                            CalendarEntity.CalendarBean(
                                actual = false,
                            )
                        )
                    }
                }

                else -> {
                    repeat(dayList.first().week - 1) {
                        dayList.add(
                            0,
                            CalendarEntity.CalendarBean(
                                actual = false,
                            )
                        )
                    }
                }
            }

            when {
                0 != dayList.last().week -> {
                    repeat(7 - dayList.last().week) {
                        dayList.add(
                            CalendarEntity.CalendarBean(
                                actual = false,
                            )
                        )
                    }
                }
            }

            /* 添加月数据 */
            calendarList.add(
                CalendarEntity(
                    calendarType = CalendarEntity.CalendarType.CALENDAR_DAY,
                    calendarList = dayList
                )
            )
        }

        return calendarList
    }

    /**
     * 请求当月的重磅数据
     */
    private fun requestHeavyBookList(year: Int, month: Int) {
        val dateMonth = if (month in 0..9) "${year}0$month" else "$year$month"
        if (addYearAndMonthMarkBit(markBit = dateMonth)) {
            trojan.warn("---------- 请求${dateMonth}重磅数据 ----------")
            val categoryId = initData[CATEGORY_ID]

            if (null != categoryId) {
                getHeavyListForCalendarForCompose(
                    HeavyCalendarRequest(
                        categoryId = if (0 == categoryId) null else categoryId,
                        dateMonth = dateMonth,
                    )
                )
            }
        }
    }

    /**
     * 重磅数据请求标记位
     * 计算完该年的日历数据后将该年年份加入列表，下次触发后就不再重新计算
     */
    private val heavyListMarkBit = mutableStateListOf<String>()

    /**
     * 添加标记位
     *
     * @return 是否添加成功
     */
    private fun addYearAndMonthMarkBit(markBit: String): Boolean {
        val checkMarkExist = heavyListMarkBit.contains(markBit)
        if (!checkMarkExist) {
            heavyListMarkBit.add(markBit)
        }
        return !checkMarkExist
    }

    /**
     * 通过当前第一条的下标找到当前第一条数据所在的年和月
     */
    fun getYearAndMonthForCurrentItem(index: Int) {
        val expandedList = this.calendarForLinearList.fastFlatMap { it.calendarList.chunked(7) }
        if (index in expandedList.indices) {
            val calendarBeanList = expandedList[index]

            if (calendarBeanList.any { it.actual }) {
                val year = calendarBeanList.filter { it.actual }[0].year
                val month = calendarBeanList.filter { it.actual }[0].month

                requestHeavyBookList(year = year, month = month + 1)
                requestHeavyBookList(year = year, month = (month + 2).coerceIn(1..12))
            }
        }
    }

    /**
     * 重磅商品数据请求范围
     */
    private val dateRange = mutableStateOf("" to "")

    /**
     * 重磅商品列表
     */
    val heavyCalendarBookListTag = MediatorLiveData<Unit>().apply {
        addSource(getHeavyListForCalendarOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        dateRange.value = this.minDate to this.maxDate
                    }

                    response.response?.data?.list?.apply {
                        mergeHeavyListToCalendarList(this)
                    }
                }
            }
        }
    }

    private fun mergeHeavyListToCalendarList(heavyList: List<HeavyCalendar>) {
        this.calendarForLinearList.fastFilter { CalendarEntity.CalendarType.CALENDAR_DAY == it.calendarType }.fastMap { calendarEntity ->
            calendarEntity.calendarList.fastFilter { it.actual }.fastMap { calendarBean ->
                val month = if ((calendarBean.month + 1) in 1..9) "0${calendarBean.month + 1}" else "${calendarBean.month + 1}"
                val day = if (calendarBean.day in 0..9) "0${calendarBean.day}" else "${calendarBean.day}"
                val releaseDateMock = "${calendarBean.year}${month}${day}"
                /* 将线上重磅商品列表通过releaseDate与本地的日历列表匹配并将数据写入日历数据 */
                heavyList.filter { heavyCalendar -> heavyCalendar.releaseDate == releaseDateMock }.forEach { heavyCalendar ->
                    calendarBean.extraData.value = heavyCalendar
                }
            }
        }

        var year = 0
        var month = 0
        val undeterminedDateList = mutableStateListOf<CalendarEntity.CalendarBean<HeavyCalendar>>()
        heavyList.filter { it.releaseDate.substring(6, 8) == "99" }.forEachIndexed { index, heavyCalendar ->
            year = heavyCalendar.releaseDate.substring(0, 4).toInt()
            month = heavyCalendar.releaseDate.substring(4, 6).toInt()

            if (0 == index) {
                /* 待插入的标题下标 */
                val insertedIndex = calculateTheIndexWithMonth(year, month - 1, CalendarEntity.CalendarType.CALENDAR_MONTH)

                this.calendarForLinearList.add(
                    insertedIndex + 2,
                    CalendarEntity(
                        calendarType = CalendarEntity.CalendarType.CALENDAR_HEAVY_TITLE,
                        calendarList = mutableStateListOf(
                            CalendarEntity.CalendarBean(
                                year = year,
                                month = month - 1,
                                actual = true,
                            )
                        )
                    )
                )
            }

            undeterminedDateList.add(
                CalendarEntity.CalendarBean(
                    year = year,
                    month = month,
                    actual = true,
                    extraData = mutableStateOf(heavyCalendar)
                )
            )
        }

        if (undeterminedDateList.isNotEmpty()) {
            /* 待插入的商品下标 */
            val insertedIndex = calculateTheIndexWithMonth(year, month - 1, CalendarEntity.CalendarType.CALENDAR_HEAVY_TITLE)

            if (0 <= insertedIndex) {
                this.calendarForLinearList.add(
                    insertedIndex + 1,
                    CalendarEntity(
                        calendarType = CalendarEntity.CalendarType.CALENDAR_HEAVY,
                        calendarList = undeterminedDateList
                    )
                )
            } else {
                this.calendarForLinearList.add(
                    0,
                    CalendarEntity(
                        calendarType = CalendarEntity.CalendarType.CALENDAR_HEAVY,
                        calendarList = undeterminedDateList
                    )
                )
            }
        }
    }

    /**
     * 通过月查询目标位置
     */
    private fun calculateTheIndexWithMonth(year: Int, month: Int, calendarType: CalendarEntity.CalendarType): Int {
        val index = this.calendarForLinearList.indexOfFirst {
            if (calendarType == it.calendarType) {
                it.calendarList[0].year == year && it.calendarList[0].month == month
            } else {
                false
            }
        }

        return if (1 <= index) {
            index
        } else {
            0
        }
    }

    /**
     * 日历默认显示的锚点位置
     */
    val theCalendarIndexAnchor = mutableIntStateOf(0)

    /**
     * 通过年、月查询目标位置
     */
    private fun calculateTheTargetIndexWithMonth() {
        val year = initData[YEAR]
        val month = (initData[MONTH] ?: 1)

        val index = this.calendarForLinearList.map { it.calendarList.chunked(7) }.flatten().indexOfFirst {
            if (1 == it.size) {
                it[0].year == year && it[0].month == month
            } else {
                false
            }
        }

        if (1 <= index) {
            theCalendarIndexAnchor.intValue = index
        } else {
            theCalendarIndexAnchor.intValue = 0
        }
    }

    /**
     * 列表的滚动状态
     */
    val nestedScrollSource = mutableStateOf<NestedScrollSource?>(null)

    /**
     * 更新列表的滚动状态
     */
    fun updateNestedScrollSource(nestedScrollSource: NestedScrollSource?) {
        this.nestedScrollSource.value = nestedScrollSource
    }
}