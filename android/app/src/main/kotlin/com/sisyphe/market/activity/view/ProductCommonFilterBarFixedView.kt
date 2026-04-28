package com.sisyphe.market.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.gaea.entity.FilterCodeEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarMorePopwindowFixedContainerBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商品列表通用筛选栏固定筛选项
 */
@AndroidEntryPoint
class ProductCommonFilterBarFixedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val fixedFilterBeans = mutableListOf<FilterCodeEntity>()

    private val binding: LibMarketLayoutProductCommonFilterBarMorePopwindowFixedContainerBinding =
        LibMarketLayoutProductCommonFilterBarMorePopwindowFixedContainerBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )


    /**
     * 更新显示
     */
    private fun updateShow() {
        binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFilterFlow.apply {
            setMaxLinesCount(4)
            setHorizontalSpacing(8f.roundPx())
            setVerticalSpacing(8f.roundPx())
            setAdapter(fixedFilterBeans,
                R.layout.lib_market_layout_product_common_filter_bar_more_popwindow_container_item,
                object : FlowLayout.ItemView<FilterCodeEntity?>() {
                    override fun getCover(
                        item: FilterCodeEntity?,
                        holder: FlowLayout.ViewHolder?,
                        inflate: View?,
                        position: Int
                    ) {
                        holder?.getView<TextView>(R.id.lib_market_layout_product_common_filter_bar_more_popwindow_container_filter_flow_item)
                            .apply {
                                this?.text = item?.label ?: ""
                                if (item?.isSelect == true) {
                                    this?.setTextColor(Color.parseColor("#046626"))
                                    this?.setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                                } else {
                                    this?.setTextColor(Color.parseColor("#7A7A7A"))
                                    this?.setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                                }
                                this?.setRepeatClickListener {
                                    if (item?.isSelect == true) {
                                        item.isSelect = false

                                        setTextColor(Color.parseColor("#7A7A7A"))
                                        setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                                    } else {
                                        item?.isSelect = true

                                        setTextColor(Color.parseColor("#046626"))
                                        setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                                    }
                                }
                            }
                    }
                })
        }
    }

    /**
     * 重置数据
     */
    fun reset() {
        binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceStart.setText("")
        binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceEnd.setText("")

        fixedFilterBeans.forEach { it.isSelect = false }
        updateShow()
    }

    /**
     * 设置筛选数组
     */
    fun setFixedFilterData(fixedFilterBeans: MutableList<FilterCodeEntity>) {
        this.fixedFilterBeans.addAll(fixedFilterBeans)

        updateShow()
    }

    /**
     * 获取区间价格，字符列表
     */
    fun getPrice(): MutableList<String?> {
        val startPrice =
            binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceStart.text.toString()
        val endPrice =
            binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceEnd.text.toString()

        if (startPrice.isEmpty() || endPrice.isEmpty()) {
            val commitStartPrice = startPrice.ifEmpty {
                null
            }
            val commitEndPrice = endPrice.ifEmpty {
                null
            }
            return mutableListOf(commitStartPrice, commitEndPrice)
        } else {
            val priceVal1 = if (startPrice.isEmpty()) {
                0
            } else {
                startPrice.toInt()
            }
            val priceVal2 = if (endPrice.isEmpty()) {
                0
            } else {
                endPrice.toInt()
            }

            return if (priceVal1 > priceVal2) {
                mutableListOf(endPrice, startPrice)
            } else {
                mutableListOf(startPrice, endPrice)
            }
        }
    }

    /**
     * 校验并校正金额显示
     */
    fun checkPriceShow() {
        val startPrice =
            binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceStart.text.toString()
        val endPrice =
            binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceEnd.text.toString()
        if (startPrice.isNotEmpty() && endPrice.isNotEmpty()) {
            if (startPrice.toInt() > endPrice.toInt()) {
                binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceStart.setText(
                    endPrice
                )
                binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerPriceEnd.setText(
                    startPrice
                )
            }
        }
    }

    /**
     * 获取筛选数组
     */
    fun getFilter(): MutableList<FilterCodeEntity> {
        return (fixedFilterBeans.filter { it.isSelect }).toMutableList()
    }

}