package com.sisyphe.market.glue

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.mirror.request.RecordBuyRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.market.dialog.ProductDetailDialog
import com.sisyphe.market.dialog.specSelector.view.SpecSelectorDialog
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.toast

@Route(path = Glue.productDetailDialog)
class ProductDetailDialogGlueImpl : IProductDetailDialogGlue {

    private var context: Context? = null
    private var mFragmentManager: FragmentManager? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun glue(
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        spuCode: String,
        fm: FragmentManager,
        sourceName: String,
        builder: ProductDetailDialogConfig.Builder.() -> Unit
    ) {

        context?.let {
            if (LoginJumpUtils.isLoginJump(it, true)) {
                mFragmentManager = fm
                val config = ProductDetailDialogConfig.Builder().apply(builder).build()

                if (config.goodsEntity?.isCombo == true) {
                    /* 组合商品加入购物车 */
                    addComboShoppingCart(config.goodsEntity!!, config)
                } else {
                    requestProductDetail(spuCode = spuCode, config = config) { goodsEntity ->

                        //除了单规格加入购物车的情况下不隐藏dialog,其余都隐藏
                        if (dialogEntrance != IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART || goodsEntity.skuPrimaryProperty.isNotEmpty() || goodsEntity.existCombo) {
                            mFragmentManager?.dismissLoading()
                        }

                        config.goodsEntity = goodsEntity
                        when (dialogEntrance) {
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                SpecSelectorDialog(
                                    dialogEntrance = dialogEntrance,
                                    spuCode = spuCode,
                                    config,
                                    sourceName = sourceName
                                ).open(fm)
                            }

                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART -> {
                                if (goodsEntity.skuPrimaryProperty.isNotEmpty() || goodsEntity.existCombo) {
                                    /* 有销售属性 */
                                    when (dialogEntrance) {
                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART -> {
                                            SpecSelectorDialog(
                                                dialogEntrance = dialogEntrance,
                                                spuCode = spuCode,
                                                config,
                                                sourceName = sourceName
                                            ).open(fm)
                                        }

                                        else -> {
                                            ProductDetailDialog(
                                                dialogEntrance = dialogEntrance,
                                                spuCode = spuCode,
                                                config,
                                                sourceName = sourceName
                                            ).open(fm)
                                        }
                                    }
                                } else {
                                    addShoppingCart(
                                        dialogEntrance = dialogEntrance,
                                        spuCode = spuCode,
                                        config = config,
                                        goodsEntity = goodsEntity
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


    }

    /**
     * 组合商品加入购物车
     */
    private fun addComboShoppingCart(goodsEntity: GoodsEntity, config: ProductDetailDialogConfig) {
        mFragmentManager?.showLoading()
        val shoppingCartViewModel = config.shoppingCartViewModel
        require(null != shoppingCartViewModel) {
            "shoppingCartViewModel 不能为空"
        }
        val comboEntity = goodsEntity.comboGroupList.firstOrNull()
        val params = CartExecuteCommandRequest(
            goodsList = arrayListOf(
                CartExecuteCommandRequest.CartExecuteCommandGoods(
                    skuCode = comboEntity?.comboCode ?: "",
                    spuCode = comboEntity?.comboCode ?: "",
                    quantity = 1,
                    skuActivityTypeEnum = CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS,
                    comboDetail = arrayListOf<CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail>().apply {
                        goodsEntity.comboGroupList.forEach {
                            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck } ?: it.comboGroupDetails.getOrNull(0)
                            val cartEntity = CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail(
                                comboName = "",
                                optionalNum = it.optionalNum,
                                spuCode = targetEntity?.spuCode ?: "",
                                comboGroupName = it.comboGroupName,
                                comboCode = it.comboCode,
                                skuCode = targetEntity?.skuCode ?: "",
                                comboGroupCode = it.comboGroupCode
                            )
                            add(cartEntity)
                        }
                    },
                    activityCode = config.activityCode,
                )
            )
        )
        shoppingCartViewModel?.cartExecuteCommand(params)?.observeForever { response ->
            response.response?.let {
                config.onAddShoppingCartListener(true, it.data?.productAmount ?: 0)
            } ?: response.errorResponse?.let {
                config.onAddShoppingCartListener(false, 0)
            }
            mFragmentManager?.dismissLoading()
        }
    }

    /**
     * 加入购物车
     */
    private fun addShoppingCart(
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        spuCode: String,
        config: ProductDetailDialogConfig,
        goodsEntity: GoodsEntity
    ) {
        /* 无销售属性 */
        if (0 == goodsEntity.spuPublishStatus || 0 == goodsEntity.onSaleStatus) {
            context?.toast("商品暂不支持购买")
            mFragmentManager?.dismissLoading()
        } else {
            when (goodsEntity.spuStatus) {
                1 -> {
                    context?.toast("商品已下架")
                    mFragmentManager?.dismissLoading()
                }

                2 -> {
                    context?.toast("商品已售罄")
                    mFragmentManager?.dismissLoading()
                }

                3 -> {
                    context?.toast("商品已删除")
                    mFragmentManager?.dismissLoading()
                }

                else -> {
                    val skuEntity = (goodsEntity.skus.find { skuEntity -> skuEntity.skuCode == goodsEntity.displaySkuCode })
                        ?: (goodsEntity.goodsAggList.find { skuEntity -> skuEntity.skuCode == goodsEntity.displaySkuCode })

                    if (skuEntity?.advanceSale != 1) {
                        requestAddShoppingCart(
                            skuCode = goodsEntity.displaySkuCode,
                            spuCode = spuCode,
                            config = config,
                        )
                    } else {
                        requestGoodsPresale(
                            skuCode = goodsEntity.displaySkuCode,
                            spuCode = spuCode,
                            config = config,
                        )
                    }
                    if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART) {
                        skuEntity?.let { addCartStatistics(goodsEntity, it, dialogEntrance) }
                    }
                }
            }
        }
    }

    /**
     * 加入购物车埋点
     */
    private fun addCartStatistics(goodsEntity: GoodsEntity, skuEntity: SkuEntity, dialogEntrance: IProductDetailDialogGlue.DialogEntrance) {
        var authorCodes = ""
        var authorNames = ""
        goodsEntity.authorAdapter.forEach { authorBean ->
            authorCodes = "$authorCodes${authorBean.authorCode}|"
            authorNames = "$authorNames${authorBean.authorName}|"
        }
        authorCodes = if (authorCodes.isNotEmpty()) authorCodes.substring(0, authorCodes.length - 1) else ""
        authorNames = if (authorNames.isNotEmpty()) authorNames.substring(0, authorNames.length - 1) else ""
    }

    /**
     * 请求商品信息
     */
    private fun requestProductDetail(spuCode: String, config: ProductDetailDialogConfig, block: (GoodsEntity) -> Unit) {
        mFragmentManager?.showLoading()
        val productViewModel = config.productViewModel
        productViewModel?.getProductDetail2Spec(
            ProductDetailRequest(
                spuCode = spuCode,
                stationCode = config.stationCode,
                displayChannel = config.displayChannel
            )
        )?.observeForever { response ->
            response.response?.let {
                block(it.data)
            } ?: response.errorResponse?.let {
                mFragmentManager?.dismissLoading()
            }
        }
    }

    /**
     * 请求商品预售信息
     */
    private fun requestGoodsPresale(
        skuCode: String,
        spuCode: String,
        config: ProductDetailDialogConfig,
    ) {
        val shoppingCartViewModel = config.shoppingCartViewModel
        shoppingCartViewModel?.getPresaleGoodsList(spuCode)?.observeForever {
            it.response?.let { response ->
                when (response.data.advanceStatus) {
                    3, 4 -> {
                        context?.toast("商品状态异常")
                        mFragmentManager?.dismissLoading()
                    }

                    1 -> {
                        context?.toast("预售未开始")
                        mFragmentManager?.dismissLoading()
                    }

                    else -> {
                        if (response.data.presentAdvanceStock <= 0) {
                            context?.toast("商品已售罄")
                            mFragmentManager?.dismissLoading()
                        } else {
                            requestAddShoppingCart(
                                skuCode = skuCode,
                                spuCode = spuCode,
                                config = config,
                            )
                        }
                    }
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 请求加入购物车
     */
    private fun requestAddShoppingCart(
        skuCode: String,
        spuCode: String,
        config: ProductDetailDialogConfig,
    ) {
        val shoppingCartViewModel = config.shoppingCartViewModel
        require(null != shoppingCartViewModel) {
            "shoppingCartViewModel 不能为空"
        }
        shoppingCartViewModel?.cartExecuteCommand(
            CartExecuteCommandRequest(
                goodsList = mutableListOf(
                    CartExecuteCommandRequest.CartExecuteCommandGoods(
                        skuCode = skuCode,
                        spuCode = spuCode,
                        quantity = 1,
                        activityCode = config.activityCode,
                    )
                )
            )
        )?.observeForever { response ->
            response.response?.let {
                config.onAddShoppingCartListener(true, it.data?.productAmount ?: 0)
                config.mirrorViewModel?.addGoodsTypeRecord(
                    RecordBuyRequest(
                        quantity = 1,
                        spuCode = spuCode,
                        stationCode = config.stationCode
                    )
                )
            } ?: response.errorResponse?.let {
                config.onAddShoppingCartListener(false, 0)
            }
            mFragmentManager?.dismissLoading()
        }
    }
}