package com.sisyphe.market.fragment.view

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.text.Spannable
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.view.SisypheBottomSheetDialog
import com.sisyphe.gaea.pojo.response.ProductDetailGuaranteeDescResponse
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.adapter.AfterSalesGuaranteeAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutProductDetailGuaranteeContentBinding
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 商品详情页保障文案
 */
@AndroidEntryPoint
class ProductDetailGuaranteeContentView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {
    private val binding = LibMarketLayoutProductDetailGuaranteeContentBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )
    private val mAdapter = AfterSalesGuaranteeAdapter()
    private var mContentBeans: MutableList<ProductDetailGuaranteeDescResponse.Data> = mutableListOf()

    init {
        setBackgroundColor(Color.WHITE)
    }

    fun setOnClickListener(fragmentManager: FragmentManager) {
        setOnClickListener {
            SisypheBottomSheetDialog<Unit>(
                mHeight = 400f.roundPx(),
                layoutRes = R.layout.lib_market_dialog_after_sale_info
            ) { _, view, _ ->
                bindView2Data(view = view, guaranteeDescBeans = mContentBeans)
            }.open(fragmentManager)
        }
    }

    private fun bindView2Data(
        view: View,
        guaranteeDescBeans: MutableList<ProductDetailGuaranteeDescResponse.Data>
    ) {
        val recyclerView =
            view.findViewById<RecyclerView>(R.id.lib_market_dialog_after_sale_info_recycler_view)
        val mLayoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        recyclerView.apply {
            layoutManager = mLayoutManager
            adapter = mAdapter
        }
        mAdapter.setData(guaranteeDescBeans)
    }

    /**
     * 获取商品保障文案
     */
    fun getProductDetailGuaranteeDesc(spuCode: String) {
        productViewModel.getGuaranteeDesc(spuCode).observe(activity) { response ->
            if (response.response != null) {
                response.response?.let {
                    mContentBeans = response?.response?.data ?: mutableListOf()
                    dealContent(mContentBeans)
                }
            } else if (response.errorResponse != null) {
                context.toast(response.errorResponse?.errorMessage)
            }
        }
    }

    private fun dealContent(guaranteeBeans: MutableList<ProductDetailGuaranteeDescResponse.Data>) {
        binding.libMarketLayoutProductDetailGuaranteeContentTitle.apply {
            text = buildSpannedString {
                guaranteeBeans.forEach { bean ->
                    // 保障文案图标
                    val drawableRid = if (bean.support) {
                        R.drawable.lib_market_ic_product_detail_guarantee_valid
                    } else {
                        R.drawable.lib_market_ic_product_detail_guarantee_invalid
                    }
                    if (bean.title.isNotEmpty()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            append(
                                " ",
                                ImageSpan(context, drawableRid, DynamicDrawableSpan.ALIGN_CENTER),
                                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        } else {
                            append(
                                " ",
                                ImageSpan(context, drawableRid, DynamicDrawableSpan.ALIGN_BOTTOM),
                                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }
                    }
                    append(bean.title)
                }
            }
        }
    }
}