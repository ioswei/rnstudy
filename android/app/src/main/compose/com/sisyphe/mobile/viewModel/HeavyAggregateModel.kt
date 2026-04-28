package com.sisyphe.mobile.viewModel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.HeavyDetailViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.gaea.pojo.response.HeavyDetailResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.ui.util.getHeavyDetail
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs


/**
 * 数据返回
 */
open class HeavyAggregateModel(application: Application) : HeavyDetailViewModel(application) {

    val tag = MediatorLiveData<Unit>().apply {
        addSource(doGetHeavyDetailCategoryListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        updateTabBarCategoryList(it)
                    }
                }
            }
        }

        addSource(doGetHeavyDetailPageOfLiveData) { response ->

            if (inRefreshing.value && isBestHot.value) {
                inRefreshing.value = false
            }

            if (inLoadMore.value && isBestHot.value) {
                inLoadMore.value = false
            }


            when (response) {
                is RemoteWrapResponse.Error -> {
                    updateIsNeedPreData(false)
                    Log.d(
                        "doGetHeavyDetailPageOfLiveData",
                        response.errorResponse?.errorMessage + ""
                    )
                }

                is RemoteWrapResponse.Success -> {
//                    updateIsNeedPreData(false)
                    response.response?.data?.let {
                        if (hasInitData) {
                            //组装数据
                            appendDetailPageList(it.records)
                        } else {

                            if (!hasGetData.value) {
                                hasGetData.value = true
                            }

                            hasAfterData.value = true
                            hasBeforeData.value = true
                            hasInitData = true
                            hasMoreHotData.value = true
                            updateDetailPageList(it.records)
                        }
                    }
                }
            }
        }
    }

    val hasGetData = mutableStateOf(false)

    /**
     * 请求的数据大小
     */
    val pageSize = 20

    //列表数据
    var detailPageEntityList = SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>()

    fun clearAllDataList() {
        detailPageEntityList.clear()
    }

    /**
     * 是否还有之后的数据
     */
    private var hasAfterData = mutableStateOf(true)

    /**
     * 是否有之前的数据
     */
    var hasBeforeData = mutableStateOf(true)


    var hasMoreHotData = mutableStateOf(true)

    /**
     * 能够执行顶部动画
     */
    var canAnimExecuteSubTitle = mutableStateOf(true)

    /**
     * 首次更新数据
     * 主要来自顶部按钮点击，日历点击，页面刷新等
     */
    private fun updateDetailPageList(categoryList: List<HeavyDetailPageResponse.HeavyDetailPageEntity>) {
        this.detailPageEntityList.clear()

//        //数据小于pageSize，表示没有更多数据了
        if (categoryList.size < pageSize && isBestHot.value) {
            if (isBestHot.value) {
                hasMoreHotData.value = false
            } else {
                hasAfterData.value = false
                hasBeforeData.value = false
            }
        }

        categoryList.toMutableList().forEach {
            detailPageEntityList.add(it)
        }

        //日历点击
        if (comeFromClickCalendar) {
            val choosePosition = getChooseIndexForReleaseId(
                list = detailPageEntityList,
                releaseId = calendarData.value?.calendarId
            )
            updateChooseIndexPosition(choosePosition)
            comeFromClickCalendar = false
        } else {
            // 进入页面后，第一条展示规则默认展示当日数据，若当日无数据则展示历史最新一条数据（由发售时间判断）
            if (!isBestHot.value) {
                if (detailPageEntityList.size > 0) {
                    val choosePosition = getChooseIndex(detailPageEntityList)
                    nearestItemCalendarId = detailPageEntityList[choosePosition].releaseCalendarId
                    updateChooseIndexPosition(choosePosition)

                    //首次进入判断是否显示年份
                    isChooseNewYears(
                        heavyDetailViewModel = this,
                        releaseDate = detailPageEntityList[choosePosition].releaseDate,
                        currentIndex = choosePosition,
                    )
                }
            } else {
                updateChooseIndexPosition(0)
            }
        }

        //最新页面，首次进入都不会触发预加载
        if (!isBestHot.value) {
            preLoadMoreData(true)
        }
    }

    /**
     * 叠加数据
     *
     * 需求要求向上滑动展示之后的数据
     * 想下滑动展示以前的数据
     */
    private fun appendDetailPageList(categoryList: List<HeavyDetailPageResponse.HeavyDetailPageEntity>) {

        //最热
        if (isBestHot.value) {

            if (categoryList.size < pageSize) {
                Log.d("HeavyDetailModel", "categoryList.size =" + categoryList.size)
                hasMoreHotData.value = false
            }

            categoryList.forEach { entity ->
                this.detailPageEntityList.add(entity)
            }

            return
        }

        if (operator == "AFTER") {
            if (categoryList.isEmpty()) {
                hasAfterData.value = false
                updateIsNeedPreData(false)
                return
            }

            if (categoryList.size < pageSize) {
                hasAfterData.value = false
            }

            saveAfterCategoryList.clear()
            saveAfterCategoryList.addAll(categoryList)
            Log.d("HeavyDetailModel", "addAll categoryList")
        } else {
            updateIsNeedPreData(false)
            if (categoryList.isEmpty()) {
                hasBeforeData.value = false
                firstAddAfterData()
                return
            }

            if (categoryList.size < pageSize) {
                hasBeforeData.value = false
            }


            //叠加在末尾
            categoryList.forEach { entity ->
                this.detailPageEntityList.add(entity)
            }
            firstAddAfterData()
        }

    }


    /**
     * 首次进入数据加载，先加载之前的数据，数据加载好后再加载之后的数据
     */
    private fun firstAddAfterData() {

        if (isBestHot.value) {
            return
        }

        viewModelScope.launch {
            //等待其他compose数据变化后的重组
            delay(500L)
            if (hasAfterData.value) {
                if (isChooseSmallImage.value) {
                    //小图如果小于等于6，则预请求，因为换屏幕划不动
                    if (detailPageEntityList.size <= 6) {
                        Log.d("HeavyDetailModel", "触发首次预请求小图逻辑")
                        preLoadMoreData(false)
                    }
                } else {
                    //大图则是==1
                    if (detailPageEntityList.size == 1) {
                        Log.d("HeavyDetailModel", "触发首次预请求大图逻辑")
                        preLoadMoreData(false)
                    }
                }
            }
        }
    }


    //保存的预加载数据
    var saveAfterCategoryList = mutableListOf<HeavyDetailPageResponse.HeavyDetailPageEntity>()


    /**
     * 顶部tabBar分类完整数据
     */
    val mTabBarCategoryList: MutableList<HeavyDetailResponse.HeavyDetailCategoryEntity> =
        mutableListOf()


    /**
     * 顶部tabBar ui展示数据
     */
    val mTabBarList = mutableStateListOf<String>()

    /**
     * 更新标题数据
     */
    private fun updateTabBarCategoryList(tabBarList: MutableList<HeavyDetailResponse.HeavyDetailCategoryEntity>) {
        mTabBarCategoryList.clear()
        mTabBarCategoryList.addAll(tabBarList)
        mTabBarCategoryList.add(0, HeavyDetailResponse.HeavyDetailCategoryEntity(-1, "全部"))

        mTabBarList.clear()
        tabBarList.forEach {
            mTabBarList.add(it.categoryName)
        }
        mTabBarList.add(0, "全部")
    }

    /**
     * 是否初始化过数据
     */
    var hasInitData = false

    /**
     * 当前卡片item位置
     */
    var nowChooseIndexPosition: Int = 0

    /**
     * 滑动位置监
     */
    val isScrollToPosition = mutableStateOf(false)

    fun updateChooseIndexPosition(position: Int) {
        nowChooseIndexPosition = position
        isScrollToPosition.value = true
    }

    /**
     * 真实点选中位置
     */
    var nowChooseRealTimeIndexPosition = mutableIntStateOf(0)

    /**
     * 开始时间
     */
    var beginDate = mutableStateOf("")

    /**
     * 开始时间更新
     */
    private fun updateBeginDate(data: String) {
        beginDate.value = data
    }

    /**
     * 当前是否是最热
     */
    var isBestHot = mutableStateOf(false)

    /**
     * 当前是否是小图模式
     */
    var isChooseSmallImage = mutableStateOf(true)

    /**
     * 当前是否需要预请求数据
     */
    var isNeedPreData = mutableStateOf(false)


    /**
     * 更新是否需在预请求数据
     */
    fun updateIsNeedPreData(needPreData: Boolean) {
        isNeedPreData.value = needPreData
    }

    /**
     * 当前年份
     */
    var nowChooseYears = mutableStateOf("")

    /**
     * 更新当前选中的年份
     */
    fun updateNowChooseYears(years: String) {
        nowChooseYears.value = years
    }

    /**
     * 年份显示隐藏关键key
     */
    var isShowYears = mutableStateOf(false)

    /**
     * 请求位置tag
     */
    var operator: String = ""

    /**
     * 上拉下载下拉刷新
     * 当前加载位置
     */
    var nowChoosePageIndex = mutableIntStateOf(1)

    /**
     * 是否显示置顶按钮
     */
    var isShowBackTopBottom = mutableStateOf(false)

    /**
     * 距离当天最近的releaseCalendarId
     */
    var closestTheDay: Int = 0

    /**
     * 当前是正在刷新
     */
    var inRefreshing = mutableStateOf(false)

    /**
     * 当前正在上拉加载更多
     */
    var inLoadMore = mutableStateOf(false)




    /**
     * 顶部tabbarIndex
     */
    var nowChooseTabBarIndex = mutableIntStateOf(0)

    /**
     * 日历返回数据对象
     */
    val calendarData = mutableStateOf<ClickCalendarData?>(null)

    /**
     * 设置日历返回对象
     */
    fun setCalendarData(obj: ClickCalendarData) {
        calendarData.value = obj
    }

    /**
     * 是否来自点击发售日历
     */
    var comeFromClickCalendar = false

    /**
     * 当前是否显示了日历
     */
    var isShowingCalendar = mutableStateOf(false)


    /**
     * 点击日历
     */
    data class ClickCalendarData(var releaseDate: String, var calendarId: Int)

    /**
     * 和当天相距最近的item
     */
    var nearestItemCalendarId: Int = 0


    /**
     * 列表的滚动状态
     */
    val nestedScrollSource2 = mutableStateOf<NestedScrollSource?>(null)

    /**
     * 更新列表的滚动状态
     */
    fun updateNestedScrollSource2(nestedScrollSource: NestedScrollSource?) {
        this.nestedScrollSource2.value = nestedScrollSource
    }


    /**
     * 获取当前选中位置，通过当前时间
     */
    fun getChooseIndex(list: SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>): Int {
        val copyList = list.map { it.copy() }.toMutableStateList()
        //当前的时间
        val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(
            CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
            0L
        )
        val currentDate =
            Instant.ofEpochMilli(systemTimestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        copyList.forEach { data ->
            if (data.releaseDate.endsWith("99")) {
                val prefix = data.releaseDate.substring(0, data.releaseDate.length - 2)
                // 返回替换后的结果
                data.releaseDate = prefix + "01"
            }
        }
        var nearestDateIndex = 0
        try {
            // 解析日期字符串列表为 LocalDate 列表
            val dates = copyList.map { LocalDate.parse(it.releaseDate, formatter) }
            // 寻找最接近当前日期的日期的位置
            nearestDateIndex = findNearestDateIndex(dates, currentDate) ?: 0
            Log.d("getChooseIndex", "当前选中的位置为$nearestDateIndex")
            closestTheDay = list[nearestDateIndex].releaseCalendarId
        } catch (e: Exception) {
            Log.e("getChooseIndex", e.message.toString())
        }
        return nearestDateIndex
    }

    /**
     * 获取当前选中位置，通过当前id
     */
    private fun getChooseIndexForReleaseId(
        list: SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>,
        releaseId: Int?
    ): Int {
        if (releaseId == null) {
            return 0
        }
        val position = list.indexOfFirst {
            it.releaseCalendarId == releaseId
        }
        return if (position == -1) {
            0
        } else {
            position
        }
    }

    /**
     * 寻找最接近当前日期的日期的位置
     */
    private fun findNearestDateIndex(dates: List<LocalDate>, targetDate: LocalDate): Int? {
        if (dates.isEmpty()) return null
        return dates.indices.minByOrNull { abs(dates[it].toEpochDay() - targetDate.toEpochDay()) }
    }

    /**
     * 预请求逻辑
     */
    fun preLoadMoreData(isPreLoadMore: Boolean) {

        if (isBestHot.value) {
            return
        }

        //预加载数据，isPreLoadMore false  加载以后得，ture 加载之前数据
        if (isNeedPreData.value) {
            Log.d("HeavyDetailModel", "还在请求中")
            return
        }
        Log.d("HeavyDetailModel", "上拉加载更多 ture 上滑-之前，false 下滑-之后 ---$isPreLoadMore")
        //没有当前日期之前的数据
        if (isPreLoadMore && !hasBeforeData.value) {
            Log.w("HeavyDetailModel", "没有当前日期之前的数据")
            return
        }
        //没有当前日期之后的数据
        if (!isPreLoadMore && !hasAfterData.value) {
            Log.w("HeavyDetailModel", "没有当前日期之后的数据")
            return
        }

        //之前还是之后标识
        val operatorState = if (isPreLoadMore) {
            "BEFORE"
        } else {
            "AFTER"
        }

        //开始时间
        if (detailPageEntityList.size > 0) {
            val beginDate = if (operatorState == "BEFORE") {
                detailPageEntityList[detailPageEntityList.size - 1].releaseDate
            } else {
                detailPageEntityList[0].releaseDate
            }
            operator = operatorState
            updateBeginDate(beginDate)
        }

        updateIsNeedPreData(true)
    }

}

