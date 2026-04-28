package com.sisyphe.culture.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CultureViewModel
import com.haibin.calendarview.Calendar
import com.sisyphe.culture.adapter.CalendarCultureListAdapter
import com.sisyphe.mobile.databinding.LibCaltureActivityCalendarCultureListBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.CityCultureActivityListRequest
import com.sisyphe.gaea.pojo.response.CityCultureActivityListResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.calendarCultureList, name = "日历文化活动列表")
@AndroidEntryPoint
class CalendarCultureListActivity : AppCompatActivity() {

    private lateinit var binding: LibCaltureActivityCalendarCultureListBinding

    private val cultureViewModel: CultureViewModel by viewModels()

    @Inject
    lateinit var mAdapter: CalendarCultureListAdapter

    @Autowired(name = CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY)
    @JvmField
    var cultureActivityCity: String? = "全国"

    private var pageIndex: Int = 0

    private var curCalendar: Calendar = Calendar()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        binding = LibCaltureActivityCalendarCultureListBinding.inflate(this.layoutInflater)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    private fun initView() {

        binding.libCultureActivityCalendarCultureListTitle.apply {
            setTitleContent(contentStr = "${cultureActivityCity?.replace("市", "")} ${java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1}月 文化活动", fontSize = 18f)
            setClickBlock {
                finish()
            }
        }
        binding.libCultureActivityCalendarCultureListRefreshView.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
        }
        mAdapter.clickBlock = {
            when (it["type"]) {
                CalendarCultureListAdapter.CALENDAR_MONTH_CHANGE -> {
                    binding.libCultureActivityCalendarCultureListTitle.apply {
                        setTitleContent("${cultureActivityCity?.replace("市", "")} ${it["month"]}月 文化活动")
                    }
                }

                CalendarCultureListAdapter.CALENDAR_SELECT_DAY -> {
                    if (curCalendar.year != it["year"] as Int || curCalendar.month != it["month"] as Int || curCalendar.day != it["day"] as Int) {
                        curCalendar.year = it["year"] as Int
                        curCalendar.month = it["month"] as Int
                        curCalendar.day = it["day"] as Int
                        getData(true)
                    }
                }

                CalendarCultureListAdapter.CALENDAR_REFRESH -> {
                    binding.libCultureActivityCalendarCultureListRefreshView.autoRefresh()
                }
            }
        }
        binding.libCultureActivityCalendarCultureListRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CalendarCultureListActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }

        initFailed()
    }

    private fun initData() {
        java.util.Calendar.getInstance().apply {
            curCalendar.year = get(java.util.Calendar.YEAR)
            curCalendar.month = get(java.util.Calendar.MONTH) + 1
            curCalendar.day = get(java.util.Calendar.DAY_OF_MONTH)
        }
        getData(true)
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage && mAdapter.mDates.size == 0) {
            cultureViewModel.getCultureActivityCalendar(
                if (cultureActivityCity == "全国") {
                    ""
                } else {
                    (cultureActivityCity ?: "").replace("市", "")
                }
            ).observe(this) {
                it.response?.let { response ->
                    mAdapter.insertDates(response.data)
                    getCultureList(isFirstPage)
                } ?: it.errorResponse?.let {
                    onFailed(FailedView.FAILED_FAIL)
                    mAdapter.updateData(null)
                    binding.libCultureActivityCalendarCultureListRefreshView.apply {
                        finishLoadMore()
                        finishRefresh()
                    }
                }
            }
        } else {
            getCultureList(isFirstPage)
        }
    }

    private var cultureListObserver: Observer<RemoteWrapResponse<CityCultureActivityListResponse>>? = null
    private var cultureListLiveData: MutableLiveData<RemoteWrapResponse<CityCultureActivityListResponse>>? = null

    private fun getCultureList(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        cultureListObserver?.let { cultureListLiveData?.removeObserver(it) }
        cultureListLiveData = cultureViewModel.getCityCultureActivityList(
            CityCultureActivityListRequest(
                cityName = if (cultureActivityCity == "全国") {
                    ""
                } else {
                    cultureActivityCity?.replace("市", "")
                },
                pageNum = pageIndex,
                activityTime = "${curCalendar.year}" +
                        "-${curCalendar.month.let { month -> if (month.toString().length == 1) "0$month" else month.toString() }}" +
                        "-${curCalendar.day.let { day -> if (day.toString().length == 1) "0$day" else day.toString() }} 00:00:00"
            )
        )
        cultureListObserver = getCityCultureListObserve()

        cultureListObserver?.let { cultureListLiveData?.observe(this, it) }
    }

    private fun getCityCultureListObserve(): Observer<RemoteWrapResponse<CityCultureActivityListResponse>> {
        return Observer {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.insertData(response.data.records)
                } else {
                    mAdapter.updateData(response.data.records)
                }
                onFailed(FailedView.FAILED_NORMAL)
                if (response.data.hasNextPage) {
                    binding.libCultureActivityCalendarCultureListRefreshView.setEnableLoadMore(true)
                } else {
                    if (response.data.size > 0) {
                        mAdapter.updateNoMore()
                    }
                    binding.libCultureActivityCalendarCultureListRefreshView.setEnableLoadMore(false)
                }
            } ?: it.errorResponse?.let {
                onFailed(FailedView.FAILED_FAIL)
            }
            binding.libCultureActivityCalendarCultureListRefreshView.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    private fun initFailed() {
        binding.libCultureActivityCalendarCultureListEmptyView.apply {
            setViewBackGround(Color.parseColor("#00000000"))
            setRefreshShow(true)
            setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    binding.libCultureActivityCalendarCultureListRefreshView.autoRefresh()
                }
            })
        }
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if ((binding.libCultureActivityCalendarCultureListRecyclerView.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libCultureActivityCalendarCultureListEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libCultureActivityCalendarCultureListEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libCultureActivityCalendarCultureListEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if ((binding.libCultureActivityCalendarCultureListRecyclerView.adapter?.itemCount ?: 0) <= 0) {
                binding.libCultureActivityCalendarCultureListEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}