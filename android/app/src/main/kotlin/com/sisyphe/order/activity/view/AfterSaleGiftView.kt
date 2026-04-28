package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundPx

class AfterSaleGiftView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    init {
        orientation = VERTICAL
    }

    /**
     * @param products 赠品列表
     * @param showPostBack true=退货退款 false=仅退款
     */
    fun setGiftData(products: MutableList<OrderProductEntity>?, showPostBack: Boolean) {
        removeAllViews()
        products?.let { its ->
            // 实物商品
            val realGoods = mutableListOf<OrderProductEntity>()
            // 激励商品
            val couponGoods = mutableListOf<OrderProductEntity>()
            its.forEach { productEntity ->
                if (productEntity.giftTypeEnum == "REAL_GIFT") {
                    realGoods.add(productEntity)
                } else {
                    couponGoods.add(productEntity)
                }
            }
            // 仅退款--剔除实物商品
            if (!showPostBack) realGoods.clear()
            if (realGoods.size > 0) {
                // 有实物--先添加赠品标题
                addView(getTitle())
            } else if (couponGoods.size > 0) {
                // 无实物,有激励--先添加提示语,再添加赠品标题
                if (showPostBack) addView(getTips("为保证售后流程正常进行，请寄回以上商品"))
                addView(getTitle())
            } else {
                // 无实物,无激励--只添加提示语
                if (showPostBack) addView(getTips("为保证售后流程正常进行，请寄回以上商品"))
            }
            // 添加实物商品
            realGoods.forEach { productEntity ->
                val orderView = OrderDetailGoodsView(context)
                orderView.setGoodsData(productEntity, productEntity.currentReturnAmount, OrderDetailGoodsView.OrderType.AFTER_SALE_ACTIVITY, true)
                addView(orderView)
            }
            if (realGoods.size > 0 && showPostBack) addView(getTips("为保证售后流程正常进行，请寄回以上商品"))
            // 添加激励商品
            couponGoods.forEach { productEntity ->
                val orderExcitationView = OrderDetailExcitationCouponView(context)
                orderExcitationView.setExcitationData(productEntity = productEntity, number = productEntity.currentReturnAmount)
                addView(orderExcitationView)
            }
            if (couponGoods.size > 0) addView(getTips("提交售后申请后，系统将自动回收优惠券"))
        } ?: let {
            /**
             * 没有数据的时候 该控件用于展示提示语
             */
            if (showPostBack) addView(getTips("为保证售后流程正常进行，请寄回以上商品"))
        }

    }

    private fun getTitle(): View {
        val linearLayout = LinearLayout(context)
        linearLayout.orientation = HORIZONTAL

        val textView = TextView(context)
        textView.setTextColor(Color.BLACK)
        textView.textSize = 14f
        textView.text = "赠品"
        val textLayoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        textLayoutParams.leftMargin = 16f.roundPx()
        textView.layoutParams = textLayoutParams

        val line = View(context)
        val layoutParams = LayoutParams(0, 0.5f.roundPx())
        layoutParams.apply {
            weight = 1f
            gravity = Gravity.BOTTOM
            leftMargin = 12f.roundPx()
            rightMargin = 15f.roundPx()
            bottomMargin = 8f.roundPx()
        }
        line.layoutParams = layoutParams
        line.setBackgroundColor(Color.parseColor("#F0F0F0"))

        linearLayout.addView(textView)
        linearLayout.addView(line)
        val linearLayoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        linearLayoutParams.topMargin = 5f.roundPx()
        linearLayout.layoutParams = linearLayoutParams
        return linearLayout
    }

    private fun getTips(title: String): View {
        val textView = TextView(context)
        textView.setTextColor(Color.parseColor("#C50000"))
        textView.textSize = 12f
        textView.text = title
        val imageDrawable = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_order_ic_red_warning, null)
        textView.setDrawable(imageDrawable, null, null, null)
        textView.compoundDrawablePadding = 8f.roundPx()
        textView.gravity = Gravity.CENTER_VERTICAL
        textView.setPadding(12f.roundPx(), 0, 12f.roundPx(), 0)
        textView.background = ResourcesCompat.getDrawable(context.resources, R.drawable.lib_order_shape_red_radius_4_no_line, null)
        val layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 32.roundPx())
        layoutParams.leftMargin = 16f.roundPx()
        layoutParams.rightMargin = 16f.roundPx()
        textView.layoutParams = layoutParams
        return textView
    }
}