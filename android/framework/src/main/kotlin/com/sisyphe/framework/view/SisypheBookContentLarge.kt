package com.sisyphe.framework.view

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.os.Build
import android.text.Spannable
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkSisypheBookContentLargeBinding
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.roundPx
import java.util.Locale

/**
 * <p>商品内容（标题、商品特色标签、作者、出版社、价格、预售、营销标签、加购、开售状态[暂未开售、预售未开始、即将开售等按钮]、失效按钮、查看更多）</p>
 * 注意：不适用与搜索结果的小封面布局
 */
class SisypheBookContentLarge @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    //是否显示预售
    private var isShow2Presale = true

    //是否处理文创区间价
    private var isShow2CulturePriceInterval = false

    /**
     * 是否显示已失效
     */
    private var isShow2Expired: Boolean = false

    /**
     * 是否显示加购
     */
    private var isShowAddCart: Boolean = true

    /**
     * 是否显示少儿（儿童）样式
     */
    private var isShowChildStyle: Boolean = false

    /**
     * 是否显示搜索样式
     */
    private var isShowSearchStyle: Boolean = false

    /**
     * 是否单排显示作者和出版社
     */
    private var isSimpleLineAuthorPress: Boolean = false

    /**
     * 是否显示特色商品标签（西西弗出品、独家文创、独家渠道）
     */
    private var isSpecialTag: Boolean = false

    /**
     * 是否显示去兑换按钮
     */
    private var isShowToExchange: Boolean = false

    /**
     * 处理搜索页面（大首页）文创（多行标题时布局，以及图书复用问题）
     */
    private var specialLayoutBlock: ((Int, Boolean) -> Unit)? = null

    /**
     * 是否显示营销活动
     */
    private var isShowActivity: Boolean = true

    private var binding = LibFrameworkSisypheBookContentLargeBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        val array = getContext().theme.obtainStyledAttributes(
            attrs,
            R.styleable.SisypheBookContentLarge,
            0,
            0
        )

        //标题最大行数
        val titleMaxLines = array.getInt(R.styleable.SisypheBookContentLarge_product_content_title_max_lines, 2)
        //标题字体大小
        val titleSize = array.getDimension(R.styleable.SisypheBookContentLarge_product_content_title_size, 14f)
        //是否显示少儿样式
        isShowChildStyle = array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_child_show, false)
        //是否显示搜索样式
        isShowSearchStyle = array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_search_show, false)
        //是否显示预售
        isShow2Presale = array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_presale_show, true)
        //是否显示预售
        isShow2Expired = array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_expired_show, true)

        //是否显示加购
        isShowAddCart = array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_add_cart_show, true)
        //是否处理文创区间价
        isShow2CulturePriceInterval =
            array.getBoolean(R.styleable.SisypheBookContentLarge_product_content_cultural_price_interval, false)

        //初始化参数设置
        binding.libFrameworkSisypheBookContentLargeProductName.setTextSize(
            TypedValue.COMPLEX_UNIT_DIP,
            titleSize
        )
        binding.libFrameworkSisypheBookContentLargeProductName.maxLines = titleMaxLines
        binding.libFrameworkSisypheBookContentLargeProductPresale.visibility = if (isShow2Presale) {
            VISIBLE
        } else {
            GONE
        }
        binding.libFrameworkSisypheBookContentLargeProductFlowLayout.apply {
            if (isShowAddCart) {
                (layoutParams as LayoutParams).rightMargin = 2.roundPx()
            } else {
                (layoutParams as LayoutParams).rightMargin = 12.roundPx()
            }
        }
    }

    /**
     * 标题最大行数
     */
    fun setMaxLines2Title(maxLines: Int) {
        binding.libFrameworkSisypheBookContentLargeProductName.maxLines = maxLines
    }

    /**
     * 标题字体大小
     * @param unit:TypedValue.COMPLEX_UNIT_DIP
     */
    fun setTitleSize(unit: Int, size: Float) {
        binding.libFrameworkSisypheBookContentLargeProductName.setTextSize(unit, size)
    }

    /**
     * 是否显示预售
     */
    fun isShowPresale(isShow: Boolean) {
        isShow2Presale = isShow
        binding.libFrameworkSisypheBookContentLargeProductPresale.visibility = if (isShow) {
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
        binding.libFrameworkSisypheBookContentLargeProductFlowLayout.apply {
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
     *是否显示已失效
     */
    fun isShowExpired(isShow: Boolean) {
        isShow2Expired = isShow
    }

    /**
     * 显示查看更多
     */
    fun showMore(): View {
        binding.libFrameworkSisypheBookContentLargeProductMoreBar.visibility = View.VISIBLE
        binding.libFrameworkSisypheBookContentLargeProductState.visibility = View.GONE

        return binding.libFrameworkSisypheBookContentLargeProductMoreBar
    }

    /**
     *是否显示少儿（儿童）样式
     */
    fun isShowChildStyle(isShow: Boolean) {
        isShowChildStyle = isShow
    }


    /**
     *是否显示搜索样式
     */
    fun isShowSearchStyle(isShow: Boolean) {
        isShowSearchStyle = isShow
    }

    /**
     * 是否单排显示作者出版社
     */
    fun isShowSimpleLineAuthorPress(isShow: Boolean) {
        isSimpleLineAuthorPress = isShow
    }


    /**
     *是否显示特色商品标签（西西弗出品、独家文创、独家渠道）
     */
    fun isShowSpecialTag(isShow: Boolean) {
        isSpecialTag = isShow
    }

    /**
     * 是否显示去兑换
     */
    fun isShowToExchange(isShow: Boolean) {
        isShowToExchange = isShow
    }

    /**
     * 设置是否显示营销活动
     */
    fun setIsShowActivity(isShowActivity: Boolean) {
        this.isShowActivity = isShowActivity
        binding.libFrameworkSisypheBookContentLargeProductFlowLayout.apply {
            visibility = View.GONE
        }
    }

    /**
     * 设置容器顶部距离和底部距离
     */
    fun setTopBottomMargin(topMargin: Int, bottomMargin: Int) {
        binding.libFrameworkSisypheBookContentLargeProductName.apply {
            (layoutParams as LayoutParams).topMargin = topMargin
        }
        binding.libFrameworkSisypheBookContentLargeProductTagContainer.apply {
            (layoutParams as LayoutParams).bottomMargin = bottomMargin
        }
    }

    fun updateSearchSpecialLayout(block: (Int, Boolean) -> Unit) {
        specialLayoutBlock = block
    }

    /**
     * serviceType 1：加入购物车，2：商品详情，3：去兑换 4:逛店来源
     */
    fun update(
        goodsEntity: GoodsEntity,
        block: (serviceType: Int, goodsEntity: GoodsEntity) -> Unit
    ) {
        //商品名称
        val productName = goodsEntity.appShowName.ifEmpty { goodsEntity.spuName }
        //预售
        val preSale = goodsEntity.spuAdvanceSale

        //显示标题
        binding.libFrameworkSisypheBookContentLargeProductName.apply {
            //  通用右侧商品名： 商品特色标签
            text = if (goodsEntity.spuSubjectTag != null && isSpecialTag) {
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
                        append(productName)
                    }
                }
            } else {
                buildSpannedString {
                    //无标签直接展示商品名称
                    append(productName)
                }
            }
        }
        /* 1、处理作者和出版社 2、处理价格（售价和划线价）*/
        val isExpired = 0 == goodsEntity.spuPublishStatus
        when (goodsEntity.spuType) {
            1, 4 -> {
                /* 图书 */
                val authorName = goodsEntity.authorAdapter.appendAuthorName()
                val pressName = goodsEntity.pressName.ifEmpty {
                    goodsEntity.pressInfo.pressName
                }
                binding.libFrameworkSisypheBookContentLargeProductAuthor.apply {
                    text = if (isShowChildStyle || isShowSearchStyle || isSimpleLineAuthorPress) {
                        buildSpannedString {
                            append(authorName)
                            if (authorName.isNotEmpty() && pressName.isNotEmpty()) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    append(
                                        " ",
                                        ImageSpan(
                                            context,
                                            R.drawable.lib_framework_ic_divide_gray_top_empty,
                                            DynamicDrawableSpan.ALIGN_CENTER
                                        ),
                                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                                    )
                                } else {
                                    append(
                                        " ",
                                        ImageSpan(
                                            context,
                                            R.drawable.lib_framework_ic_divide_gray_bottom_empty,
                                            DynamicDrawableSpan.ALIGN_BOTTOM
                                        ),
                                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                                    )
                                }
                            }
                            append(pressName)
                        }
                    } else {
                        authorName
                    }
                    visibility = if ((isExpired && !isShowChildStyle) || text.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                binding.libFrameworkSisypheBookContentLargeProductPublisher.apply {
                    text = goodsEntity.pressName.ifEmpty {
                        goodsEntity.pressInfo.pressName
                    }
                    visibility = if (isExpired || isShowChildStyle || isShowSearchStyle || text.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }
                //多sku销售价
                val salePrice2Sku = goodsEntity.salePrice
                //售价
                val salePrice = goodsEntity.price
                //价格（默认售价）
                val price = if (goodsEntity.salePrice == 0.0 && goodsEntity.price == 0.0) {
                    goodsEntity.minSalePrice
                } else if (goodsEntity.salePrice == 0.0) {
                    salePrice
                } else {
                    salePrice2Sku
                }

                if (0.0 < price) {
                    if (isExpired) {
                        binding.libFrameworkSisypheBookContentLargeProductMoneySymbol.visibility =
                            View.GONE
                        binding.libFrameworkSisypheBookContentLargeProductMoneyNumber.visibility =
                            View.GONE
                    } else {
                        binding.libFrameworkSisypheBookContentLargeProductMoneySymbol.visibility =
                            View.VISIBLE
                        binding.libFrameworkSisypheBookContentLargeProductMoneyNumber.visibility =
                            View.VISIBLE
                    }

                    binding.libFrameworkSisypheBookContentLargeProductMoneyNumber.apply {
                        text = String.format(Locale.CHINA, "%.2f", price)
                    }
                }

                if (0.0 < goodsEntity.standardPrice) {
                    binding.libFrameworkSisypheBookContentLargeProductPricing.apply {
                        text = String.format(Locale.CHINA, "¥%.2f", goodsEntity.standardPrice)
                        visibility = if (isExpired) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                }

                binding.libFrameworkSisypheBookContentLargeProductPricing.apply {
                    paint?.flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
                    paint?.isAntiAlias = true
                }

                binding.libFrameworkSisypheBookContentLargeProductPricing.apply {
                    visibility =
                        if (goodsEntity.salePrice == goodsEntity.standardPrice || goodsEntity.standardPrice == 0.0 || isExpired) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                }
            }

            3 -> {
                /* 文创 */
                binding.libFrameworkSisypheBookContentLargeProductAuthor.visibility = View.GONE
                binding.libFrameworkSisypheBookContentLargeProductPublisher.visibility = View.GONE
                binding.libFrameworkSisypheBookContentLargeProductPricing.visibility = View.GONE

                if (goodsEntity.minSalePrice == goodsEntity.minStandardPrice || isExpired) {
                    binding.libFrameworkSisypheBookContentLargeProductPricing.visibility = View.GONE
                } else {
                    binding.libFrameworkSisypheBookContentLargeProductPricing.apply {
                        visibility = View.GONE
                        text = String.format(Locale.CHINA, "¥%.2f", goodsEntity.minStandardPrice)
                        paint?.flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
                        paint?.isAntiAlias = true//抗锯齿
                    }
                }

                if (goodsEntity.minSalePrice >= goodsEntity.maxSalePrice) {
                    binding.libFrameworkSisypheBookContentLargeProductMoneyNumber.apply {
                        text = String.format(Locale.CHINA, "%.2f", goodsEntity.minSalePrice)
                        visibility = if (isExpired) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                } else {
                    binding.libFrameworkSisypheBookContentLargeProductMoneyNumber.apply {
                        text = String.format(Locale.CHINA, "%.2f-%.2f", goodsEntity.minSalePrice, goodsEntity.maxSalePrice)
                        visibility = if (isExpired) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                }
            }
        }

        //搜索情况下的文创
        binding.libFrameworkSisypheBookContentLargeProductName.post {
            if (isShowSearchStyle && goodsEntity.spuType == 3 && binding.libFrameworkSisypheBookContentLargeProductName.lineCount > 1) {
                binding.libFrameworkSisypheBookContentLargeProductPrice.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        topToBottom =
                            R.id.lib_framework_sisyphe_book_content_large_product_title_container
                        topMargin = 12.roundPx()
                    }
                }
                binding.libFrameworkSisypheBookContentLargeProductTagContainer.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        topToBottom =
                            R.id.lib_framework_sisyphe_book_content_large_product_price
                        bottomToBottom = LayoutParams.UNSET
                    }
                }

                specialLayoutBlock?.invoke(
                    binding.libFrameworkSisypheBookContentLargeProductName.lineCount,
                    false
                )
            } else if (isShowSearchStyle) {
                binding.libFrameworkSisypheBookContentLargeProductTagContainer.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        topToBottom = LayoutParams.UNSET
                        bottomToBottom = LayoutParams.PARENT_ID
                    }
                }
                binding.libFrameworkSisypheBookContentLargeProductPrice.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        topToBottom = LayoutParams.UNSET
                        bottomToTop =
                            R.id.lib_framework_sisyphe_book_content_large_product_tag_container
                    }
                }
                specialLayoutBlock?.invoke(
                    binding.libFrameworkSisypheBookContentLargeProductName.lineCount,
                    true
                )
            }
        }

        //预售
        binding.libFrameworkSisypheBookContentLargeProductPresale.apply {
            visibility = if (!isShow2Presale) {
                GONE
            } else if (preSale == 0) {
                GONE
            } else {
                VISIBLE
            }
        }
        // 活动标签
        binding.libFrameworkSisypheBookContentLargeProductFlowLayout.apply {
            if (isShowActivity && !isExpired) {
                ProductActivityUtil.setProductActivities(
                    this,
                    goodsEntity.goodsActivityDTOS
                )
            } else {
                visibility = View.GONE
            }
        }
        //加购
        binding.libFrameworkSisypheBookContentLargeProductCart.apply {
            visibility = if (isShowAddCart && goodsEntity.stationCode.isEmpty()) {
                if (goodsEntity.ifExpired == true || goodsEntity.onSaleStatus == 0 || isExpired || isShowToExchange) {
                    /* 失效||未开售||全部下架||显示去兑换按钮 */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            } else {
                View.GONE
            }
        }
        //去兑换按钮
        binding.libFrameworkSisypheBookContentLargeProductToExchange.apply {
            //  兑换券去使用
            visibility = if (goodsEntity.ifExpired == true || goodsEntity.onSaleStatus == 0 || isExpired || !isShowToExchange) {
                /* 失效||未开售||全部下架||非显示去兑换按钮 */
                View.GONE
            } else {
                View.VISIBLE
            }
            setRepeatClickListener {
                //去兑换
                block.invoke(3, goodsEntity)
            }
        }

        //收藏来源按钮
        binding.libFrameworkSisypheBookContentLargeProductCollectFrom.apply {
            visibility = if (goodsEntity.stationName.isBlank() || goodsEntity.stationCode.isBlank()) {
                binding.libFrameworkSisypheBookContentLargeProductTagContainer.visibility = View.VISIBLE
                View.GONE
            } else {
                binding.libFrameworkSisypheBookContentLargeProductTagContainer.visibility = View.GONE
                View.VISIBLE
            }
            setRepeatClickListener {
                block.invoke(4, goodsEntity)
            }

            if (goodsEntity.stationName.isNotBlank() && goodsEntity.stationCode.isNotBlank()) {
                val data = "从「" + goodsEntity.stationName + "」收藏"
                this.text = data
            }

        }


        //开售状态：暂未开售、预售未开始、即将开售
        binding.libFrameworkSisypheBookContentLargeProductYsText.apply {
            setData(goodsEntity)
            if (isShow2Expired && isExpired) {
                visibility = View.GONE
            }
            setClickBlock { any: Any ->
                if (any is GoodsEntity) {
                    //跳转详情
                    block.invoke(2, any)
                }
                false
            }
            setOnClickShoppingCartListener {
                //加入购物车
                block.invoke(1, goodsEntity)
            }
        }
        /* 下架(已失效) */
        binding.libFrameworkSisypheBookContentLargeProductInvalidTag.apply {
            visibility = if (isShow2Expired && isExpired) {
                /* 是否显示下架标识&&已下架 */
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        /*如果已下架，那么金额符号不显示*/
        if (isShow2Expired && isExpired) {
            binding.libFrameworkSisypheBookContentLargeProductMoneySymbol.visibility = View.GONE
        }


        binding.libFrameworkSisypheBookContentLargeProductCart.setRepeatClickListener {
            //加入购物车
            block.invoke(1, goodsEntity)
        }

        binding.libFrameworkSisypheBookContentLargeProductCount.apply {
            visibility = if (goodsEntity.isCombo) View.VISIBLE else View.GONE
            "共${goodsEntity.comboProductNum}件".also { text = it }
        }
    }
}