package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewGoodsVerticalBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表纵向-通用ItemView
 */
@AndroidEntryPoint
class GoodsListVerticalItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewGoodsVerticalBinding.inflate(LayoutInflater.from(context), this, true)

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private var goodsEntity: GoodsEntity? = null

    private var fragmentManager: FragmentManager? = null

    private var productViewModel: ProductViewModel? = null

    private var shoppingCartViewModel: ShoppingCartViewModel? = null

    private var mirrorViewModel: MirrorViewModel? = null

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    /**
     * @param - ClickType类型
     * @param - GoodsEntity
     * @result - Boolean是否执行当前操作
     */
    private var clickBlock: ((ClickType, GoodsEntity) -> Boolean)? = null

    private var longClickBlock: ((ClickType, GoodsEntity) -> Boolean)? = null

    /**
     * 是否是客态(不显示预售标签，我的收藏中使用)
     */
    private var isCustomer: Boolean = false

    /**
     * 是否显示运营广告
     */
    private var isShowAdv: Boolean = false

    /**
     * 是否显示版本
     */
    private var isShowVersion: Boolean = false

    /**
     * 是否显示营销活动
     */
    private var isShowActivity: Boolean = true

    private var bookCardElevation: Float = 8f.px()

    private var isCustom = false

    private var customWidth = 120.px()

    private var customRadius = 6.px()

    /**
     * 是否文创分类显示大图
     */
    private var isCulturalLargeCover = false

    /**
     * 是否显示儿童样式
     */
    private var isShowChildStyle: Boolean = false

    /**
     * 是否显示搜索
     */
    private var isShowSearchStyle: Boolean = false

    /**
     * 是否显示已下架标识
     */
    private var isShowHaltSales: Boolean = false

    /**
     * 是否显示去兑换按钮
     */
    private var isShowToExchange: Boolean = false

    /**
     * 是否显示补货中
     */
    private var isReplenishment: Boolean = false

    /**
     * 是否显示年龄标识
     */
    private var isShowAge: Boolean = false

    /**
     * 是否显示预售
     */
    private var isShowPresale: Boolean = false

    /**
     * 是否显示运营标签（新品、人气）
     */
    private var isShowOperateTag = false

    /**
     * 是否显示运营标签（新品、人气）
     */
    private var isSpecialTag = false

    init {
        ARouter.getInstance().inject(this)
    }

    fun setCustom(isCustom: Boolean, customWidth: Float, customRadius: Float) {
        this.isCustom = isCustom
        this.customWidth = customWidth
        this.customRadius = customRadius
    }

    @SuppressLint("SetTextI18n")
    fun setData(goodsEntity: GoodsEntity) {
        if (goodsEntity.ifSoldOut != null && goodsEntity.ifSoldOut!! && isReplenishment) {
            binding.libFrameworkViewGoodsVerticalSoldout.visibility = View.VISIBLE
        } else {
            binding.libFrameworkViewGoodsVerticalSoldout.visibility = View.GONE
        }
        this.goodsEntity = goodsEntity
        val isExpired = 0 == goodsEntity.spuPublishStatus
        //封面
        binding.libFrameworkViewGoodsVerticalCover.apply {
            if (goodsEntity.spuType == 1) {
                setOnLongClickListener {
                    //跳转找相似
                    JumpSimilarityUtil.jumpPage2Animation(
                        context = context,
                        animationView = it,
                        sharedElement = it,
                        spuCode = goodsEntity.spuCode,
                        appShowName = goodsEntity.spuName,
                        imageUrl = goodsEntity.appImgUrl
                    )
                    true
                }
            }
            setRepeatClickListener {
                binding.root.performClick()
            }
            if (isCulturalLargeCover && isCustom) {
                setBookRatio(1.0f)
                setBookRadius(customRadius)
                radius = customRadius
                setBookWidth(0.px())
                layoutParams = LayoutParams(customWidth.toInt(), LayoutParams.WRAP_CONTENT)
                (layoutParams as LayoutParams).topMargin = (-6).roundPx()
            } else if (isCustom) {
                layoutParams = if (goodsEntity.spuType == 1) {
                    setBookRatioRadius(ratio = 1.5125f, radius = customRadius)
                    LayoutParams(customWidth.toInt(), LayoutParams.WRAP_CONTENT)
                } else {
                    setBookRatioRadius(ratio = 1.1818f, radius = customRadius)
                    LayoutParams(customWidth.toInt(), LayoutParams.WRAP_CONTENT)
                }
                (layoutParams as LayoutParams).topMargin = 0.roundPx()
                radius = customRadius
                setBookWidth(0.px())
                setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP)
            } else if (isCulturalLargeCover) {
                setBookRatio(1.0f)
                setBookRadius(4.px())
                radius = 4.px()
                setBookWidth(0.px())
                layoutParams = LayoutParams(120.roundPx(), LayoutParams.WRAP_CONTENT)
                (layoutParams as LayoutParams).topMargin = (-6).roundPx()
            } else if (isShowChildStyle) {
                setBookRatio(1.1818f)
                setBookRadius(8.px())
                radius = 8.px()
                setBookWidth(0.px())
                layoutParams = LayoutParams(104.roundPx(), LayoutParams.WRAP_CONTENT)
                (layoutParams as LayoutParams).topMargin = 0.roundPx()
                setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP)
            } else if (isShowSearchStyle) {
                setBookRatio(1.5125f)
                setBookRadius(4.px())
                radius = 4.px()
                setBookWidth(0.px())
                layoutParams = LayoutParams(80.roundPx(), LayoutParams.WRAP_CONTENT)
                (layoutParams as LayoutParams).topMargin = 0.roundPx()
            } else {
                setBookRatio(1.5125f)
                setBookRadius(4.px())
                radius = 4.px()
                setBookWidth(0.px())
                layoutParams = LayoutParams(96.roundPx(), LayoutParams.WRAP_CONTENT)
                (layoutParams as LayoutParams).topMargin = 0.roundPx()

            }
            cardElevation = bookCardElevation
            setShowPresale(goodsEntity.spuAdvanceSale > 0 && !isCustomer && !isExpired && isShowPresale)

            val localUrl = if (isShowChildStyle) {
                R.mipmap.lib_framework_ic_book_default
            } else {
                R.mipmap.lib_framework_new_book_pld
            }

            if (isExpired) {
                setImageUrl(
                    url = "",
                    localDrawableRes = null,
                    spuType = goodsEntity.spuType,
                    placeDrawableRes = localUrl,
                    errorDrawableRes = localUrl
                )
            } else {
                setImageUrl(
                    url = goodsEntity.appImgUrl,
                    localDrawableRes = null,
                    spuType = goodsEntity.spuType,
                    placeDrawableRes = localUrl,
                    errorDrawableRes = localUrl
                )
            }
            if (!isShowChildStyle) {
                setShowStyleTwo(spuType = goodsEntity.spuType, isCustom = isCustom)
            }

            // 处理运营标签
            goodsEntity.spuSubjectTag?.let { setShowOperateTag(isShow = isShowOperateTag, tagBean = it) }
        }
        //标签
        /* 年龄标签 */
        binding.libFrameworkViewGoodsVerticalAge.apply {
            visibility =
                if (isShowAge && isShowChildStyle && goodsEntity.minAge != null && goodsEntity.maxAge != null) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            if (goodsEntity.minAge != null && goodsEntity.maxAge != null) {
                text = if (goodsEntity.minAge == goodsEntity.maxAge) {
                    "${
                        if ((goodsEntity.maxAge ?: 0) > 12) {
                            "12+"
                        } else {
                            goodsEntity.maxAge
                        }
                    }岁"
                } else {
                    "${goodsEntity.minAge}-${
                        if ((goodsEntity.maxAge ?: 0) > 12) {
                            "12+"
                        } else {
                            goodsEntity.maxAge
                        }
                    }岁"
                }
            }
        }
        binding.libFrameworkViewGoodsVerticalCoverLabel.apply {
            val mLayoutParams = layoutParams
            layoutParams = if (isShowChildStyle) {
                mLayoutParams.width = 88.roundPx()
                mLayoutParams.height = LayoutParams.WRAP_CONTENT
                mLayoutParams
            } else if (isShowSearchStyle) {
                mLayoutParams.width = 64.roundPx()
                mLayoutParams.height = LayoutParams.WRAP_CONTENT
                mLayoutParams
            } else {
                mLayoutParams.width = 80.roundPx()
                mLayoutParams.height = LayoutParams.WRAP_CONTENT
                mLayoutParams
            }
        }
        /* 运营广告 */
        val advName = goodsEntity.operatorAdvertise
        if (!advName.isNullOrEmpty() && isShowAdv && !isExpired) {
            binding.libFrameworkViewGoodsVerticalAdvModel.visibility = View.VISIBLE
            binding.libFrameworkViewGoodsVerticalAdv.text = advName
        } else {
            binding.libFrameworkViewGoodsVerticalAdvModel.visibility = View.GONE
        }

        /* 版本信息 */
        val versionName = goodsEntity.pressPublishDate
        if (versionName.isNotEmpty() && isShowVersion && !isExpired) {
            binding.libFrameworkViewGoodsVerticalVersion.visibility = View.VISIBLE
            binding.libFrameworkViewGoodsVerticalVersion.text = "${versionName}出版"
        } else {
            binding.libFrameworkViewGoodsVerticalVersion.visibility = View.GONE
        }

        //内容
        binding.libFrameworkViewGoodsVerticalContentLarge.apply {
            isShowPresale(true)
            isShowCulturePriceInterval(false)
            isShowExpired(isShowHaltSales)
            isShowAddCart(true)
            isShowChildStyle(isShowChildStyle)
            isShowSearchStyle(isShowSearchStyle)
            isShowSimpleLineAuthorPress(false)
            isShowToExchange(isShowToExchange)
            isShowSpecialTag(isSpecialTag)
            // 需要处理文创布局
            updateSearchSpecialLayout { lineCount, isMultiplex ->
                binding.libFrameworkViewGoodsVerticalContentLarge.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        if (lineCount > 1 && !isMultiplex) {
                            height = LayoutParams.WRAP_CONTENT
                            bottomToBottom = LayoutParams.UNSET
                        } else {
                            height = 0
                            bottomToBottom = R.id.lib_framework_view_goods_vertical_cover
                        }
                    }
                }
                binding.libFrameworkViewGoodsVerticalRoot.apply {
                    if (lineCount > 1) {
                        this.setPadding(4.roundPx(), 0, 12.roundPx(), 12.roundPx())
                    } else {
                        this.setPadding(4.roundPx(), 0, 12.roundPx(), 0)
                    }
                }
            }
            update(goodsEntity = goodsEntity, block = { serviceType, goodsEntity ->
                if (serviceType == 1) {
                    //加入购物车
                    if (clickBlock?.invoke(ClickType.TYPE_ADD_CART, goodsEntity) == true) {
                        if (LoginJumpUtils.isLoginJump(context, true)) {
                            if (goodsEntity.ifExpired == true) {
                                context.toast("商品已下架")
                            } else {
                                fragmentManager?.let { fragmentManager ->
                                    productViewModel?.let { productViewModel ->
                                        shoppingCartViewModel?.let { shoppingCartViewModel ->
                                            mirrorViewModel?.let { mirrorViewModel ->
                                                GaugeSelectorDialog().open(
                                                    fragmentManager,
                                                    spuCode = goodsEntity.spuCode,
                                                    usageChannel = "CART",
                                                    onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                                        override fun onAddShoppingCartListener(
                                                            isSuccess: Boolean,
                                                            count: Int
                                                        ) {
                                                            if (isSuccess) {
                                                                context?.toast("已加入购物车")
                                                            } else {
                                                                context?.toast("加入购物车失败")
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (serviceType == 2) {
                    //跳转商品详情
                    if (clickBlock?.invoke(ClickType.TYPE_GO_DETAIL, goodsEntity) == true) {
                        jumpGoodsDetails(
                            spuCode = goodsEntity.spuCode,
                            sourceFrom = sourceName
                        )
                    }
                } else if (serviceType == 3) {
                    //去兑换
                    if (clickBlock?.invoke(ClickType.TYPE_ADD_CART, goodsEntity) == true) {
                        if (LoginJumpUtils.isLoginJump(context, true)) {
                            if (goodsEntity.ifExpired == true) {
                                context.toast("商品已下架")
                            } else {
                                fragmentManager?.let { fragmentManager ->
                                    productViewModel?.let { productViewModel ->
                                        shoppingCartViewModel?.let { shoppingCartViewModel ->
                                            mirrorViewModel?.let { mirrorViewModel ->
                                                GaugeSelectorDialog().open(
                                                    fragmentManager,
                                                    spuCode = goodsEntity.spuCode,
                                                    usageChannel = "EXCHANGE",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (serviceType == 4) {
                    //从逛店收藏
                    jumpShopAroundGoodsDetails(stationCode = goodsEntity.stationCode, spuCode = goodsEntity.spuCode, from = "我的收藏")
                }
            })
        }
        isEnabled = goodsEntity.ifExpired != true

        binding.root.setOnLongClickListener {
            longClickBlock?.invoke(ClickType.TYPE_ADD_CART, goodsEntity)
            true
        }

        binding.root.setRepeatClickListener {
            if (goodsEntity.stationCode.isNotBlank() && goodsEntity.stationName.isNotBlank()) {
                jumpShopAroundGoodsDetails(spuCode = goodsEntity.spuCode, stationCode = goodsEntity.stationCode, from = "我的收藏")
            } else {
                if (clickBlock?.invoke(ClickType.TYPE_GO_DETAIL, goodsEntity) == true) {
                    jumpGoodsDetails(
                        spuCode = goodsEntity.spuCode,
                        sourceFrom = sourceName
                    )
                }
            }
        }
    }

    /**
     * 设置点击回调
     * @param clickBlock 点击回调
     * @param fragmentManager 如果不传，点击购物车只会回调
     * @param productViewModel 如果不传，点击购物车只会回调
     */
    fun setClickBlock(
        fragmentManager: FragmentManager? = null,
        productViewModel: ProductViewModel? = null,
        shoppingCartViewModel: ShoppingCartViewModel? = null,
        clickBlock: (ClickType, GoodsEntity) -> Boolean = { _, _ -> true }
    ) {
        this.clickBlock = clickBlock
        this.fragmentManager = fragmentManager
        this.productViewModel = productViewModel
        this.shoppingCartViewModel = shoppingCartViewModel
    }


    fun setLongClickBlock(
        longClickBlock: (ClickType, GoodsEntity) -> Boolean = { _, _ -> true }
    ) {
        this.longClickBlock = longClickBlock
    }

    /**
     * 设置是否是客态(不显示预售标签，我的收藏中使用)
     */
    fun setIsCustomer(isCustomer: Boolean) {
        this.isCustomer = isCustomer
    }

    /**
     * 设置是否显示运营广告
     */
    fun setIsShowAdv(isShowAdv: Boolean) {
        this.isShowAdv = isShowAdv
        if (!isShowAdv) {
            binding.libFrameworkViewGoodsVerticalAdvModel.visibility = View.GONE
        }
    }

    /**
     * 设置是否显示运营广告
     */
    fun setIsShowVersion(isShowVersion: Boolean) {
        this.isShowVersion = isShowVersion
        if (!isShowVersion) {
            binding.libFrameworkViewGoodsVerticalVersion.visibility = View.GONE
        }
    }

    /**
     * 设置是否显示营销活动
     */
    fun setIsShowActivity(isShowActivity: Boolean) {
        this.isShowActivity = isShowActivity
        binding.libFrameworkViewGoodsVerticalContentLarge.apply {
            setIsShowActivity(isShowActivity)
        }
    }

    /**
     * 设置是否显示预售
     */
    fun setIsShowPresale(isShowPresale: Boolean) {
        this.isShowPresale = isShowPresale
    }

    /**
     * 是否显示运营标签（新品、人气）
     */
    fun setIsShowOperateTag(isShow: Boolean) {
        isShowOperateTag = isShow
    }

    /**
     *是否显示特色商品标签（西西弗出品、独家文创、独家渠道）
     */
    fun setIsShowSpecialTag(isShow: Boolean) {
        isSpecialTag = isShow
    }

    fun setIsReplenishment(isReplenishment: Boolean) {
        this.isReplenishment = isReplenishment
    }

    fun setBookCardElevation(cardElevation: Float) {
        bookCardElevation = cardElevation
    }

    /**
     * 设置是否显示已下架
     */
    fun setIsShowHaltSales(isShowHaltSales: Boolean) {
        this.isShowHaltSales = isShowHaltSales
        goodsEntity?.let {
            setData(it)
        }
    }

    /**
     * 设置是否显示去兑换
     */
    fun setIsShowToExchange(isShowToExchange: Boolean) {
        this.isShowToExchange = isShowToExchange
        goodsEntity?.let {
            setData(it)
        }
    }

    fun setShowChildStyle(isShowChildStyle: Boolean) {
        this.isShowChildStyle = isShowChildStyle
    }

    fun setShowSearchStyle(isShowSearchStyle: Boolean) {
        this.isShowSearchStyle = isShowSearchStyle
    }

    /**
     * 是否文创分类显示大图
     */
    fun setShowCulturalStyle(isShowCulturalStyle: Boolean) {
        this.isCulturalLargeCover = isShowCulturalStyle
    }

    fun setShowAge(isShowAge: Boolean) {
        this.isShowAge = isShowAge
    }

    fun showMore(): View {
        return binding.libFrameworkViewGoodsVerticalContentLarge.showMore()
    }

    /**
     * 设置背景色
     */
    fun setBgColor(bgColor: Int) {
        binding.root.setBackgroundColor(bgColor)
    }

    /**
     * 设置背景色
     */
    fun setBackground(rid: Int) {
        binding.root.setBackgroundResource(rid)
    }

    fun setCoverWidthHeight(width: Float) {
        binding.libFrameworkViewGoodsVerticalCover.setBookWidth(width)
    }

    /**
     * 点击回调类型
     */
    enum class ClickType(value: Int, describe: String) {
        TYPE_ADD_CART(0, "加入购物车"),
        TYPE_GO_DETAIL(1, "查看详情"),
    }

}