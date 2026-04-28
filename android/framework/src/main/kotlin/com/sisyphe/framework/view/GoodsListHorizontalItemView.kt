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
import com.sisyphe.framework.databinding.LibFrameworkViewGoodsHorizontalBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表纵向-通用ItemView
 */
@AndroidEntryPoint
class GoodsListHorizontalItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding =
        LibFrameworkViewGoodsHorizontalBinding.inflate(LayoutInflater.from(context), this, true)

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private var goodsEntity: GoodsEntity? = null

    private var sourceName: String = ""

    /**
     * @param - ClickType类型
     * @param - GoodsEntity
     * @result - Boolean是否执行当前操作
     */
    private var clickBlock: ((ClickType, GoodsEntity) -> Boolean)? = null

    private var fragmentManager: FragmentManager? = null
    private var mirrorViewModel: MirrorViewModel? = null
    private var productViewModel: ProductViewModel? = null
    private var shoppingCartViewModel: ShoppingCartViewModel? = null

    //书封圆角
    private var bookRadius = 0f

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
    private var isShow2AddCart = false


    init {
        ARouter.getInstance().inject(this)
    }

    fun setWidthWeight(widthWeight: Float, heightWeight: Float) {
        binding.libFrameworkViewGoodsHorizontalPickProductCover.apply {
            setWeight(widthWeight, heightWeight)
        }
    }


    @SuppressLint("SetTextI18n")
    fun setData(goodsEntity: GoodsEntity) {
        this.goodsEntity = goodsEntity

        binding.libFrameworkViewGoodsHorizontalPickProductContentSmall.apply {
            isShowSpecialTag(isSpecialTag)
            isShowPresace(isShow2Presale)
            isShowNewTime(isShowNewTime)
            isShowAddCart(isShow2AddCart)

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
//                                                skuBottomSheetGlue.glue(
//                                                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                                    spuCode = goodsEntity.spuCode,
//                                                    sourceName = sourceName,
//                                                    fm = fragmentManager
//                                                ) {
//                                                    setProductViewModel(productViewModel)
//                                                    setShoppingCartViewModel(shoppingCartViewModel)
//                                                    setMirrorViewModel(mirrorViewModel)
//                                                    setOnAddShoppingCartListener { aBoolean, count ->
//                                                        if (aBoolean) {
//                                                            context?.toast("已加入购物车")
//                                                        } else {
//                                                            context?.toast("加入购物车失败")
//                                                        }
//                                                    }
//                                                }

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
//                                                skuBottomSheetGlue.glue(
//                                                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
//                                                    spuCode = goodsEntity.spuCode,
//                                                    sourceName = sourceName,
//                                                    fm = fragmentManager
//                                                ) {
//                                                    setProductViewModel(productViewModel)
//                                                    setShoppingCartViewModel(shoppingCartViewModel)
//                                                    setMirrorViewModel(mirrorViewModel)
//                                                }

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
                }
            })
        }

        binding.libFrameworkViewGoodsHorizontalPickProductCover.apply {
            val tag = if (tag == null) null else (tag as String)
            if (tag != goodsEntity.appImgUrl) {
                this.tag = goodsEntity.appImgUrl
                //设置图片
                setImageUrl(
                    url = goodsEntity.appImgUrl,
                    spuType = goodsEntity.spuType, //0书1非书
                    placeDrawableRes = R.mipmap.lib_framework_pld_angle,
                    errorDrawableRes = R.mipmap.lib_framework_pld_angle
                )
            }
            //商城-文创及分类楼层，运营标签：人气、新品（标签已处理）
            goodsEntity.spuSubjectTag?.let {
                setShowOperateTag(
                    isShow = true,
                    tagBean = it
                )
            }
            setShadowCoverRadius(bookRadius)
        }

        // 商城首页-筛选分类-显示商品标签
        if (goodsEntity.operatorAdvertise == null || "" == goodsEntity.operatorAdvertise) {
            binding.libFrameworkViewGoodsHorizontalPickProductLabelModel.visibility = View.GONE
        } else {
            binding.libFrameworkViewGoodsHorizontalPickProductLabelModel.visibility = View.VISIBLE
            binding.libFrameworkViewGoodsHorizontalPickProductLabel.text = goodsEntity.operatorAdvertise
        }

        isEnabled = goodsEntity.ifExpired != true

        jumpPage(goodsEntity)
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

    /**
     * 设置书封圆角
     */
    fun setRadius(bookRadius: Float) {
        this.bookRadius = bookRadius
    }

    fun setShadow(isLeft: Boolean, isTop: Boolean, isRight: Boolean, isBottom: Boolean) {
        binding.libFrameworkViewGoodsHorizontalPickProductCover.apply {
            isShowLeftShadow(isLeft)
            isShowTopShadow(isTop)
            isShowRightShadow(isRight)
            isShowBottomShadow(isBottom)
        }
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
    }

    /**
     * 是否显示加购按钮
     */
    fun isShowAddCart(isShow: Boolean) {
        isShow2AddCart = isShow
    }

    fun setShadowModel(model: Int) {
        binding.libFrameworkViewGoodsHorizontalPickProductCover.setShadowModel(model)
    }

    private fun jumpPage(item: GoodsEntity) {
        val spuCode = item.spuCode
        setOnClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                isGift = 1 == item.openSearch
            )
        }
    }


    /**
     * 点击回调类型
     */
    enum class ClickType(value: Int, describe: String) {
        TYPE_ADD_CART(0, "加入购物车"),
        TYPE_GO_DETAIL(1, "查看详情"),
    }

}