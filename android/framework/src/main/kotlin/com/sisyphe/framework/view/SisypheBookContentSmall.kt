package com.sisyphe.framework.view

import android.content.Context
import android.graphics.BitmapFactory
import android.text.Spannable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkSisypheBookContentSmallBinding
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 商品内容（标题、价格、预售、营销标签、加购）
 */
class SisypheBookContentSmall @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    /**
     * 是否显示上新时间
     */
    private var isShowNewTime = false

    /**
     * 是否显示特色商品标签（西西弗出品、独家文创、独家渠道）
     */
    private var isSpecialTag: Boolean = false

    /**
     * 是否显示预售
     */
    private var isShow2Presale = true

    /**
     * 是否显示购物车
     */
    private var isShowAddCart = false

    /**
     * 是否处理文创区间价
     */
    private var isShow2CulturePriceInterval = false

    private var binding =
        LibFrameworkSisypheBookContentSmallBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        val array = getContext().theme.obtainStyledAttributes(
            attrs,
            R.styleable.SisypheBookContentSmall,
            0,
            0
        )

        //标题最大行数
        val titleMaxLines =
            array.getInt(R.styleable.SisypheBookContentSmall_content_title_max_lines, 1)
        //标题字体大小
        val titleSize = array.getDimension(
            R.styleable.SisypheBookContentSmall_content_title_size,
            14f
        )
        //左边距
        val leftMargin = array.getDimension(
            R.styleable.SisypheBookContentSmall_content_left_margin,
            12f
        )
        //右边距
        val rightMargin = array.getDimension(
            R.styleable.SisypheBookContentSmall_content_right_margin,
            12f
        )
        //标题与价格间的距离
        val title2PriceSpace = array.getDimension(
            R.styleable.SisypheBookContentSmall_content_title_price_space,
            0.px()
        )
        //是否显示预售
        isShow2Presale =
            array.getBoolean(R.styleable.SisypheBookContentSmall_content_presale_show, true)
        //是否显示加购
        val showAddCart =
            array.getBoolean(R.styleable.SisypheBookContentSmall_content_add_cart_show, false)
        //是否处理文创区间价
        isShow2CulturePriceInterval =
            array.getBoolean(
                R.styleable.SisypheBookContentSmall_content_cultural_price_interval,
                false
            )

        binding.libFrameworkSisypheBookContentSmallProductName.setTextSize(
            TypedValue.COMPLEX_UNIT_DIP,
            titleSize
        )
        binding.libFrameworkSisypheBookContentSmallProductName.apply {
            maxLines = titleMaxLines
            setLeftRightMargin(leftMargin.toInt(), rightMargin.toInt())
        }
        binding.libFrameworkSisypheBookContentSmallProductPriceLayout.apply {
            (layoutParams as LayoutParams).topMargin = title2PriceSpace.roundToInt()
        }
        binding.libFrameworkSisypheBookContentSmallProductPresale.visibility = if (isShow2Presale) {
            VISIBLE
        } else {
            GONE
        }
        binding.libFrameworkSisypheBookContentSmallProductFlowlayout.apply {
            if (showAddCart) {
                (layoutParams as LayoutParams).rightMargin = 2.roundPx()
            } else {
                (layoutParams as LayoutParams).rightMargin = 12.roundPx()
            }
        }
    }

    /**
     * 处理展示标签插入上新时间
     */
    private fun dealShowNewTimeTitle(titleView: TextView, goodsEntity: GoodsEntity) {
        //商品名称
        val productName = if (goodsEntity.appShowName.isNullOrEmpty()) {
            goodsEntity.spuName
        } else {
            goodsEntity.appShowName
        }

        titleView.apply {
            text = if (goodsEntity.timeTag.isNotEmpty() && isShowNewTime) {
                //有标签
                buildSpannedString {
                    when (goodsEntity.timeTag) {
                        "TODAY" -> {
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        R.mipmap.lib_framework_icon_tag_today_new_green,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }

                        "THREEDAYS" -> {
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        R.mipmap.lib_framework_icon_tag_day_new_green,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }

                        "WEEK" -> {
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        R.mipmap.lib_framework_icon_tag_week_new_green,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }

                        "MONTH" -> {
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        R.mipmap.lib_framework_icon_tag_month_new_green,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }
                    }
                    append("  $productName")
                }
            } else if (goodsEntity.spuSubjectTag != null && isSpecialTag) {
                //添加标签
                buildSpannedString {
                    var isShowTag = false
                    if (goodsEntity.spuSubjectTag?.hasSisypheMade == true) {
                        isShowTag = true
                        //西西弗出品
                        append(
                            " ", CenterImageSpan(
                                context, BitmapFactory.decodeResource(
                                    context.resources,
                                    R.drawable.lib_framework_sisyphe_book_content_large_product,
                                    BitmapFactory.Options()
                                )
                            ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                        )
                    } else if (goodsEntity.spuSubjectTag?.hasExclusiveCultural == true) {
                        isShowTag = true
                        //独家文创
                        append(
                            " ", CenterImageSpan(
                                context, BitmapFactory.decodeResource(
                                    context.resources,
                                    R.drawable.lib_framework_sisyphe_book_content_large_culture,
                                    BitmapFactory.Options()
                                )
                            ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                        )
                    } else if (goodsEntity.spuSubjectTag?.hasExclusiveChannel == true) {
                        isShowTag = true
                        //独家渠道
                        append(
                            " ", CenterImageSpan(
                                context, BitmapFactory.decodeResource(
                                    context.resources,
                                    R.drawable.lib_framework_sisyphe_book_content_large_channel,
                                    BitmapFactory.Options()
                                )
                            ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                        )
                    }
                    if (isShowTag) {
                        //添加商品名称
                        append("  $productName")
                    } else {
                        //无标签直接展示商品名称
                        append("$productName")
                    }
                }
            } else {
                buildSpannedString {
                    append("$productName")
                }
            }
        }
    }

    /**
     * 标题字体大小
     * @param unit:TypedValue.COMPLEX_UNIT_DIP
     */
    fun setTitleSize(unit: Int, size: Float) {
        binding.libFrameworkSisypheBookContentSmallProductName.setTextSize(unit, size)
    }

    /**
     * 标题最大行数
     */
    fun setMaxLines2Title(maxLines: Int) {
        binding.libFrameworkSisypheBookContentSmallProductName.maxLines = maxLines
    }

    /**
     * 是否显示上新时间
     */
    fun isShowNewTime(isShow: Boolean) {
        isShowNewTime = isShow
    }

    /**
     *是否显示特色商品标签（西西弗出品、独家文创、独家渠道）
     */
    fun isShowSpecialTag(isShow: Boolean) {
        isSpecialTag = isShow
    }

    /**
     * 是否显示预售
     */
    fun isShowPresace(isShow: Boolean) {
        isShow2Presale = isShow
        binding.libFrameworkSisypheBookContentSmallProductPresale.visibility = if (isShow) {
            VISIBLE
        } else {
            GONE
        }
    }

    /**
     * 是否显示加购按钮
     */
    fun isShowAddCart(isShow: Boolean) {
        isShowAddCart = isShow
        binding.libFrameworkSisypheBookContentSmallProductFlowlayout.apply {
            if (isShow) {
                (layoutParams as LayoutParams).rightMargin = 2.roundPx()
            } else {
                (layoutParams as LayoutParams).rightMargin = 12.roundPx()
            }
        }
    }

    /**
     * 是否显示文创区间价
     */
    fun isShowCulturePriceInterval(isShow: Boolean) {
        isShow2CulturePriceInterval = isShow
    }

    /**
     * 设置左右边距
     */
    fun setLeftRightMargin(left: Int, right: Int) {
        binding.libFrameworkSisypheBookContentSmallProductName.apply {
            (layoutParams as LayoutParams).apply {
                leftMargin = left
                rightMargin = right
            }
        }
    }

    /**
     * 设置购物车按钮大小
     */
    fun setShoppingCartSize(size: ShoppingCartImageView.ParamsType) {
        binding.libFrameworkSisypheBookContentSmallProductCart.setSize(size)
    }

    fun update(goodsEntity: GoodsEntity, block: ((serviceType: Int, goodsEntity: GoodsEntity) -> Unit)?) {
        //0书1非书
        val spuType = goodsEntity.spuType
        //精选
        val isSelection = goodsEntity.isSelection ?: false
        //销售价格,多sku默认取第一个（精选）
        val skuMulti = goodsEntity.salePrices
        //价格（默认售价）
        //val salePrice = goodsEntity.salePriceFormat
        //最低售价（文创使用）
        val minSalePrice = goodsEntity.minSalePrice
        //最高售价（文创使用）
        val maxSalePrice = goodsEntity.maxSalePrice
        //营销标签
        val marketingTags = goodsEntity.goodsActivityDTOS
        //预售
        val preSale = goodsEntity.spuAdvanceSale
        //多sku销售价
        val salePrice2Sku = goodsEntity.salePrice
        //售价
        val salePrice = goodsEntity.price
        //价格（默认售价）
        val price = if (salePrice2Sku == 0.0 && salePrice == 0.0) {
            minSalePrice
        } else if (salePrice2Sku == 0.0) {
            salePrice
        } else {
            salePrice2Sku
        }
        /* 1、处理作者和出版社 2、处理价格（售价和划线价）*/
        val isExpired = 0 == goodsEntity.spuPublishStatus

        //标题前插入上新标签
        dealShowNewTimeTitle(
            titleView = binding.libFrameworkSisypheBookContentSmallProductName,
            goodsEntity = goodsEntity
        )
        //价格
        binding.libFrameworkSisypheBookContentSmallProductPrice.apply {
            text = if (spuType == 3 && isShow2CulturePriceInterval) {
                if (minSalePrice == maxSalePrice) {
                    String.format(Locale.CHINA, "%.2f", minSalePrice)
                } else {
                    String.format(Locale.CHINA, "%.2f-%.2f", minSalePrice, maxSalePrice)
                }
            } else {
                if (isSelection) {
                    if (skuMulti == null || skuMulti.size == 0) {
                        String.format(Locale.CHINA, "%.2f", 0.0)
                    } else {
                        goodsEntity.salePrices?.get(0) ?: "0.00"
                    }
                } else {
                    String.format(Locale.CHINA, "%.2f", price)
                }
            }
        }
        //预售
        binding.libFrameworkSisypheBookContentSmallProductPresale.apply {
            visibility = if (!isShow2Presale) {
                GONE
            } else if (preSale == 0) {
                GONE
            } else {
                VISIBLE
            }
        }
        // 活动标签
        ProductActivityUtil.setProductActivities(
            binding.libFrameworkSisypheBookContentSmallProductFlowlayout,
            marketingTags
        )

        binding.libFrameworkSisypheBookContentSmallProductCart.apply {
            visibility = if (isShowAddCart) {
                if (goodsEntity.ifExpired == true || goodsEntity.onSaleStatus == 0 || isExpired) {
                    /* 失效||未开售||全部下架 */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            } else {
                View.GONE
            }
        }

        binding.libFrameworkSisypheBookContentSmallProductCart.setRepeatClickListener {
            //加入购物车
            block?.invoke(1, goodsEntity)
        }
    }
}