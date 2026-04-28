package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewGoodsVerticalPreSaleBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.toolkit.Router

/**
 * 商品列表纵向-通用ItemView的“近期开售”展示
 */
class GoodsListVerticalItemPreSaleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private val binding = LibFrameworkViewGoodsVerticalPreSaleBinding.inflate(LayoutInflater.from(context), this, true)

    // 使用再那个页面
    private var from = ""

    /**
     * @param - Any
     * @result - Boolean是否执行当前操作
     */
    private var clickBlock: ((Any) -> Boolean)? = null

    private var onClickShoppingCartListener: () -> Unit = {}

    fun setOnClickShoppingCartListener(onClickShoppingCartListener: () -> Unit) {
        this.onClickShoppingCartListener = onClickShoppingCartListener
    }

    fun setData(entity: Any, isArticleList: Boolean = false, block: (isPresale: Boolean) -> Unit = {}) {
        when (entity) {
            is GoodsEntity -> {
                visibility = if (entity.onSaleStatus == 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

                if (entity.onSaleStatus == 0) {
                    block.invoke(false)
                    if (isArticleList) {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.GONE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.apply {
                            text = "暂未开售"
                            setDrawableRes(rightDrawableRes = R.drawable.lib_framework_ic_load_more_yellow)
                            setTextColor(Color.parseColor("#ECA843"))

                            visibility = View.VISIBLE
                        }
                    } else {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                    }
                } else {
                    block.invoke(true)
                    binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                    binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                }
            }

            is SkuEntity -> {
                visibility = if (entity.advanceSale > 0 || entity.onSale == 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

                if (entity.onSale == 0) {
                    if (isArticleList) {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.GONE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.apply {
                            text = "即将开售"
                            setDrawableRes(rightDrawableRes = R.drawable.lib_framework_ic_load_more_yellow)
                            setTextColor(Color.parseColor("#ECA843"))

                            visibility = View.VISIBLE
                        }
                    } else {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                    }
                } else {
                    if (entity.advanceStatus == 1) {
                        /* 预售中 */
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                    } else {
                        /* 预售未开始 */
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.GONE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.apply {
                            text = "预售未开始"
                            setDrawableRes(rightDrawableRes = R.drawable.lib_framework_ic_load_more_yellow)
                            setTextColor(Color.parseColor("#ECA843"))

                            visibility = View.VISIBLE
                        }
                    }
                }
            }

            is ProductBean -> {
                visibility = if ((entity.isAdvanceSale && entity.cartAdvanceSaleState == 1 && from == Router.FragmentScope.shoppingCartFragment) || entity.onSale == 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

                if ((entity.isAdvanceSale && entity.cartAdvanceSaleState == 1 && from == Router.FragmentScope.shoppingCartFragment) || entity.onSale == 0) {
                    if (entity.onSale == 0) {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.GONE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.apply {
                            text = "即将开售"
                            setDrawableRes(rightDrawableRes = R.drawable.lib_framework_ic_load_more_yellow)
                            setTextColor(Color.parseColor("#ECA843"))

                            visibility = View.VISIBLE
                        }
                    } else if ((entity.isAdvanceSale && entity.cartAdvanceSaleState == 1 && from == Router.FragmentScope.shoppingCartFragment)) {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.GONE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.apply {
                            text = "预售未开始"
                            setDrawableRes(rightDrawableRes = R.drawable.lib_framework_ic_load_more_yellow)
                            setTextColor(Color.parseColor("#ECA843"))
                            visibility = View.VISIBLE
                        }
                    } else {
                        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                    }
                } else {
                    binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.visibility = View.VISIBLE
                    binding.libFrameworkViewGoodsVerticalPreSalePresaleView.visibility = View.GONE
                }
            }

            else -> {
                visibility = GONE
            }
        }

        binding.libFrameworkViewGoodsVerticalPreSalePresaleView.setRepeatClickListener {
            if (clickBlock?.invoke(entity) == true) {
                when (entity) {
                    is GoodsEntity -> {
                        jumpGoodsDetails(spuCode = entity.spuCode, sourceFrom = sourceName)
                    }

                    is SkuEntity -> {
                        jumpGoodsDetails(spuCode = entity.spuCode, skuCode = entity.skuCode, sourceFrom = sourceName)
                    }

                    is ProductBean -> {
                        jumpGoodsDetails(spuCode = entity.spuCode, skuCode = entity.skuCode, sourceFrom = sourceName)
                    }

                    else -> {}
                }
            }
        }

        binding.libFrameworkViewGoodsVerticalPreSaleShoppingView.setRepeatClickListener {
            onClickShoppingCartListener.invoke()
        }
    }

    fun setClickBlock(clickBlock: ((Any) -> Boolean)) {
        this.clickBlock = clickBlock
    }

    fun setFrom(from: String) {
        this.from = from
    }
}