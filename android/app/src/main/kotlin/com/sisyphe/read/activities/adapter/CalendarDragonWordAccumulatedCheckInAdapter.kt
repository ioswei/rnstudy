package com.sisyphe.read.activities.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementAccumulatedResponse
import com.sisyphe.read.activities.adapter.view.CalendarDragonAccumulatedCheckInView
import javax.inject.Inject

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarAccumulatedCheckInAdapter",
        imports = arrayOf("com.sisyphe.read.activities.adapter")
    ),
    level = DeprecationLevel.WARNING
)
class CalendarDragonWordAccumulatedCheckInAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    val arrayList = arrayListOf<CalendarDragonWordAchievementAccumulatedResponse.CalendarDragonWordAchievementAccumulatedEntity.AccumulatedLightingEntity>()

    private var id = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(CalendarDragonAccumulatedCheckInView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.WRAP_CONTENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        })
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.view.insert(id = this.id, accumulatedLightingEntity = bean)
        }
    }

    fun insert(id: Int, arrayList: List<CalendarDragonWordAchievementAccumulatedResponse.CalendarDragonWordAchievementAccumulatedEntity.AccumulatedLightingEntity>) {
        this.id = id
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class Holder(val view: CalendarDragonAccumulatedCheckInView) : ViewHolder(view)

}