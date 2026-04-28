package com.sisyphe.read.activities

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.CalendarEasterEggRecordRequest
import com.sisyphe.gaea.pojo.response.CalendarEasterEggRecordResponse
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.read.activities.adapter.CalendarEasterEggRecordAdapter
import com.sisyphe.mobile.databinding.LibReadActivityCalendarEasterEggRecordListBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.calendarEasterEggRecordListActivity, name = "阅历福利彩蛋领取记录列表页面")
class CalendarEasterEggRecordListActivity : AppCompatActivity() {

    private lateinit var binding: LibReadActivityCalendarEasterEggRecordListBinding

    @Inject
    lateinit var calendarEasterEggRecordAdapter: CalendarEasterEggRecordAdapter

    private var pageNum = 1

    private val readViewModel: ReadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityCalendarEasterEggRecordListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventBus.getDefault().register(this)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.WHITE)
        }

        with(binding.libReadActivityCalendarEasterEggRecordListRefreshView) {
            setOnRefreshListener {
                pageNum = 1
                requestCalendarEasterEggRecordList(isRefreshing = true)
            }
            setOnLoadMoreListener {
                requestCalendarEasterEggRecordList(isRefreshing = false)
            }
        }

        with(binding.libReadActivityCalendarEasterEggRecordListRecyclerView) {
            layoutManager = LinearLayoutManager(this@CalendarEasterEggRecordListActivity)
            adapter = calendarEasterEggRecordAdapter
        }

        binding.libReadActivityCalendarEasterEggRecordListNavBack.setOnClickListener { onBackPressed() }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestCalendarEasterEggRecordList(isRefreshing = true)
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is LoginResultEvent -> {
                if (event.resultCode == 0) {
                    requestCalendarEasterEggRecordList(isRefreshing = true)
                }
            }
        }
    }

    private fun requestCalendarEasterEggRecordList(isRefreshing: Boolean = false) {
        readViewModel.calendarEasterEggRecordList(CalendarEasterEggRecordRequest(pageNum = pageNum)).observe(this) { response ->
            response?.response?.let {
                val recordList = it.data.records
                val dstArrayList = repackage(recordList, isRefreshing)
                if (isRefreshing) {
                    binding.libReadActivityCalendarEasterEggRecordListRefreshView.finishRefresh()
                    calendarEasterEggRecordAdapter.insert(dstArrayList)

                    if (recordList.isNotEmpty()) {
                        binding.libReadActivityCalendarEasterEggRecordListEmptyView.visibility = View.GONE
                    } else {
                        binding.libReadActivityCalendarEasterEggRecordListEmptyView.visibility = View.VISIBLE
                    }
                } else {
                    binding.libReadActivityCalendarEasterEggRecordListRefreshView.finishLoadMore()
                    calendarEasterEggRecordAdapter.append(dstArrayList)
                }

                if (it.data.hasNextPage) {
                    pageNum++
                    binding.libReadActivityCalendarEasterEggRecordListRefreshView.setEnableLoadMore(true)
                } else {
                    binding.libReadActivityCalendarEasterEggRecordListRefreshView.setEnableLoadMore(false)
                }
            } ?: response?.errorResponse?.let {
                if (ErrorType.LOGIN_EXPIRE.code == it.errorType || ErrorType.AUTHORIZATION_INVALID.code == it.errorType) {
                    LoginJumpUtils.oneKeyLogin(this)
                }
                binding.libReadActivityCalendarEasterEggRecordListEmptyView.visibility = View.VISIBLE
            }
        }
    }

    private fun repackage(
        arrayList: List<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>,
        isRefreshing: Boolean = false
    ): List<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity> {
        val dstArrayList = arrayListOf<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>()
        arrayList.groupBy {
            try {
                it.receiveTime.split("-").let { src ->
                    "${src[0]}-${src[1]}"
                }
            } catch (e: Exception) {
                it.receiveTime
            }
        }.forEach { (date, arrayList) ->
            if (isRefreshing || !calendarEasterEggRecordAdapter.arrayList.any { it.receiveTitle == date }) {
                dstArrayList.add(CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity(receiveTitle = date))
            }
            arrayList.forEach {
                dstArrayList.add(it)
            }
        }
        return dstArrayList
    }
}