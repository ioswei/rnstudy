package com.sisyphe.read.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.read.view.CalendarAnimContentView

/**
 * CalendarAnimGestureAdapter 数据
 */
class CalendarAnimGestureAdapter(private val mContext: Context) :
    RecyclerView.Adapter<CalendarAnimGestureAdapter.MHolder>() {

    /**
     * ui类型
     */
    private var mIsNormUi: Boolean = true

    /**
     * 数据集合
     */
    private var mArrayLists: MutableList<CalendarListResponse.CalendarEntity> = mutableListOf()

    /**
     * 数据里面当天的信息，和自己查不来的当天信息不同，用来判断当前翻页是否已经在当天
     */
    private var mTodayCalendarTimestamp: Long = 0L

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MHolder {
        val calendarAnimContentView = CalendarAnimContentView(mContext)
        // 设置布局参数
        calendarAnimContentView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        return MHolder(calendarAnimContentView)
    }

    override fun onBindViewHolder(holder: MHolder, position: Int) {
        val calendarAnimContentView = holder.itemView as CalendarAnimContentView
        calendarAnimContentView.setData(mIsNormUi, mTodayCalendarTimestamp)
        calendarAnimContentView.update(mArrayLists[position])
        calendarAnimContentView.tag = "myView$position"
    }

    override fun getItemCount(): Int {
        return mArrayLists.size
    }


    class MHolder(itemView: CalendarAnimContentView) : RecyclerView.ViewHolder(itemView)


    fun setIsNormUi(isNormUi: Boolean) {
        mIsNormUi = isNormUi
        notifyDataSetChanged()
    }


    /**
     * 新增数据
     */
    fun append(dataList: MutableList<CalendarListResponse.CalendarEntity>) {
        val newData: MutableList<CalendarListResponse.CalendarEntity> = mutableListOf()
        newData.addAll(mArrayLists)
        dataList.forEachIndexed { _, galleryEntity ->
            run {
                val targetCalendar = newData.find { it.id == galleryEntity.id }
                if (null == targetCalendar) {
                    newData.add(galleryEntity)
                } else {
                    val position = newData.indexOf(targetCalendar)
                    newData.remove(targetCalendar)
                    newData.add(position, targetCalendar)
                }
            }
        }
        val sortedByData = newData.sortedBy {
            it.calendarDate
        }
        mArrayLists.clear()
        mArrayLists.addAll(sortedByData)
        notifyDataSetChanged()
    }


    /**
     * 获取某个时间值在list中的位置
     */
    fun getPositionForCalendar(calendarDate: Long): Int {
        return mArrayLists.indexOfFirst {
            it.calendarDate == calendarDate
        }
    }


    /**
     * 重置数据
     */
    fun reseatData(dataList: MutableList<CalendarListResponse.CalendarEntity>) {
        mArrayLists.clear()
        mArrayLists.addAll(dataList)
        notifyDataSetChanged()
    }

    fun setTodayCalendar(todayPosition: Int) {
        if (todayPosition != -1) {
            mTodayCalendarTimestamp = mArrayLists[todayPosition].calendarDate
        }
    }

    fun getTodayCalendar(): Long {
        return mTodayCalendarTimestamp
    }


    /**
     * 是否已经完全获取下一页数据
     */
    fun hasGetAllNextData(): Boolean {
        if (mTodayCalendarTimestamp == 0L) {
            return false
        }
        val data = mArrayLists.find {
            it.calendarDate == mTodayCalendarTimestamp
        }
        return data != null
    }


    fun getArrayList(): MutableList<CalendarListResponse.CalendarEntity> {
        return mArrayLists
    }


    /**
     * 对外暴露方法，清理阅历反馈
     */
    fun cleanFeedBack(position: Int) {
        if (position >= mArrayLists.size) {
            return
        }
        mArrayLists[position].hasShowFeedback = false
        notifyItemChanged(position)
    }

}