package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailMealsInfoBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 线下订单详情取餐信息控件
 */
@AndroidEntryPoint
class OfflineOrderDetailMealsInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailMealsInfoBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        initView(offlineOrderDetailEntity)
        initData(offlineOrderDetailEntity)
    }

    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        visibility = if (entity.getOrderType() == OrderType.STORE_LIGHT_FOOD && entity.coffeeFetchNumber.isNotEmpty()) {
            VISIBLE
        } else {
            GONE
        }
    }

    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        val mealCode = entity.coffeeFetchNumber
        if (mealCode.isNotEmpty()) {
            binding.libOrderLayoutOfflineOrderDetailMealCode.text = String.format("取餐码： %s", mealCode)
        }
    }
}