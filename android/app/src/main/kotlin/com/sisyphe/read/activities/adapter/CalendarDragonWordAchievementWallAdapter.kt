package com.sisyphe.read.activities.adapter

import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementWallResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadAdapterCalendarDragonWordAchievementWallBinding
import javax.inject.Inject

class CalendarDragonWordAchievementWallAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<AchievementWallEntity>()

    private var onItemClickListener: (AchievementWallEntity, targetView: View) -> Unit = { _, _ -> }

    fun setOnItemClickListener(onItemClickListener: (AchievementWallEntity, targetView: View) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    companion object {
        const val ITEM_ACHIEVEMENT_TITLE = 0
        const val ITEM_ACHIEVEMENT_COIN = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].achievementType) {
            AchievementWallEntity.AchievementType.ACHIEVEMENT_TITLE -> ITEM_ACHIEVEMENT_TITLE
            AchievementWallEntity.AchievementType.ACHIEVEMENT_COIN -> ITEM_ACHIEVEMENT_COIN
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_ACHIEVEMENT_TITLE -> AchievementTitleHolder(TextView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.WRAP_CONTENT, RecyclerView.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, 0)
                }
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTextColor(Color.parseColor("#333333"))
                maxLines = 1
                setSingleLine()
            })

            ITEM_ACHIEVEMENT_COIN -> AchievementCoinHolder(LibReadAdapterCalendarDragonWordAchievementWallBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            else -> DefaultHolder(View(parent.context))
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is AchievementTitleHolder -> {
                val bean = arrayList[position]
                holder.view.text = String.format("%s", bean.title)
            }

            is AchievementCoinHolder -> {
                val bean = arrayList[position]

                holder.binding.libReadAdapterCalendarDragonWordAchievementWallCoin.loadSrcImage(
                    url = bean.calendarDragonWordAchievementWallEntity?.shengxiaoUrl ?: "",
                    errorResource = R.mipmap.lib_read_store_book_pld
                )

                holder.binding.libReadAdapterCalendarDragonWordAchievementWallDate.text = String.format("%s", bean.calendarDragonWordAchievementWallEntity?.litUpTime)

                holder.binding.root.setOnClickListener {
                    onItemClickListener(bean, holder.binding.root)
                }
            }

            is DefaultHolder -> {
                holder.view.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: List<AchievementWallEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class AchievementTitleHolder(val view: TextView) : ViewHolder(view)

    inner class AchievementCoinHolder(val binding: LibReadAdapterCalendarDragonWordAchievementWallBinding) : ViewHolder(binding.root)

    inner class DefaultHolder(val view: View) : ViewHolder(view)

    data class AchievementWallEntity(
        var achievementType: AchievementType,
        var title: String,
        var calendarDragonWordAchievementWallEntity: CalendarDragonWordAchievementWallResponse.CalendarDragonWordAchievementWallEntity? = null
    ) {

        enum class AchievementType {
            ACHIEVEMENT_TITLE,
            ACHIEVEMENT_COIN
        }
    }
}