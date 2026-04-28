package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibOrderIbOrderLayoutOfflineAfterSaleOrderProcessBinding

/**
 * 线下售后单详情流程控件
 */
class OfflineAfterSaleOrderProcessView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderIbOrderLayoutOfflineAfterSaleOrderProcessBinding.inflate(LayoutInflater.from(context), this, true)

    init {
    }

}