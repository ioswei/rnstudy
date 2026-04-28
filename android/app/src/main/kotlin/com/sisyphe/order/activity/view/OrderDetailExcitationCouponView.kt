package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderDetailExcitationCouponViewBinding

/**
 * 订单详情虚拟激励（优惠券）
 */
class OrderDetailExcitationCouponView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val binding = LibOrderDetailExcitationCouponViewBinding.inflate(LayoutInflater.from(context), this, true)


    fun setExcitationData(
        productEntity: OrderProductEntity, number: Int,
        onClickButton: (() -> Unit)? = null
    ) {
//        val pldDrawable = ResourcesCompat.getDrawable(
//            resources,
//            com.sisyphe.framework.R.drawable.lib_framework_pld_excitation_coupon,
//            null
//        )
//        binding.libOrderDetailExcitationCouponViewImageView.setImageUrl(
//            null,
//            pldDrawable,
//            1
//        )

        binding.libOrderDetailExcitationCouponViewDisplayName.text = productEntity.appShowName
        binding.libOrderDetailExcitationCouponViewNum.text = String.format("x%s", number.toString())
    }
}