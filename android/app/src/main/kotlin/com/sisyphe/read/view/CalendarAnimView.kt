package com.sisyphe.read.view

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager2.widget.ViewPager2
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.poseidon.Poseidon
import com.sisyphe.framework.getOffsetAfterDay
import com.sisyphe.framework.getOffsetBeforeDay
import com.sisyphe.framework.getOffsetDayAtMostTime
import com.sisyphe.gaea.pojo.request.CalendarListRequest
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.read.adapter.CalendarAnimGestureAdapter
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimViewBinding
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import com.sisyphe.read.utils.CalendarUtils
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


/**
 * 动画页面
 * 外层为动画
 * 里面包含了真实的view，目前为viewpager实现
 * mChooseTodayTimestamp 如果有此字段且不为0，表示是扫一扫过来，需要执行开启宝箱等罗
 */
@AndroidEntryPoint
class CalendarAnimView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(), ViewModelAccessor by ViewModelInjector(context) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val mBinding = LibReadViewCalendarAnimViewBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 当前选中的位置
     */
    private var mNowViewPagerChoosePosition = 0


    /**
     * 请求数据偏移天数
     */
    companion object {
        private const val OFFSET_DATE = 20
    }

    /**
     * 当天时间信息，系统返回的时间
     */
    private var todayTimestamp = 0L

    /**
     * 当天日期信息
     */
    private var mTodayCalendar: Calendar? = null

    /**
     * 用户选择日期信息
     */
    private var mUserClickCalendar: Calendar? = null

    /**
     * viewpager的adapter
     */
    private var mAdapter = CalendarAnimGestureAdapter(context)

    /**
     * 第一次初始化
     */
    private var mIsFirstInit = true

    /**
     *日历选中事件
     */
    private var mChooseDataListener: ChooseDataListener? = null

    /**
     * 当前扫一扫进来日期是否是当天,如果为true 正常逻辑，否则需要跳转到某一天
     */
    private var mScanIntoIsCurrentDay = true

    /**
     * 扫一扫进入的传入的字段
     */
    private var mChooseTodayTimestamp: Long = 0L

    /**
     * 当前是否来着切换顶部标题
     */
    private var mIsFromChangeTabBar = false

    /**
     * 清理全部动画
     */
    private var mCleanAllAnim = false

    /**
     * 防重复点击标志位
     */
    private var mClickMillis = 0L

    /**
     * 明天见前一位
     */
    private var mTomorrowLastPosition = 0

    /**
     * 当前页是否只是为了做动画
     * 主要作用于翻页效果，翻页效果实现逻辑为跳转到前一页然后翻页回来
     * 当翻页效果时候，当前页面的选中事件没任何意思
     */
    private var mNowStatusIsTurnPage = false

    /**
     * 上一次onPageScrollStateChanged选中的位置，主要用于回调防重复
     */
    private var mLastPageSelectPosition = -1

    /**
     * 点击阅历文字展开更多
     */
    private var mIsClickExpandText = false

    private val mSimpleSdf by lazy { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }

    init {
        mBinding.libReadViewCalendarAnimViewViewPagerView.setPageTransformer(PageTurningTransformer())
        mBinding.libReadViewCalendarAnimViewViewPagerView.adapter = mAdapter
        mBinding.libReadViewCalendarAnimViewViewPagerView.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (mNowStatusIsTurnPage) {
                    mNowStatusIsTurnPage = false
                    return
                }

                if (mIsClickExpandText) {
                    return
                }

                preRequestData(position)
                setCurrentPage(position)
                resetGuideView()
                resetSpecificView()
                isShowTodayIcon(position, mNowViewPagerChoosePosition)
                mBinding.libReadViewCalendarAnimViewQuestionnaire.setCurrentPosition(position)
                mNowViewPagerChoosePosition = position
                val data = mAdapter.getArrayList()[position]
                //明天见
                if (data.calendarDate > mAdapter.getTodayCalendar() && mAdapter.getTodayCalendar() != 0L) {
                    mChooseDataListener?.onChooseCalendarData(data, true)
                    mBinding.libReadViewCalendarAnimViewSpecificView.visibility = View.GONE
                    mBinding.libReadViewCalendarAnimViewQuestionnaire.visibility = View.GONE
                    mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility = View.GONE
                    showTomorrowBottomUi(true)
                } else {
                    mChooseDataListener?.onChooseCalendarData(data, false)
                    if (!mCleanAllAnim) {
                        isShowSpecificView(data, position, mIsFromChangeTabBar)
                    }
                    setCalendarFeedBack(data)
                    mTomorrowLastPosition = position
                    showTomorrowBottomUi(false)
                }
                mIsFromChangeTabBar = false
                mCleanAllAnim = false
            }


            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)

                if (mIsClickExpandText) {
                    return
                }

                if (state == 0 && mLastPageSelectPosition != mNowViewPagerChoosePosition) {
                    if (mNowViewPagerChoosePosition >= mAdapter.getArrayList().size) {
                        return
                    }
                    val data = mAdapter.getArrayList()[mNowViewPagerChoosePosition]
                    mChooseDataListener?.viewpagerSelectedDone(data)
                    mLastPageSelectPosition = mNowViewPagerChoosePosition
                }
            }
        })

        //引导动画
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.setPlayingListener(object :
            CalendarAnimGuideConfigView.LottiePlayingListener {
            override fun isDone(position: Int) {
                if (position == mNowViewPagerChoosePosition) {
                    mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility = View.GONE
                }
            }
        })

        //阅历反馈
        mBinding.libReadViewCalendarAnimViewQuestionnaire.setHideListener(object : CalendarAnimFeedbackView.HideListener {
            override fun hide() {
                mBinding.libReadViewCalendarAnimViewQuestionnaire.visibility = View.INVISIBLE
                mAdapter.getArrayList()[mNowViewPagerChoosePosition].hasShowFeedback = false
                mChooseDataListener?.hideFeedback(mAdapter.getArrayList()[mNowViewPagerChoosePosition])
            }
        }, mAdapter)

        //数据请求
        mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(0, false)
    }


    /**
     * 重新写数据的预加载逻辑
     */

    private fun preRequestData(position: Int) {
        //向后请求
        if (position > mNowViewPagerChoosePosition) {
            preLoadData(true)
        } else {
            preLoadData(false)
        }
    }


    /**
     * 特殊日期动画
     * 配置后，周期内每次重启App 并进入阅历详情页都会出现
     * 特殊日期播放完成后才能播放宝箱之前的动画以及引导动画
     *
     */
    private fun isShowSpecificView(
        data: CalendarListResponse.CalendarEntity,
        nowChoosePosition: Int,
        isFromChangeTabBar: Boolean
    ) {
        trojan.debug("isFromChangeTabBar=$isFromChangeTabBar")
        if (isFromChangeTabBar) {
            //只执行宝箱的抖动效果
            Handler(Looper.getMainLooper()).postDelayed({
                showCurrentPageAnim(
                    mNowViewPagerChoosePosition
                )
            }, 200)
            return
        }


        //有特殊动画情况
        if (data.hasEffectConfig) {
            trojan.debug("hasEffectConfig")
            mBinding.libReadViewCalendarAnimViewSpecificView.resetAnim()
            mBinding.libReadViewCalendarAnimViewSpecificView.setChooseDayData(
                data,
                object : CalendarAnimSpecificDateView.LottiePlayingListener {
                    override fun isDone() {
                        trojan.debug("isDone")
                        CalendarAnimConfigUtils.setSpecificViewAnimState(false)
                        isShowGuideConfig(data, nowChoosePosition)
                        showCurrentPageAnim(nowChoosePosition)
                        mBinding.libReadViewCalendarAnimViewSpecificView.visibility = View.GONE
                    }
                })
            mBinding.libReadViewCalendarAnimViewSpecificView.visibility = View.VISIBLE
        } else {

            //无特殊动画
            isShowGuideConfig(data, nowChoosePosition)
            //加延迟的原因是为了能够获取到tag,并且播放动画
            Handler(Looper.getMainLooper()).postDelayed({
                showCurrentPageAnim(mNowViewPagerChoosePosition)
            }, 200)
            mBinding.libReadViewCalendarAnimViewSpecificView.visibility = View.GONE
        }
    }


    /**
     * 设置当前页面是否播放有宝箱动画
     */
    fun showCurrentPageAnim(position: Int) {
        val tag = "myView$position"
        try {
            val currentView: View = mBinding.libReadViewCalendarAnimViewViewPagerView.findViewWithTag(tag)
            (currentView as CalendarAnimContentView).isShowCurrentAnim()
        } catch (e: Exception) {
            trojan.exception(e)
        }
    }


    /**
     * 告诉对应的page选中事件
     */
    fun setCurrentPage(position: Int) {
        val tag = "myView$position"
        try {
            val currentView: View = mBinding.libReadViewCalendarAnimViewViewPagerView.findViewWithTag(tag)
            (currentView as CalendarAnimContentView).currentPageChooseListener()
        } catch (e: Exception) {
            trojan.exception(e)
        }
    }

    /**
     * 对外暴露请求数据
     */
    fun startRequestData(chooseTodayTimestamp: String?) {
        chooseTodayTimestamp?.let {
            try {
                mChooseTodayTimestamp = CalendarUtils.timeStringToLongNorm(chooseTodayTimestamp)
            } catch (e: Exception) {
                mChooseTodayTimestamp = 0L
                trojan.exception(e)
            }
        }

        requestData()
        requestTomorrowData()
    }


    /**
     * 是否显示回到今天功能
     * 直到当前日期不是今天，就显示
     */
    private fun isShowTodayIcon(nowChoosePosition: Int, lastChoosePosition: Int) {
        val allListData = mAdapter.getArrayList()
        val chooseCalendarDate = allListData[nowChoosePosition].calendarDate
        val todayCalendar = mAdapter.getTodayCalendar()
        if (chooseCalendarDate != todayCalendar) {
            mChooseDataListener?.onPageSelect(nowChoosePosition, lastChoosePosition, false)
        } else {
            mChooseDataListener?.onPageSelect(nowChoosePosition, lastChoosePosition, true)
        }
    }


    /**
     * 预加载逻辑变化
     * 1：如果向后滑动最后4的时候向后加载数据
     * 2：如果向前，如果滑动前4的时候向前加载数据
     */
    private fun preLoadData(isNext: Boolean) {
        val data = mAdapter.getArrayList()
        val dataAllPosition = data.size - 1

        if (dataAllPosition <= mNowViewPagerChoosePosition) {
            return
        }

        //以后得数据
        if (isNext) {
            if (mNowViewPagerChoosePosition > dataAllPosition - 10 && !mAdapter.hasGetAllNextData()) {
                trojan.debug("123")
                preRequestData(data[mNowViewPagerChoosePosition], true)
            }
            return
        }

        //以前的数据预加载
        if (mNowViewPagerChoosePosition < 10) {
            preRequestData(data[mNowViewPagerChoosePosition], false)
        }

    }


    /**
     * 和老版本阅历保持一致，则每次onpageSelete则重新请求当天数据
     * 在补充到当前的逻辑中
     */
    private fun preRequestData(data: CalendarListResponse.CalendarEntity, isNext: Boolean) {
        if (!isDoubleClick()) {
            val calendarDate = data.calendarDate
            val calendar = Calendar.getInstance(Locale.CHINA).apply {
                timeInMillis = calendarDate
            }
            requestCacheCalendar(calendar, isNext)
        }
    }

    private fun isDoubleClick(): Boolean {
        val currentMillis = System.currentTimeMillis()
        if (currentMillis - mClickMillis < 800) {
            return true
        }
        mClickMillis = currentMillis
        return false
    }


    /**
     * 是否显示推荐配置
     * 都一天为单位，不考虑小时的情况
     */
    private fun isShowGuideConfig(
        data: CalendarListResponse.CalendarEntity,
        nowChoosePosition: Int
    ) {
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            if (it.canApply) {
                CalendarAnimConfigUtils.getCalendarAnimEntity()?.let { animEntity ->
                    try {
                        val startTime = CalendarUtils.timeStringToLong(animEntity.activityStartDate)
                        val calendarDate = data.calendarDate
                        val isDay = CalendarUtils.areTimestampsOnSameDay(startTime, calendarDate)
                        if (isDay) {
                            setGuideUi(nowChoosePosition)
                        } else {
                            mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility =
                                View.GONE
                        }
                    } catch (e: Exception) {
                        trojan.exception(e)
                    }
                }
            }
        }
    }

    /**
     * 动态设置窗口样式
     */
    private fun setGuideUi(nowChoosePosition: Int) {
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            it.guideConfig?.let { config ->
                val marginTop = config.guideSizeYOffset * this.height
                val marginStart = config.guideSizeXOffset * this.width
                mBinding.libReadActivityNativeAnimCalendarGuideConfig.apply {
                    val mLayoutParams: LayoutParams = layoutParams as LayoutParams
                    mLayoutParams.marginStart = marginStart.toInt()
                    mLayoutParams.topMargin = marginTop.toInt()
                    layoutParams = mLayoutParams
                }
            }
        }
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.setResetUi(
            this.width,
            this.height,
            nowChoosePosition
        )
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility = View.VISIBLE
    }


    /**
     * 显示标准版ui还是生肖版
     * 切换版本时候，除了有宝箱的动画需要执行外
     * 其他的均不执行
     */
    fun setIsNormUi(isUiType: Boolean) {
        mAdapter.setIsNormUi(isUiType)
        resetSpecificView()
        if (mAdapter.getArrayList().size != 0) {
            mIsFromChangeTabBar = true
            mBinding.libReadViewCalendarAnimViewViewPagerView.adapter = mAdapter
            mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(
                mNowViewPagerChoosePosition,
                false
            )
        }
    }


    private fun resetSpecificView() {
        CalendarAnimConfigUtils.setSpecificViewAnimState(false)
        mBinding.libReadViewCalendarAnimViewSpecificView.resetAnim()
        mBinding.libReadViewCalendarAnimViewSpecificView.visibility = View.GONE
    }

    private fun resetGuideView() {
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.resetAnim()
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility = View.GONE
    }


    /**
     * 刷新全部数据
     */
    fun notifyDataSetChanged() {
        mBinding.libReadViewCalendarAnimViewViewPagerView.adapter = mAdapter
        mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(
            mNowViewPagerChoosePosition,
            false
        )
    }

    fun notifyDataSetChangedButNoAnim() {
        mCleanAllAnim = true
        mBinding.libReadViewCalendarAnimViewViewPagerView.adapter = mAdapter
        mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(
            mNowViewPagerChoosePosition,
            false
        )
    }


    /**
     * 请求全部数据，刷新当前页面
     */
    fun refreshData() {
        //如果是在明天见请求，则回退到当前时间,不做明天见的数据刷新
        val calendarEntity = mAdapter.getArrayList()[mNowViewPagerChoosePosition]
        val chooseCalendarDate = if (calendarEntity.calendarDate > mAdapter.getTodayCalendar() && mAdapter.getTodayCalendar() != 0L) {
            //明天见
            mNowViewPagerChoosePosition -= 1
            val data = mAdapter.getArrayList()[mNowViewPagerChoosePosition]
            data.calendarDate
        } else {
            calendarEntity.calendarDate
        }

        val calendar = Calendar.getInstance(Locale.CHINA).apply {
            timeInMillis = chooseCalendarDate
        }
        setUserClickCalendar(calendar, true)
    }


    /**
     * 关闭引导相关动画
     */
    fun closeGuideAnim() {
        mBinding.libReadActivityNativeAnimCalendarGuideConfig.visibility = View.GONE
    }

    /**
     * 点击阅历展开更多
     */
    fun clickExpandText() {
        mIsClickExpandText = true
        launch {
            delay(500)
            mIsClickExpandText = false
        }
    }

    /**
     * 用户点击日历后的选择效果
     * 需要重新请求数据
     */
    fun setUserClickCalendar(calendar: Calendar, isRefresh: Boolean = false) {
        //如果日期是当天，则不做任何处理
        if (mAdapter.getArrayList().getOrNull(mNowViewPagerChoosePosition)?.calendarDate?.let { calendar.judgeIsToday(it) } == true && !isRefresh) {
            trojan.debug("judgeIsToday")
            return
        }
        mChooseDataListener?.closeCalendarView()
        mIsFirstInit = false
        mUserClickCalendar = calendar
        requestCalendar(calendar)
    }


    /**
     * 底部明天的显示和隐藏需要对下面的评论逐组件进行显示和隐藏设置
     */
    private fun showTomorrowBottomUi(isShow: Boolean) {
        if (isShow) {
            mBinding.libReadViewCalendarAnimViewTomorrowBottomView.visibility = View.VISIBLE
        } else {
            if (mBinding.libReadViewCalendarAnimViewTomorrowBottomView.visibility == View.VISIBLE) {
                mBinding.libReadViewCalendarAnimViewTomorrowBottomView.visibility = View.GONE
            }
        }
    }

    /**
     * 获取当天时间
     */
    private fun requestData() {
        //当天时间，取代系统返回时间
        todayTimestamp = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, Calendar.getInstance(Locale.CHINA).timeInMillis) * 1000L

        //当天信息
        mTodayCalendar = Calendar.getInstance(Locale.CHINA).apply {
            timeInMillis = todayTimestamp
        }

        if (mChooseTodayTimestamp != 0L) {
            mTodayCalendar?.let { calendar ->
                mScanIntoIsCurrentDay = calendar.judgeIsToday(mChooseTodayTimestamp)
            }
        }

        //扫一扫进入，且不是扫的当天
        if (mChooseTodayTimestamp != 0L && !mScanIntoIsCurrentDay) {
            mUserClickCalendar = Calendar.getInstance(Locale.CHINA).apply {
                timeInMillis = mChooseTodayTimestamp
            }
            requestCalendar(mUserClickCalendar!!)
            mChooseDataListener?.firstRequestData(mChooseTodayTimestamp)
            return
        }

        mChooseDataListener?.firstRequestData(todayTimestamp)
        //正常当天进入阅历主页
        requestCalendar(mTodayCalendar!!)
    }


    /**
     * 设置明天见数据
     */
    private fun requestTomorrowData() {
        focusCardViewViewModel.getCalendarTomorrow().observe(activity) { response ->
            response?.response?.let {
                mBinding.libReadViewCalendarAnimViewTomorrowBottomView.setData(it)
            }
        }
    }


    /**
     * 获取某个日期当月的阅历数据
     * @param calendar 目标日期
     */
    private fun requestCalendar(calendar: Calendar) {
        focusCardViewViewModel.getCalendarDayList(
            CalendarListRequest(
                dateList = calendar.getOffsetDayAtMostTime(
                    OFFSET_DATE, calendar.timeInMillis + (24 * 60 * 60 * 1000)
                )
            )
        ).observe(activity) {
            val response = it.response
            val calendarDayList = response?.data
            calendarDayList?.let {
                renderCalendar(calendarDayList)
            }
        }
    }


    /**
     * 获取某个日期当月的阅历数据
     * @param calendar 目标日期
     */
    private fun requestCacheCalendar(calendar: Calendar, isNext: Boolean) {
        val dateList = if (isNext) {
            calendar.getOffsetAfterDay(OFFSET_DATE, todayTimestamp + (24 * 60 * 60 * 1000))
        } else {
            calendar.getOffsetBeforeDay(OFFSET_DATE)
        }
        focusCardViewViewModel.getCalendarDayList(CalendarListRequest(dateList = dateList))
            .observe(activity) {
                val response = it.response
                val calendarDayList = response?.data
                calendarDayList?.let {
                    val nowChooseData =
                        mAdapter.getArrayList()[mNowViewPagerChoosePosition].calendarDate
                    mAdapter.append(calendarDayList)
                    val position = mAdapter.getPositionForCalendar(nowChooseData)
                    trojan.debug("当前的位置为$position")
                    mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(
                        position,
                        false
                    )
                }
            }
    }


    /**
     * 对于数据进行组装
     * needCleanData 为false 表示来着预加载数据
     */
    private fun renderCalendar(calendarDayList: MutableList<CalendarListResponse.CalendarEntity>) {
        //正常渲染逻辑
        mAdapter.reseatData(calendarDayList)
        val index = if (mIsFirstInit) {
            if (mScanIntoIsCurrentDay) {
                //显示今天数据
                findTargetCalendarIndex(calendar = mTodayCalendar!!, calendarList = calendarDayList)
            } else {
                //扫一扫进入
                findTargetCalendarIndex(
                    calendar = mUserClickCalendar!!,
                    calendarList = calendarDayList
                )
            }
        } else {
            //来着用户选择日历，显示用户选择当天时间
            findTargetCalendarIndex(calendar = mUserClickCalendar!!, calendarList = calendarDayList)
        }


        /**
         * 这里逻辑的意思，如果mScanIntoIsCurrentDay为ture走正常逻辑，里面一定会包含当天的信息，为false的时候，表示扫一扫过来
         * 请求的数据不一定包含当天的信息，所以每次进来的时候需要判断是否得到了当天的位置信息，用来判断明天页面
         */
        if (mIsFirstInit || mAdapter.getTodayCalendar() == 0L) {
            //如果用户扫一扫进入，那么可能没有得到今天的位置
            if (mScanIntoIsCurrentDay) {
                mAdapter.setTodayCalendar(index)
            } else {
                val position = findTargetCalendarIndex(
                    calendar = mTodayCalendar!!,
                    calendarList = calendarDayList
                )
                if (position != -1) {
                    mAdapter.setTodayCalendar(index)
                }
            }
            mBinding.libReadViewCalendarAnimViewSkeletonBg.visibility = View.GONE
            mChooseDataListener?.skeletonHide()
        }

        mNowViewPagerChoosePosition = if (index == -1) {
            0
        } else {
            index
        }

        mBinding.libReadViewCalendarAnimViewViewPagerView.adapter = mAdapter
        mBinding.libReadViewCalendarAnimViewTomorrowBottomView.visibility = View.GONE
        choosePageTurningShowAnim(mNowViewPagerChoosePosition)

        //修复第一次未执行viewpagerSelectedDone回调，因为viewpager第一次不会执F行onPageScrollStateChanged方法
        val data = mAdapter.getArrayList().getOrNull(mNowViewPagerChoosePosition)
        data?.let { mChooseDataListener?.viewpagerSelectedDone(it, true) }

    }


    /**
     * 翻页动画的位置选中
     * 首次进入的翻页效果只有当天有
     *
     */
    private fun choosePageTurningShowAnim(position: Int) {
        mBinding.libReadViewCalendarAnimViewViewPagerView.setCurrentItem(position, false)
    }


    private fun findTargetCalendarIndex(
        calendar: Calendar,
        calendarList: MutableList<CalendarListResponse.CalendarEntity>
    ): Int {
        calendarList.forEachIndexed { index, bean ->
            if (mSimpleSdf.format(bean.calendarDate) == mSimpleSdf.format(calendar.timeInMillis)) {
                return index
            }
        }
        return -1
    }


    /**
     * 反馈回调
     */
    private fun setCalendarFeedBack(calendarEntity: CalendarListResponse.CalendarEntity) {
        //显示阅历配置
        if (calendarEntity.hasShowFeedback) {
            mBinding.libReadViewCalendarAnimViewQuestionnaire.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimViewQuestionnaire.updateData(calendarEntity)
        } else {
            mBinding.libReadViewCalendarAnimViewQuestionnaire.visibility = View.INVISIBLE
        }
    }


    /**
     * 回到今天
     */
    fun setBackToday() {
        val calendar = Calendar.getInstance(Locale.CHINA).apply {
            timeInMillis = mAdapter.getTodayCalendar()
        }
        setUserClickCalendar(calendar)
    }


    /**
     * 判断时间是不是当天以内
     */
    private fun Calendar.judgeIsToday(todayTimestamp: Long): Boolean {
        return mSimpleSdf.format(todayTimestamp) == mSimpleSdf.format(this.timeInMillis)
    }


    fun setCalenderChooseListener(chooseDataListener: ChooseDataListener) {
        mChooseDataListener = chooseDataListener
    }

    interface ChooseDataListener {
        fun onPageSelect(
            nowChoosePosition: Int,
            lastChoosePosition: Int,
            isChooseCurrentDay: Boolean,
        )

        fun onChooseCalendarData(data: CalendarListResponse.CalendarEntity, isTomorrow: Boolean)

        /**
         * 主要用于系统埋点
         */
        fun firstRequestData(data: Long)

        /**
         * 关闭原生日历
         */
        fun closeCalendarView()

        /**
         * 隐藏反馈的ui
         */
        fun hideFeedback(data: CalendarListResponse.CalendarEntity)

        /**
         * 骨架片消失事件
         */
        fun skeletonHide()

        /**
         * 翻页动画执行完成是否内部
         */
        fun viewpagerSelectedDone(data: CalendarListResponse.CalendarEntity, isFirst: Boolean = false)
    }

}