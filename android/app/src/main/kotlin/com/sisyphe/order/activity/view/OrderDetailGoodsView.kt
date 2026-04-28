package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderDetailGoodsViewBinding
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.roundPx
import java.util.Locale

class OrderDetailGoodsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderDetailGoodsViewBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 布局展示样式 0：按钮底部和封面底部对齐   1：按钮在封面下面
     */
    private var showStyle = 0

    fun setGoodsData(
        productEntity: OrderProductEntity, number: Int, status: OrderType, isActivity: Boolean = false,
        onClickButton: (() -> Unit)? = null
    ) {
        if (productEntity.skuActivityType == "REDEMPTION_GOODS") {
            /* 换购商品 */
            if (productEntity.replaceGood) {
                /* 新换购 */
                binding.libOrderRedeemPrice.visibility = View.GONE
            } else {
                binding.libOrderRedeemPrice.visibility = View.VISIBLE
            }
        } else {
            binding.libOrderRedeemPrice.visibility = View.GONE
        }

        binding.linePrice.visibility = View.INVISIBLE

        binding.libOrderDetailGoodsViewImageView.visibility = View.VISIBLE
        binding.libOrderDetailGoodsViewImageViewForIntegral.visibility = View.GONE

        binding.priceTag.visibility = View.VISIBLE
        binding.libOrderDetailGoodsViewPrice.setTextColor(Color.parseColor("#C50000"))

        binding.libOrderDetailGoodsViewPrice.text = BigDecimalUtils.formatPrice(productEntity.originalPrice)

        binding.libOrderDetailGoodsViewImageViewForIntegral.loadSrcImage(
            url = productEntity.skuImageUrl,
            radius = 4.roundPx(),
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square
        )

        binding.libOrderDetailGoodsViewImageView.setShowPresale(productEntity.isPresell != 0 && !isActivity)
        binding.libOrderDetailGoodsViewImageView.apply {
            setShowStyleTwo(productEntity.skuType)
            setImageUrl(
                productEntity.skuImageUrl,
                com.sisyphe.framework.R.mipmap.lib_framework_pld_product,
                productEntity.skuType
            )
        }
        binding.libOrderDetailGoodsViewSkuAttribute.visibility = View.GONE
        if (productEntity.skuType == 1 || productEntity.skuType == 4) {
            //1图书
            binding.libOrderDetailGoodsViewAuthorName.visibility = View.VISIBLE
            binding.libOrderDetailGoodsViewPressName.visibility = View.VISIBLE
            binding.libOrderDetailGoodsViewAuthorName.text = productEntity.authorAdapter.appendAuthorName()
            binding.libOrderDetailGoodsViewPressName.text = productEntity.publisher
        } else if (productEntity.skuType == 3) {
            // 3文创
            binding.libOrderDetailGoodsViewAuthorName.visibility = View.GONE
            binding.libOrderDetailGoodsViewPressName.visibility = View.GONE
        }
        if (!TextUtils.isEmpty(productEntity.skuAttribute)) {
            binding.libOrderDetailGoodsViewSkuAttribute.visibility = View.VISIBLE
            val skuAttributeS: String = productEntity.skuAttribute.replace("|", "  ")
            binding.libOrderDetailGoodsViewSkuAttribute.text = skuAttributeS.trimEnd()
        }

        binding.libOrderDetailGoodsViewDisplayName.apply {
            text = productEntity.appShowName
            maxLines = if (productEntity.skuType == 3) 1 else 2
            if (binding.libOrderDetailGoodsViewSkuAttribute.visibility == View.VISIBLE && (productEntity.skuType == 1 || productEntity.skuType == 4)) 1 else 2
        }

        binding.libOrderDetailGoodsViewNum.text = String.format("x%s", number.toString())
        binding.libOrderDetailGoodsViewNumBottom.text = String.format("x%s", number.toString())
        when (status) {
            OrderType.UN_PAY -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.GONE
            }

            OrderType.CANCEL -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.text = "已取消"
            }

            OrderType.UN_DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatus.text = "待发货"
                // 跳转至申请售后商品选择页
                setClickControl(onClickButton)
            }

            OrderType.PART_DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatus.text = "部分发货"
                // 跳转至申请售后商品选择页
                setClickControl(onClickButton)
            }

            OrderType.DELIVER -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                // 跳转至售后申请页
                setClickControl(onClickButton)
                binding.libOrderDetailGoodsViewStatus.text = "已发货"
            }

            OrderType.AFTER_SALE -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.text = "售后中"
            }

            OrderType.REFUND -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.VISIBLE
                binding.libOrderDetailGoodsViewStatusBottom.text = "已退款"
            }

            OrderType.COMPLETE -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.VISIBLE
                // 跳转至售后申请页
                setClickControl(onClickButton)
                binding.libOrderDetailGoodsViewStatus.text = "已完成"
            }

            OrderType.AFTER_SALE_GOODS -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.GONE
                binding.libOrderDetailGoodsViewNum.visibility = View.GONE
                binding.libOrderDetailGoodsViewNumBottom.visibility = View.GONE
            }

            OrderType.AFTER_SALE_ACTIVITY -> {
                binding.libOrderDetailGoodsViewStatus.visibility = View.GONE
                binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
                binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
                binding.libOrderDetailGoodsViewStatusBottom.visibility = View.GONE
                binding.libOrderDetailGoodsViewNumBottom.visibility = View.GONE
            }
        }
        if (isActivity) {
            binding.libOrderDetailGoodsViewAuthorName.visibility = View.GONE
            binding.libOrderDetailGoodsViewPressName.visibility = View.GONE
            binding.libOrderRedeemPrice.visibility = View.GONE
            binding.priceTag.visibility = View.GONE
            binding.libOrderDetailGoodsViewPrice.visibility = View.GONE
            binding.linePrice.visibility = View.GONE
            binding.libOrderDetailGoodsViewRefundButton.visibility = View.GONE
            binding.libOrderDetailGoodsViewNumBottom.visibility = View.GONE
            binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.GONE
        }
    }

    /**
     * 设置点击
     */
    private fun setClickControl(onClickButton: (() -> Unit)? = null) {
        if (onClickButton != null) {
            when (showStyle) {
                1 -> {
                    binding.libOrderDetailGoodsViewGroupStyleTwo.visibility = View.VISIBLE
                    binding.libOrderDetailGoodsViewControl.setRepeatClickListener {
                        onClickButton.invoke()
                    }
                }

                else -> {
                    binding.libOrderDetailGoodsViewRefundButton.visibility = View.VISIBLE
                    binding.libOrderDetailGoodsViewRefundButton.setRepeatClickListener {
                        onClickButton.invoke()
                    }
                }
            }
        }
    }

    /**
     * 布局展示样式
     *
     * @param 0：按钮底部和封面底部对齐   1：按钮在封面下面
     */
    fun setShowStyle(style: Int = 1) {
        showStyle = style
    }

    /**
     * 订单类型
     */
    enum class OrderType {
        // 待付款
        UN_PAY,

        // 已取消
        CANCEL,

        // 待发货
        UN_DELIVER,

        // 部分发货
        PART_DELIVER,

        // 已发货
        DELIVER,

        // 售后中
        AFTER_SALE,

        // 已退款
        REFUND,

        // 已完成
        COMPLETE,

        // 售后商品
        AFTER_SALE_GOODS,

        // 售后赠品
        AFTER_SALE_ACTIVITY,
    }
}