package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.FootprintViewModel
import com.haibin.calendarview.CalendarView

import com.sisyphe.framework.append
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.pojo.market.FootprintRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.FootprintListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityMyFootprintBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.judgeIsThisMonth
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.properties.Delegates

@Route(path = Router.ActivityScope.myFootprintActivity, name = "浏览历史")
@AndroidEntryPoint
class MyFootprintActivity : AppCompatActivity() {

    private lateinit var binding: LibMarketActivityMyFootprintBinding

    private val footprintViewMode: FootprintViewModel by viewModels()

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

    private var pageNum: Int = 1

    private var createTime: String = ""

    private var todayTimestamp = 0L

    private var selectCalendar: com.haibin.calendarview.Calendar? by Delegates.observable(null) { _, _, new ->
        new?.let {
            createTime = String.format("%s-%s-%s", it.year.append(), it.month.append(), it.day.append())
        }
    }

    private val timeList = arrayListOf<String>()

    /**
     * 用于判断是否由用户主动切换了日期
     */
    private var isUserSwitchDate = false

    @Inject
    lateinit var footprintListAdapter: FootprintListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityMyFootprintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)

        binding.libMarketActivityMyFootprintNavBack.setOnClickListener { onBackPressed() }

        setFootprintCount()

        with(binding.libMarketActivityMyFootprintRecyclerView) {
            layoutManager = GridLayoutManager(this@MyFootprintActivity, 3)
            adapter = footprintListAdapter
            footprintListAdapter.sourceName = "我的足迹页"
        }

        with(binding.libMarketActivityMyFootprintRefreshView) {
            setOnRefreshListener {
                isUserSwitchDate = false
                setCalendarToToday()
                requestFirstPage()
            }
            setOnLoadMoreListener {
                requestNextPage()
            }
        }

        initCalendar()

        calendarListen()

        with(binding.libMarketActivityMyFootprintFoldButton) {
            setColorFilter(Color.parseColor("#999999"))
            setOnClickListener {
                if (binding.libMarketActivityMyFootprintCalendarLayout.isExpand) {
                    binding.libMarketActivityMyFootprintCalendarLayout.shrink()
                    binding.libMarketActivityMyFootprintYearIndicator.visibility = View.GONE

                    showIndicatorOnShrink()
                } else {
                    binding.libMarketActivityMyFootprintCalendarLayout.expand()
                    binding.libMarketActivityMyFootprintYearIndicator.visibility = View.VISIBLE

                    showIndicatorOnExpand()
                }
            }
        }


    }

    private fun Long.initCalendarToToday() {
        binding.libMarketActivityMyFootprintCalendarDate.text = String.format("%s", SimpleDateFormat("yyyy年M月", Locale.CHINA).format(this))

        val year = SimpleDateFormat("yyyy", Locale.CHINA).format(this)
        val month = SimpleDateFormat("M", Locale.CHINA).format(this)
        val day = SimpleDateFormat("d", Locale.CHINA).format(this)
        val calc: Calendar = Calendar.getInstance()
        calc.time = Date()
        calc.add(Calendar.DATE, -30)
        val minYear = calc.get(Calendar.YEAR)
        val minMonth = calc.get(Calendar.MONTH) + 1
        val minDay = calc.get(Calendar.DAY_OF_MONTH)
        with(binding.libMarketActivityMyFootprintCalendarView) {
            val yearInt = year.toInt()
            val monthInt = month.toInt()
            val dayInt = day.toInt()
            setRange(minYear, minMonth, minDay, yearInt, monthInt, dayInt)
            scrollToCalendar(yearInt, monthInt, dayInt)
        }
    }

    /**
     * 偷个懒 ^v^ 反射调用 CalendarView 内部 isInRange 方法判断点击的 Calendar 是否在设定的范围内
     */
    private fun isInRange(calendar: com.haibin.calendarview.Calendar?): Boolean {
        return if (null != calendar) {
            val clazz = binding.libMarketActivityMyFootprintCalendarView.javaClass
            val method = clazz.getDeclaredMethod("isInRange", com.haibin.calendarview.Calendar::class.java).apply {
                isAccessible = true
            }
            val isInRange = method.invoke(binding.libMarketActivityMyFootprintCalendarView, calendar)
            isInRange as Boolean
        } else {
            false
        }
    }

    private fun setCalendarToToday() {
        createTime = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(todayTimestamp)

        requestFootprintOverview {
            todayTimestamp.initCalendarToToday()
        }
    }

    /**
     * 显示日历展开效果
     */
    private fun initCalendar() {
        binding.libMarketActivityMyFootprintYearIndicator.visibility = View.GONE
        showIndicatorOnShrink()
    }

    private fun showIndicatorOnShrink() {
        with(binding.libMarketActivityMyFootprintFoldButton) {
            setImageResource(R.drawable.lib_market_ic_activity_my_footprint_calendar_indicator_downward)

            layoutParams = ConstraintLayout.LayoutParams(32.roundPx(), 32.roundPx()).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                setMargins(0, 134.roundPx(), 16.roundPx(), 0)
            }
        }

        with(binding.libMarketActivityMyFootprintEmptyView) {
            layoutParams = ConstraintLayout.LayoutParams(0, 0).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                setMargins(0, 150.roundPx(), 0, 0)
            }
        }
    }

    private fun showIndicatorOnExpand() {
        with(binding.libMarketActivityMyFootprintFoldButton) {
            setImageResource(R.drawable.lib_market_ic_activity_my_footprint_calendar_indicator_upward)

            layoutParams = ConstraintLayout.LayoutParams(32.roundPx(), 32.roundPx()).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                setMargins(0, 326.roundPx(), 16.roundPx(), 0)
            }
        }

        with(binding.libMarketActivityMyFootprintEmptyView) {
            layoutParams = ConstraintLayout.LayoutParams(0, 0).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                setMargins(0, 342.roundPx(), 0, 0)
            }
        }
    }

    private val sdf by lazy { SimpleDateFormat("yyyyMMdd", Locale.CHINA) }

    /**
     * 日历监听
     */
    private fun calendarListen() {
        binding.libMarketActivityMyFootprintCalendarLeftButton.setOnClickListener {
            binding.libMarketActivityMyFootprintCalendarView.scrollToPre(true)
        }
        binding.libMarketActivityMyFootprintCalendarRightButton.setOnClickListener {
            binding.libMarketActivityMyFootprintCalendarView.scrollToNext(true)
        }

        with(binding.libMarketActivityMyFootprintCalendarView) {
            setOnCalendarSelectListener(object : CalendarView.OnCalendarSelectListener {
                override fun onCalendarOutOfRange(calendar: com.haibin.calendarview.Calendar?) {
                }

                override fun onCalendarSelect(calendar: com.haibin.calendarview.Calendar?, isClick: Boolean) {
                    isUserSwitchDate = isClick
                    this@MyFootprintActivity.selectCalendar = calendar
                    if (isClick) {
                        requestFirstPage()
                    }
                }
            })

            setOnCalendarInterceptListener(object : CalendarView.OnCalendarInterceptListener {
                override fun onCalendarIntercept(calendar: com.haibin.calendarview.Calendar?): Boolean {
                    return if (timeList.isNotEmpty()) {
                        if (sdf.format(todayTimestamp) == calendar?.toString()) {
                            false
                        } else {
                            !timeList.any { it == String.format("%s-%s-%s", calendar?.year?.append(), calendar?.month?.append(), calendar?.day?.append()) }
                        }
                    } else {
                        sdf.format(todayTimestamp) != calendar?.toString()
                    }
                }

                override fun onCalendarInterceptClick(calendar: com.haibin.calendarview.Calendar?, isClick: Boolean) {
                    if (isClick) {
                        if (isInRange(calendar)) {
                            toast("这一天没有足迹哦")
                        } else {
                            toast("仅展示近30天的足迹哦")
                        }
                    }
                }
            })

            setOnMonthChangeListener { year, month ->
                binding.libMarketActivityMyFootprintCalendarDate.text = String.format(Locale.CHINA, "%d年%d月", year, month)

                if (todayTimestamp.judgeIsThisMonth(year, month)) {
                    binding.libMarketActivityMyFootprintCalendarLeftButton.setColorFilter(Color.BLACK)
                    binding.libMarketActivityMyFootprintCalendarRightButton.setColorFilter(Color.parseColor("#CDCDCD"))
                } else {
                    binding.libMarketActivityMyFootprintCalendarLeftButton.setColorFilter(Color.parseColor("#CDCDCD"))
                    binding.libMarketActivityMyFootprintCalendarRightButton.setColorFilter(Color.BLACK)
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        focusCardViewViewModel.getSystemTime().observe(this) {
            it.response?.data?.apply {
                todayTimestamp = this
                setCalendarToToday()
                requestFirstPage()
            }
        }
    }


    /**
     * 请求30天内全部足迹
     */
    private fun requestFootprintOverview(block: () -> Unit) {
        footprintViewMode.getFootprintOverview().observe(this) {
            val response = it.response
            if (null != response) {
                timeList.apply {
                    clear()
                    addAll(response.data.timeList)
                }
                if (timeList.isNotEmpty()) {
                    setFootprintCount(response.data.totalNumber)
                } else {
                    setFootprintCount()
                }

                val map = mutableMapOf<String, com.haibin.calendarview.Calendar>()
                timeList.forEach { time ->
                    val timeList = time.split("-")
                    map["${timeList[0]}${timeList[1]}${timeList[2]}"] = com.haibin.calendarview.Calendar().apply {
                        year = timeList[0].toInt()
                        month = timeList[1].toInt()
                        day = timeList[2].toInt()
                        schemeColor = Color.parseColor("#C1C1C1")
                        scheme = ""
                    }
                }

                binding.libMarketActivityMyFootprintCalendarView.setSchemeDate(map)
            } else {
                toast(it.errorResponse?.errorMessage)
            }
            block()
        }
    }

    private fun setFootprintCount(footprintCount: Int = 0) {
        if (0 == footprintCount) {
            binding.libMarketActivityMyFootprintEmptyView.visibility = View.VISIBLE
            binding.libMarketActivityMyFootprintTitle.text = String.format("浏览历史（%d）", footprintCount)
        } else {
            binding.libMarketActivityMyFootprintEmptyView.visibility = View.GONE
            binding.libMarketActivityMyFootprintTitle.text = String.format("浏览历史（%d）", footprintCount)
        }
    }

    /**
     * 请求第一页
     */
    private fun requestFirstPage() {
        pageNum = 1
        val footprintRequest = if (isUserSwitchDate) {
            FootprintRequest(createTime = createTime, pageNum = pageNum)
        } else {
            FootprintRequest(createTime = null, pageNum = pageNum)
        }
        footprintViewMode.getMyFootprintList(footprintRequest).observe(this) {
            binding.libMarketActivityMyFootprintRefreshView.finishRefresh()
            val response = it.response
            if (null != response) {
                val isLastPage = if (response.data.hasNextPage) {
                    pageNum++
                    binding.libMarketActivityMyFootprintRefreshView.setEnableLoadMore(true)
                    false
                } else {
                    binding.libMarketActivityMyFootprintRefreshView.setEnableLoadMore(false)
                    true
                }

                val arrayList = response.data.records
                if (arrayList.isNotEmpty()) {
                    footprintListAdapter.insert(arrayList = arrayList, clearOld = true, isLastPage = isLastPage)
                }
            }
        }
    }

    /**
     * 请求下一页
     */
    private fun requestNextPage() {
        val footprintRequest = if (isUserSwitchDate) {
            FootprintRequest(createTime = createTime, pageNum = pageNum)
        } else {
            FootprintRequest(createTime = null, pageNum = pageNum)
        }
        footprintViewMode.getMyFootprintList(footprintRequest).observe(this) {
            binding.libMarketActivityMyFootprintRefreshView.finishLoadMore()
            val response = it.response
            if (null != response) {
                val isLastPage = if (response.data.hasNextPage) {
                    pageNum++
                    binding.libMarketActivityMyFootprintRefreshView.setEnableLoadMore(true)
                    false
                } else {
                    binding.libMarketActivityMyFootprintRefreshView.setEnableLoadMore(false)
                    true
                }

                val arrayList = response.data.records
                if (arrayList.isNotEmpty()) {
                    footprintListAdapter.insert(arrayList = arrayList, isLastPage = isLastPage)
                }
            }
        }
    }
}