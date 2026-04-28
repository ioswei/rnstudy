package com.sisyphe.read.activities.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.CalendarEasterEggRecordResponse
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadAdapterCalendarEasterEggRecordDateBinding
import com.sisyphe.mobile.databinding.LibReadAdapterCalendarEasterEggRecordNormalBinding
import com.sisyphe.toolkit.Router
import javax.inject.Inject

class CalendarEasterEggRecordAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    val arrayList = arrayListOf<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>()

    private companion object {
        const val ITEM_DATE = 0
        const val ITEM_NORMAL = 1
        const val ITEM_DEFAULT = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].receiveType) {
            "DIVISION" -> ITEM_DATE
            "1", "2", "3" -> ITEM_NORMAL
            else -> ITEM_DEFAULT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_DATE -> DateHolder(LibReadAdapterCalendarEasterEggRecordDateBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            ITEM_NORMAL -> NormalHolder(LibReadAdapterCalendarEasterEggRecordNormalBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            else -> DefaultHolder(View(parent.context))
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is DateHolder -> {
                if (0 == position) {
                    holder.binding.libReadAdapterCalendarEasterEggRecordDateDivision.visibility = View.INVISIBLE
                } else {
                    holder.binding.libReadAdapterCalendarEasterEggRecordDateDivision.visibility = View.VISIBLE
                }

                val dstDate = try {
                    val strArr = bean.receiveTitle.split("-")
                    "${strArr[0]}年${strArr[1]}月"
                } catch (e: Exception) {
                    bean.receiveTitle
                }
                holder.binding.libReadAdapterCalendarEasterEggRecordDateTitle.text = String.format("%s", dstDate)
            }

            is NormalHolder -> {
                if (itemCount - 1 == position) {
                    holder.binding.libReadAdapterCalendarEasterEggRecordNormalDivision.visibility = View.INVISIBLE
                } else {
                    holder.binding.libReadAdapterCalendarEasterEggRecordNormalDivision.visibility = View.VISIBLE
                }
                when (bean.receiveType) {
                    "1" -> {
                        holder.binding.root.visibility = View.VISIBLE
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalIcon.setImageResource(R.mipmap.lib_read_ic_easter_egg_integral_bg)

                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalTitle.text = String.format("%s", bean.receiveTitle)
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalReceiveTime.text = String.format("领取时间：%s", bean.receiveTime)

                        holder.binding.root.setRepeatClickListener {
                            ARouter.getInstance().build(Router.ActivityScope.vipIntegralList)
                                .navigation()
                        }
                    }

                    "2" -> {
                        holder.binding.root.visibility = View.VISIBLE
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalIcon.setImageResource(R.mipmap.lib_read_ic_easter_egg_coupon_bg)

                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalTitle.text = String.format("%s", bean.receiveTitle)
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalReceiveTime.text = String.format("领取时间：%s", bean.receiveTime)

                        holder.binding.root.setRepeatClickListener {
                            ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                                .navigation()
                        }
                    }

                    "3" -> {
                        holder.binding.root.visibility = View.VISIBLE
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalIcon.loadSrcImage(
                            url = bean.imgUrl,
                            errorResource = R.drawable.lib_read_ic_easter_egg_custom_bg
                        )

                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalTitle.text = String.format("%s", bean.receiveTitle)
                        holder.binding.libReadAdapterCalendarEasterEggRecordNormalReceiveTime.text = String.format("领取时间：%s", bean.receiveTime)

                        holder.binding.root.setRepeatClickListener {
                            jumpNewAction(
                                linkType = bean.linkType,
                                skipValue = bean.skipValue,
                                subSkipValue = bean.subSkipValue,
                                subSkipType = bean.subSkipType,
                                skipName = bean.skipName,
                                sourceName = ""
                            )
                        }
                    }

                    else -> {
                        holder.binding.root.visibility = View.GONE
                    }
                }
            }

            is DefaultHolder -> {
                holder.view.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: List<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: List<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>) {
        this.arrayList.apply {
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class DateHolder(val binding: LibReadAdapterCalendarEasterEggRecordDateBinding) : ViewHolder(binding.root)

    inner class NormalHolder(val binding: LibReadAdapterCalendarEasterEggRecordNormalBinding) : ViewHolder(binding.root)

    inner class DefaultHolder(val view: View) : ViewHolder(view)
}