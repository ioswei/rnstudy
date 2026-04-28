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
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarMorePopwindowCategoryContainerBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商品列表通用筛选栏分类筛选项
 */
@AndroidEntryPoint
class ProductCommonFilterBarCategoryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding: LibMarketLayoutProductCommonFilterBarMorePopwindowCategoryContainerBinding =
        LibMarketLayoutProductCommonFilterBarMorePopwindowCategoryContainerBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    /**
     * 更新并显示数据
     */
    fun updateShow(categoryBeans: MutableList<MarketCategoryBean>) {
        //文创可用
        if (categoryBeans.size > 0) {
            this.visibility = VISIBLE
        }
        binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerCategoryFlow.apply {
            setMaxLinesCount(4)
            setHorizontalSpacing(8f.roundPx())
            setVerticalSpacing(8f.roundPx())
            setAdapter(categoryBeans,
                R.layout.lib_market_layout_product_common_filter_bar_more_popwindow_container_item,
                object : FlowLayout.ItemView<MarketCategoryBean?>() {
                    override fun getCover(
                        item: MarketCategoryBean?,
                        holder: FlowLayout.ViewHolder?,
                        inflate: View?,
                        position: Int
                    ) {
                        holder?.getView<TextView>(R.id.lib_market_layout_product_common_filter_bar_more_popwindow_container_filter_flow_item)
                            .apply {
                                this?.text = item?.categoryName ?: ""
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

            postDelayed({
                var count = 0
                this.getLines().forEach { count += it?.viewCount ?: 0 }
                binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerCategoryExp.visibility =
                    VISIBLE
                binding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerCategoryArrow.visibility =
                    VISIBLE
            }, 500)
        }
    }

}