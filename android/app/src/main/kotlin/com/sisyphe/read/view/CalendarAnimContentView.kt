package com.sisyphe.read.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.event.OpenCalendarBoxEvent
import com.sisyphe.framework.event.SendCloseCalendarAnimEvent
import com.sisyphe.gaea.pojo.request.ClickReginRequest
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimContentViewBinding
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import com.sisyphe.read.utils.CalendarUtils
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import org.greenrobot.eventbus.EventBus


/**
 * 新版阅历内容view
 * 共计2个版本
 */
class CalendarAnimContentView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(),
    ViewModelAccessor by ViewModelInjector(context) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mBinding: LibReadViewCalendarAnimContentViewBinding =
        LibReadViewCalendarAnimContentViewBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * ui模式
     */
    private var mNormUi: Boolean = true

    /**
     * 数据返回的当天时间戳
     */
    private var mTodayTimestamp: Long = 0L

    init {
        mBinding.libReadViewCalendarAnimContentViewNorm.setClickPositionListener(object :
            ClickStorehouseListener {
            override fun clickPosition(position: Int) {
                requestCheckRegion(position)
            }

            override fun clickOpenBox() {
                setCloseAnim()
            }
        })
    }


    fun setData(
        normUi: Boolean = true,
        todayTimestamp: Long = 0L,
    ) {
        mNormUi = normUi
        mTodayTimestamp = todayTimestamp
        initView()
    }

    private fun initView() {
        mBinding.libReadViewCalendarAnimContentViewNorm.visibility = View.VISIBLE
        mBinding.libReadViewCalendarAnimContentViewNorm.setToDayTime(mTodayTimestamp)
    }

    /**
     * 是否显示明天再来
     */
    private fun isShowTomorrow(isTomorrow: Boolean) {
        if (isTomorrow) {
            mBinding.libReadViewCalendarAnimContentViewTomorrowParentNorm.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimContentViewTomorrowParentNorm.setOnClickListener {
            }
        } else {
            mBinding.libReadViewCalendarAnimContentViewTomorrowParentNorm.visibility = View.GONE
        }
    }


    /**
     * 数据更新
     */
    fun update(calendarEntity: CalendarListResponse.CalendarEntity?) {
        calendarEntity?.calendarDate?.let {
            //配置明天见已经对应ui
            if (it > mTodayTimestamp && mTodayTimestamp != 0L) {
                isShowTomorrow(true)
            } else {
                isShowTomorrow(false)
                mBinding.libReadViewCalendarAnimContentViewNorm.update(calendarEntity)
                //宝箱设置
                hasTreasureBox(it)
            }
        }
    }


    /**
     * 当前是否有宝箱
     */
    private fun hasTreasureBox(calendarDate: Long) {
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            if (!it.canApply) {
                return
            }
            try {
                val startTime = CalendarUtils.timeStringToLong(it.activityStartDate)
                val endTime = CalendarUtils.timeStringToLong(it.activityEndDate)
                val hasActivity = calendarDate in startTime..endTime && it.canApply
                mBinding.libReadViewCalendarAnimContentViewNorm.setHasActivity(hasActivity)
            } catch (e: Exception) {
                trojan.error(e.message.toString())
            }
        }
    }


    /**
     * 请求是否能够获取到福利
     */
    private fun requestCheckRegion(position: Int) {
        BufferingDialog.open(activity.supportFragmentManager)
        readViewModel.requestCheckRegion(ClickReginRequest(position))
            .observe(activity) { response ->
                BufferingDialog.close()
                response?.response?.let {
                    if (it.data.isShow) {
                        EventBus.getDefault().post(SendCloseCalendarAnimEvent())
                        EventBus.getDefault().post(OpenCalendarBoxEvent(true))
                        //显示宝箱
                        mBinding.libReadViewCalendarAnimContentViewNorm.openStorehouse(it.data.activityId)
                    }
                }
            }
    }


    private fun setCloseAnim() {
        EventBus.getDefault().post(SendCloseCalendarAnimEvent())
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            it.canApply = false
        }
    }


    /**
     * 选择当前view时回调
     */
    fun isShowCurrentAnim() {
        mBinding.libReadViewCalendarAnimContentViewNorm.isShowing()
    }

    fun currentPageChooseListener() {
        mBinding.libReadViewCalendarAnimContentViewNorm.cleanAllAnim()
    }

    interface ClickStorehouseListener {
        fun clickPosition(position: Int)
        fun clickOpenBox()
    }

}

