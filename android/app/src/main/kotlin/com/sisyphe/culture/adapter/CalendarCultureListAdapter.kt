package com.sisyphe.culture.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.CalendarView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoMoreDataBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.mobile.databinding.LibCultureAdapterCalendarCultureListCalendarBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterCalendarCultureListFailedBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterCalenderCultureListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.convertToWeek
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject


class CalendarCultureListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val contentItems = mutableListOf<CultureActivityEntity>()
    private var headItem: String = "ITEM_HEAD"
    private var failedItem: String = "ITEM_FAILED"
    private var noMoreItem: String? = null
    private val items = mutableListOf<Any>()
    val mDates = mutableListOf<String>()

    var clickBlock: ((MutableMap<String, Any>) -> Unit)? = null

    private var selectCalendar: Calendar? = null

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) {
            if (items[position] == "ITEM_HEAD") {
                ITEM_HEAD
            } else if (items[position] == "ITEM_FAILED") {
                ITEM_FAILED
            } else {
                ITEM_NO_MORE
            }
        } else {
            ITEM_CONTENT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_HEAD -> {
                HeadViewHolder(
                    LibCultureAdapterCalendarCultureListCalendarBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_FAILED -> {
                FailedViewHolder(
                    LibCultureAdapterCalendarCultureListFailedBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_CONTENT -> {
                ContentViewHolder(
                    LibCultureAdapterCalenderCultureListBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                NoMore(LibFrameworkAdapterNoMoreDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeadViewHolder -> {
                holder.binding.libCultureAdapterCalendarCultureListCalendarView.apply {
                    val schemeDates = mutableMapOf<String, Calendar>()
                    mDates.forEach { mDate ->
                        val mYMD = mDate.split("-")
                        if (mYMD.size == 3) {
                            schemeDates[getSchemeCalendar(mYMD[0].toInt(), mYMD[1].toInt(), mYMD[2].toInt()).toString()] =
                                getSchemeCalendar(mYMD[0].toInt(), mYMD[1].toInt(), mYMD[2].toInt())
                        }
                    }
                    setSchemeDate(schemeDates)
                    setOnMonthChangeListener { year, month ->
                        clickBlock?.invoke(mutableMapOf("type" to CALENDAR_MONTH_CHANGE, "year" to year, "month" to month))
                    }
                    setOnCalendarSelectListener(object : CalendarView.OnCalendarSelectListener {
                        override fun onCalendarOutOfRange(calendar: Calendar?) {
                        }

                        override fun onCalendarSelect(calendar: Calendar?, isClick: Boolean) {
                            if (isClick) {
                                clickBlock?.invoke(
                                    mutableMapOf(
                                        "type" to CALENDAR_SELECT_DAY,
                                        "year" to (calendar?.year ?: 0),
                                        "month" to (calendar?.month ?: 0),
                                        "day" to (calendar?.day ?: 0)
                                    )
                                )
                                selectCalendar = calendar
                            }
                        }
                    })
                    selectCalendar?.let { setSelectCalendarRange(it, it) }
                }
            }

            is ContentViewHolder -> {
                val item = items[position] as CultureActivityEntity
                val areaStr = item.areaCity.replace("市", "").let {
                    if (it.length > 4) {
                        "${it.substring(0, 3)}..."
                    } else {
                        it
                    }
                }

                ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_book_corner, null)?.let {
                    holder.binding.libCultureAdapterCalendarCultureListCover.loadSrcImage(
                        url = item.placardImg ?: "",
                        placeDrawable = it,
                        errorDrawable = it
                    )
                }

                holder.binding.libCultureAdapterCalendarCultureListTitle.text = item.activityName ?: ""
//                holder.binding.libCultureAdapterCalendarCultureListTitle.text = getSpannableString(
//                    areaStr,
//                    holder.binding.libCultureAdapterCalendarCultureListTitle,
//                    item.activityName ?: ""
//                )
//                holder.binding.libCultureAdapterCalendarCultureListType.apply {
//                    text = when (item.typeAttr) {
//                        "1" -> "签售见面会"
//                        "2" -> "分享交流会"
//                        "3" -> "体验互动会"
//                        "4" -> "书友体验会"
//                        "5" -> "产品发布会"
//                        else -> ""
//                    }
//                }
                holder.binding.libCultureAdapterCalendarCultureListTime.apply {
                    text = String.format(
                        "%s %s %s - %s",
                        item.activityStartTime?.convert("yyyy.MM.dd"),
                        item.activityStartTime?.convertToTimestamp()?.convertToWeek(),
                        item.activityStartTime?.convert("HH:mm"),
                        item.activityEndTime?.convert("HH:mm")
                    )
                }
                holder.binding.libCultureAdapterCalendarCultureListAddress.text = item.addressDetail
                holder.binding.libCultureAdapterCalendarCultureListArea.apply {
                    visibility = if (areaStr.length > 1) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    text = areaStr
                }
                holder.itemView.setRepeatClickListener {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.cultureDetail)
                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                        .navigation()
                }

                if (item.statusTag.isNotEmpty()) {
                    holder.binding.libCultureAdapterCalenderCultureListTag.visibility = View.VISIBLE
                } else {
                    holder.binding.libCultureAdapterCalenderCultureListTag.visibility = View.GONE
                }
                if ("3" == item.activityStatus) {
                    holder.binding.libCultureAdapterCalenderCultureListTag.setBackgroundResource(com.sisyphe.mobile.R.drawable.lib_culture_ic_adapter_status_bg_disable)
                    holder.binding.libCultureAdapterCalenderCultureListTag.setTextColor(Color.parseColor("#D7A462"))
                } else {
                    holder.binding.libCultureAdapterCalenderCultureListTag.setBackgroundResource(com.sisyphe.mobile.R.drawable.lib_culture_ic_adapter_status_bg)
                    holder.binding.libCultureAdapterCalenderCultureListTag.setTextColor(Color.parseColor("#046626"))
                }
                holder.binding.libCultureAdapterCalenderCultureListTag.text = item.statusTag

//                if (position == (items.size - 2) && getItemViewType(position + 1) == ITEM_NO_MORE) {
//                    holder.binding.libCultureAdapterCalendarCultureListLine.visibility = View.GONE
//                } else {
//                    holder.binding.libCultureAdapterCalendarCultureListLine.visibility = View.VISIBLE
//                }
            }

            is FailedViewHolder -> {
                if (context.networkAvailable()) {
                    holder.binding.libCultureAdapterCalendarCultureListFailed.apply {
                        setViewBackGround(Color.parseColor("#00000000"))
                        setFailedDataTips("当日暂无文化活动")
                        setFailedType(FailedView.V2_NO_DATA)
                    }
                } else {
                    holder.binding.libCultureAdapterCalendarCultureListFailed.apply {
                        setViewBackGround(Color.parseColor("#00000000"))
                        setRefreshShow(true)
                        setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                            override fun onRefresh() {
                                clickBlock?.invoke(mutableMapOf("type" to CALENDAR_REFRESH))
                            }
                        })
                        setFailedType(FailedView.V2_NET_FAIL)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            add(headItem)
            if (contentItems.size > 0) {
                addAll(contentItems)
                noMoreItem?.let {
                    add(it)
                }
            } else {
                add(failedItem)
            }
        }
        return items.size
    }

    private inner class HeadViewHolder(val binding: LibCultureAdapterCalendarCultureListCalendarBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.libCultureAdapterCalendarCultureListCalendarView.apply {
                setRange(
                    curYear,
                    curMonth,
                    curDay,
                    if (curMonth + 3 > 12) curYear + 1 else curYear,
                    if (curMonth + 3 > 12) curMonth + 3 - 12 else curMonth + 3,
                    -1
                )
            }
        }
    }

    private inner class ContentViewHolder(val binding: LibCultureAdapterCalenderCultureListBinding) :
        RecyclerView.ViewHolder(binding.root)

    private inner class FailedViewHolder(val binding: LibCultureAdapterCalendarCultureListFailedBinding) :
        RecyclerView.ViewHolder(binding.root)

    private inner class NoMore(binding: LibFrameworkAdapterNoMoreDataBinding) : RecyclerView.ViewHolder(binding.root)

    fun insertData(data: MutableList<CultureActivityEntity>?) {
        contentItems.apply {
            clear()
            data?.let { addAll(it) }
        }
        noMoreItem = null

        notifyDataSetChanged()
    }

    fun updateData(data: MutableList<CultureActivityEntity>?) {
        contentItems.apply {
            data?.let { addAll(it) }
        }

        notifyDataSetChanged()
    }

    fun insertDates(dates: MutableList<String>?) {
        mDates.apply {
            clear()
            dates?.let {
                addAll(it)
            }
        }

        notifyItemChanged(0)
    }

    fun updateNoMore() {
        noMoreItem = "NO_MORE"
    }

    private fun getSchemeCalendar(year: Int, month: Int, day: Int): Calendar {
        val calendar = Calendar()
        calendar.year = year
        calendar.month = month
        calendar.day = day
        calendar.schemeColor = Color.parseColor("#FFC1C1C1") //如果单独标记颜色、则会使用这个颜色
        calendar.scheme = "20"
        return calendar
    }

//    /**
//     * 首行缩进的SpannableString
//     *
//     * @param label 标签信息
//     * @param labelView 标签View
//     * @param description 描述信息
//     */
//    private fun getSpannableString(label: String, labelView: TextView, description: String): SpannableString {
//        val spannableString = SpannableString(description)
//        val marginSpanSize = (labelView.computeTextLen(label) + 30f.roundPx()).let {
//            if (it > 60f.roundPx()) {
//                it.toInt()
//            } else {
//                60f.roundPx()
//            }
//        } //文字宽度+ 背景padding4dp+间隔2dp
//        val leadingMarginSpan: LeadingMarginSpan = LeadingMarginSpan.Standard(marginSpanSize, 0) //仅首行缩进
//        spannableString.setSpan(leadingMarginSpan, 0, description.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
//        return spannableString
//    }

    companion object {
        const val ITEM_HEAD = 0
        const val ITEM_CONTENT = 1
        const val ITEM_FAILED = 2
        const val ITEM_NO_MORE = -1

        /**
         * 月份改变
         */
        const val CALENDAR_MONTH_CHANGE = 0

        /**
         * 选择日期
         */
        const val CALENDAR_SELECT_DAY = 1

        /**
         * 刷新数据
         */
        const val CALENDAR_REFRESH = 2
    }
}