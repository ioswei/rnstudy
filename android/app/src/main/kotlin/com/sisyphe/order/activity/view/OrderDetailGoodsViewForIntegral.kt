package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.lego.basic.LegoAutoFillImage
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderDetailGoodsViewForIntegralBinding
import com.sisyphe.toolkit.automaticallyOmitDecimalPlaces
import java.util.Locale

class OrderDetailGoodsViewForIntegral @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderDetailGoodsViewForIntegralBinding.inflate(LayoutInflater.from(context), this, true)

    fun setGoodsData(
        productEntity: OrderProductEntity,
        number: Int,
        status: OrderDetailGoodsView.OrderType,
        isActivity: Boolean = false,
        isLast: Boolean,
    ) {
        if (isLast) {
            binding.libOrderDetailGoodsViewLine.visibility = View.GONE
        } else {
            binding.libOrderDetailGoodsViewLine.visibility = View.VISIBLE
        }

        binding.libOrderDetailGoodsViewImageViewForIntegral.visibility = View.VISIBLE

        binding.libOrderDetailGoodsViewPrice.text = String.format(Locale.CHINA, "%s积分", productEntity.consumeIntegralAmount.automaticallyOmitDecimalPlaces())

        binding.libOrderDetailGoodsViewImageViewForIntegral.setContent {
            LegoAutoFillImage(
                model = productEntity.skuImageUrl,
                placeholder = painterResource(R.mipmap.lib_framework_pld_banner_square),
                error = painterResource(R.mipmap.lib_framework_pld_banner_square),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        binding.libOrderDetailGoodsViewDisplayName.apply {
            text = productEntity.appShowName
            maxLines = if (productEntity.skuType == 3) 1 else 2
        }

        binding.libOrderDetailGoodsViewNum.text = String.format("x%s", number.toString())

        when (status) {
            OrderDetailGoodsView.OrderType.UN_PAY -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE
            }

            OrderDetailGoodsView.OrderType.CANCEL -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE

                binding.libOrderDetailGoodsViewStatusBottom.text = String.format("%s", "已取消")
            }

            OrderDetailGoodsView.OrderType.UN_DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE

                binding.libOrderDetailGoodsViewStatus.text = String.format("%s", "待发货")
            }

            OrderDetailGoodsView.OrderType.PART_DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE

                binding.libOrderDetailGoodsViewStatus.text = String.format("%s", "部分发货")
            }

            OrderDetailGoodsView.OrderType.DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE

                binding.libOrderDetailGoodsViewStatus.text = String.format("%s", "已发货")
            }

            OrderDetailGoodsView.OrderType.AFTER_SALE -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE

                binding.libOrderDetailGoodsViewStatusBottom.text = String.format("%s", "退款中")
            }

            OrderDetailGoodsView.OrderType.REFUND -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE

                binding.libOrderDetailGoodsViewStatusBottom.text = String.format("%s", "已退款")
            }

            OrderDetailGoodsView.OrderType.COMPLETE -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE

                binding.libOrderDetailGoodsViewStatus.text = String.format("%s", "已完成")
            }

            OrderDetailGoodsView.OrderType.AFTER_SALE_GOODS -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewNum.visibility = View.INVISIBLE
            }

            OrderDetailGoodsView.OrderType.AFTER_SALE_ACTIVITY -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.INVISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.INVISIBLE
            }
        }

        if (isActivity) {
            binding.libOrderDetailGoodsViewPrice.visibility = View.INVISIBLE
        }
    }
}