/**
 * 发售日期格式化
 */
fun formatDate(inputDate: String, isToBeSold: Boolean): String {
    // 原始日期格式
    val originalFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    // 目标日期格式
    val targetFormat = if (!isToBeSold) {
        SimpleDateFormat("MM月dd日发售", Locale.getDefault())
    } else {
        SimpleDateFormat("敬请期待", Locale.getDefault())
    }
    // 解析原始日期字符串为 Date 对象
    val date = originalFormat.parse(inputDate)
    // 如果日期字符串无效，则返回一个空字符串或其他适当的默认值
    // 这里的 ?: 是 Kotlin 的 Elvis 操作符，当 ?: 左侧的表达式为 null 时，会返回它右侧的值
    return if (date != null) {
        // 使用目标格式器对 Date 对象进行格式化
        targetFormat.format(date)
    } else {
        "日期格式错误"
    }
}

/**
 * 显示年份
 * 如果是第一条数据，则显示年份
 * 如果是今年，不显示
 * 年份的显示是最后一条
 */
fun isChooseNewYears(
    heavyDetailViewModel: HeavyAggregateModel,
    releaseDate: String,
    currentIndex: Int,
) {
    if (heavyDetailViewModel.isBestHot.value) {
        heavyDetailViewModel.isShowYears.value = false
        return
    }

    val nowLocalYears = getCurrentYear().toString()
    val nowRemoteYearData = releaseDate.substring(0, 4)
    val data = heavyDetailViewModel.detailPageEntityList
    if (heavyDetailViewModel.isChooseSmallImage.value) {

        if (currentIndex == 0 && nowLocalYears != nowRemoteYearData) {
            heavyDetailViewModel.isShowYears.value = true
            heavyDetailViewModel.updateNowChooseYears(nowRemoteYearData)
            return
        }

        var afterNextIndexData = ""
        var afterNextTwoIndexData = ""
        if (data.size > currentIndex - 1 && currentIndex != 0) {
            val nextIndexData = data[currentIndex - 1]
            afterNextIndexData = nextIndexData.releaseDate.substring(0, 4)
        }

        if (data.size > currentIndex + 1) {
            val nextTwoIndexData = data[currentIndex + 1]
            afterNextTwoIndexData = nextTwoIndexData.releaseDate.substring(0, 4)
        }

        //优先判断第一个为准
        if (nowRemoteYearData != afterNextIndexData && afterNextIndexData != "") {
            val isShow = nowRemoteYearData != nowLocalYears
            heavyDetailViewModel.isShowYears.value = isShow
            if (isShow) {
                heavyDetailViewModel.updateNowChooseYears(nowRemoteYearData)
            }
            return
        }

        if (nowRemoteYearData != afterNextTwoIndexData && afterNextTwoIndexData != "") {
            val isShow = afterNextTwoIndexData != nowLocalYears
            heavyDetailViewModel.isShowYears.value = isShow
            if (isShow) {
                heavyDetailViewModel.updateNowChooseYears(afterNextTwoIndexData)
            }
            return
        }
        //不匹配显示规则
        heavyDetailViewModel.isShowYears.value = false

    } else {

        if (currentIndex == 0 && nowLocalYears != nowRemoteYearData) {
            heavyDetailViewModel.isShowYears.value = true
            heavyDetailViewModel.updateNowChooseYears(nowRemoteYearData)
            return
        }

        val afterYearData: String
        if (data.size > currentIndex - 1 && currentIndex != 0) {
            val lastIndexData = data[currentIndex - 1]
            afterYearData = lastIndexData.releaseDate.substring(0, 4)
            val isShow = (nowRemoteYearData != afterYearData) && (nowLocalYears != nowRemoteYearData)
            heavyDetailViewModel.isShowYears.value = isShow
            if (isShow) {
                heavyDetailViewModel.updateNowChooseYears(nowRemoteYearData)
            }
        }
    }
}

