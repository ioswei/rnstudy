package com.sisyphe.read.activities.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.read.activities.view.CalendarCouponView
import com.sisyphe.read.activities.view.CalendarCustomView
import com.sisyphe.read.activities.view.CalendarDragonIntegralView
import com.sisyphe.read.activities.view.CalendarNormalIntegralView
import com.sisyphe.read.activities.view.CalendarWelfarePackageView
import javax.inject.Inject

class CalendarEasterEggAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<CalendarEasterEggAdapterEntity>()

    private companion object {
        const val ITEM_WELFARE_PACKAGE = 0
        const val ITEM_COUPON = 1
        const val ITEM_NORMAL_INTEGRAL = 2
        const val ITEM_DRAGON_INTEGRAL = 3
        const val ITEM_CUSTOM = 4
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].calendarEasterEggAdapterType) {
            CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.WELFARE_PACKAGE -> {
                ITEM_WELFARE_PACKAGE
            }

            CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.COUPON -> {
                ITEM_COUPON
            }

            CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.NORMAL_INTEGRAL -> {
                ITEM_NORMAL_INTEGRAL
            }

            CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.DRAGON_INTEGRAL -> {
                ITEM_DRAGON_INTEGRAL
            }

            CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.CUSTOM -> {
                ITEM_CUSTOM
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_WELFARE_PACKAGE -> {
                WelfarePackageViewHolder(CalendarWelfarePackageView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            ITEM_COUPON -> {
                CouponViewHolder(CalendarCouponView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            ITEM_NORMAL_INTEGRAL -> {
                NormalIntegralViewHolder(CalendarNormalIntegralView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            ITEM_DRAGON_INTEGRAL -> {
                DragonIntegralViewHolder(CalendarDragonIntegralView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            ITEM_CUSTOM -> {
                CustomViewHolder(CalendarCustomView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                })
            }

            else -> DefaultViewHolder(View(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is WelfarePackageViewHolder -> {
                holder.view.insert(bean.welfarePackageUrl)
            }

            is CouponViewHolder -> {
                holder.view.insert(bean.couponEntity)
            }

            is NormalIntegralViewHolder -> {
                holder.view.insert(bean.integralEntity)
            }

            is DragonIntegralViewHolder -> {
                holder.view.insert(bean.integralEntity, bean.prizeTitle)
            }

            is CustomViewHolder -> {
                holder.view.insert(bean.textResEntity)
            }

            is DefaultViewHolder -> {
                holder.view.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: List<CalendarEasterEggAdapterEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class WelfarePackageViewHolder(val view: CalendarWelfarePackageView) : ViewHolder(view)

    inner class CouponViewHolder(val view: CalendarCouponView) : ViewHolder(view)

    inner class NormalIntegralViewHolder(val view: CalendarNormalIntegralView) : ViewHolder(view)

    inner class DragonIntegralViewHolder(val view: CalendarDragonIntegralView) : ViewHolder(view)

    inner class CustomViewHolder(val view: CalendarCustomView) : ViewHolder(view)

    inner class DefaultViewHolder(val view: View) : ViewHolder(view)

    data class CalendarEasterEggAdapterEntity(
        var calendarEasterEggAdapterType: CalendarEasterEggAdapterType,
        var couponEntity: CalendarEasterEggResponse.CouponEntity? = null,
        var integralEntity: CalendarEasterEggResponse.IntegralEntity? = null,
        var textResEntity: CalendarEasterEggResponse.TextResEntity? = null,
        var welfarePackageUrl: String? = "",
        var prizeTitle: String? = "",
    ) {

        enum class CalendarEasterEggAdapterType {
            WELFARE_PACKAGE,
            COUPON,
            NORMAL_INTEGRAL,
            DRAGON_INTEGRAL,
            CUSTOM,
        }
    }
}