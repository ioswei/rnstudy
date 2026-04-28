package com.sisyphe.read.activities.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementContinuousResponse
import com.sisyphe.read.activities.adapter.view.CalendarDragonContinuousCheckInNormalView
import com.sisyphe.read.activities.adapter.view.CalendarDragonContinuousCheckInSpecialView
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarContinuousCheckInAdapter",
        imports = arrayOf("com.sisyphe.read.activities.adapter")
    ),
    level = DeprecationLevel.WARNING
)
class CalendarDragonWordContinuousCheckInAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson>()

    private val itemWidth = (screenWidth - (4 * 6 + 10 * 2 + 12 * 2).roundPx()) / 7

    private var id = 0

    private companion object {
        const val ITEM_NORMAL = 0
        const val ITEM_SPECIAL = 1
        const val ITEM_DEFAULT = 2
    }

    override fun getItemViewType(position: Int): Int {
        val bean = arrayList[position]
        return when (bean.isSpecialNodes) {
            0 -> ITEM_NORMAL
            1 -> ITEM_SPECIAL
            else -> ITEM_DEFAULT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_NORMAL -> {
                NormalHolder(CalendarDragonContinuousCheckInNormalView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(itemWidth, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            ITEM_SPECIAL -> {
                SpecialHolder(CalendarDragonContinuousCheckInSpecialView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(itemWidth, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            else -> {
                DefaultHolder(View(parent.context))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is NormalHolder -> {
                holder.view.insert(bean)
            }

            is SpecialHolder -> {
                holder.view.insert(id = this.id, checkCycleJson = bean)
            }

            is DefaultHolder -> {
                holder.view.visibility = View.GONE
            }
        }
    }

    fun insert(id: Int, arrayList: List<CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson>) {
        this.id = id
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun update(arrayList: List<CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    /**
     * 普通未点亮
     */
    inner class NormalHolder(val view: CalendarDragonContinuousCheckInNormalView) : ViewHolder(view)

    /**
     * 特殊未点亮
     */
    inner class SpecialHolder(val view: CalendarDragonContinuousCheckInSpecialView) : ViewHolder(view)

    inner class DefaultHolder(val view: View) : ViewHolder(view)
}