fun intoDetail(heavyProductEntity: HeavyDetailPageResponse.HeavyDetailPageEntity) {
    val diffServiceLocalTimeMillis = System.currentTimeMillis() - Poseidon.getLong(
        CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
        0L
    )
    if (
        heavyProductEntity.cardLinkType == 2
        && heavyProductEntity.cardLinkStartTimeStamp < diffServiceLocalTimeMillis
        && heavyProductEntity.cardLinkEndTimeStamp > diffServiceLocalTimeMillis
    ) {
        //走通用跳转逻辑
        jumpNewAction(
            linkType = heavyProductEntity.linkType,
            skipName = heavyProductEntity.skipName,
            skipValue = heavyProductEntity.skipValue,
            subSkipType = heavyProductEntity.subSkipType,
            subSkipValue = heavyProductEntity.subSkipValue
        )
    } else {
        //重磅详情
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withSerializable(
                CommonConstant.BundleKey.COME_FROM_INFO,
                CommonConstant.Scene.ACTIVITY_LINK
            )
            .withString(
                CommonConstant.BundleKey.HYBRID_URL,
                getHeavyDetail(heavyProductEntity.releaseCalendarId)
            )
            .navigation()
    }
}

fun getCurrentYear(): Int {
    val calendar = Calendar.getInstance()
    return calendar.get(Calendar.YEAR)
}

