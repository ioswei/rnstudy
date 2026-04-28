package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailFoodHeaderBinding
import com.sisyphe.toolkit.roundPx

/**
 * 线下订单详情头部控件
 */
class OfflineOrderDetailHeaderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailFoodHeaderBinding.inflate(LayoutInflater.from(context), this, true)

    private val topViewHeight = 118.roundPx()

    init {
        with(binding.libOrderLayoutOfflineOrderDetailFoodHeaderTopView) {
            layoutParams = LayoutParams(0, topViewHeight).apply {
                leftToLeft = LayoutParams.PARENT_ID
                rightToRight = LayoutParams.PARENT_ID
                topToTop = LayoutParams.PARENT_ID
            }
        }
    }

    fun getWidgetTopViewHeight(): Int {
        return topViewHeight
    }

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        if (OrderStatus.WAIT_DELIVER == offlineOrderDetailEntity.orderStatus) {
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderTopView.setBackgroundColor(Color.parseColor("#C59250"))
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderOrderStatus.text = String.format("%s", offlineOrderDetailEntity.orderStatusMark)

            binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.setBackgroundColor(Color.WHITE)
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderExplain.visibility = View.INVISIBLE

            val mealCode = offlineOrderDetailEntity.coffeeFetchNumber
            if (mealCode.isNotEmpty()) {
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCode.text = String.format("取餐码： %s", mealCode)

                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.visibility = View.VISIBLE
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeUnderline.visibility = View.VISIBLE
            } else {
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.visibility = View.GONE
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeUnderline.visibility = View.GONE
            }
        } else {
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderTopView.setBackgroundColor(Color.parseColor("#046626"))
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderOrderStatus.text = String.format("%s", offlineOrderDetailEntity.orderStatusMark)

            binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.setBackgroundColor(Color.parseColor("#046626"))
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCode.visibility = View.INVISIBLE
            binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeUnderline.visibility = View.INVISIBLE

            val explain = offlineOrderDetailEntity.orderStatusFinishedShowMark
            if (explain.isNotEmpty()) {
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderExplain.text = String.format("%s", explain)

                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.visibility = View.VISIBLE
            } else {
                binding.libOrderLayoutOfflineOrderDetailFoodHeaderMealCodeContainer.visibility = View.GONE
            }

        }
    }

}