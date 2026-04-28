package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

abstract class BasePresenter(private val mView: Contract.View?) : Contract.Presenter {

    protected var comProperty: ComProperty = ComProperty()

    protected var mModel: Contract.Model? = null

    protected var config: ProductDetailDialogConfig? = null

    // 设置当前选中SKU信息回调
    private var currentSkuInfoBlock: (() -> Boolean)? = null

    override fun initData(data: MutableMap<String, Any>, property: ComProperty?, isNotRequestData: Boolean?) {
        config = data["config"] as ProductDetailDialogConfig?
        mModel?.initData(data)
    }

    override fun onDismissCallBack() {
        super.onDismissCallBack()
        comProperty.config?.onCancelListener?.invoke()
    }

    /**
     * 跳转订单确认
     */
    protected fun jumpConfirmOrder(
        productBeans: ArrayList<ProductBean>,
        presaleId: String? = null,
        dialogEntrance: DialogEntrance? = null
    ) {
        val aRouter = ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, productBeans)
        presaleId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.PRESALE_ID, it1)
        }

        val address = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_ADDRESS, UserAddressListResponseX.DataBean::class.java)
        address?.addressId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.ADDRESS_ID, it1)
        }
        aRouter.withInt(
            CommonConstant.BundleKey.CONFIRM_FROM, when (dialogEntrance) {
                ENTRANCE_NEWCOMER_ZONE -> 4
                else -> 0
            }
        )
        aRouter.navigation()
        mView?.dismissDialog()
    }

    /**
     * 将 spu 上面的 spuCode、spuType、作者和出版社信息填充到sku上，便于使用
     */
    protected fun recombination(goodsEntity: GoodsEntity) {
        goodsEntity.goodsAggList.forEach {
            it.authorAdapter = goodsEntity.authorAdapter
        }
        goodsEntity.skus.forEach {
            it.spuCode = goodsEntity.spuCode
            it.spuType = goodsEntity.spuType
            it.authorAdapter = goodsEntity.authorAdapter
            it.pressInfo = goodsEntity.pressInfo
        }
    }

    /**
     * 设置组合商品选中和非选中展示样式
     */
    protected fun setComboCheckedStyle(
        isCheck: Boolean,
        comboProductEntity: ProductGroupResponse.ProductGroupEntity? = null,
        normalGoodsEntity: GoodsEntity? = null,
        normalSkuCode: String? = null,
        dialogEntrance: DialogEntrance,
    ) {
        if (isCheck) {
            selectedComboProduct(
                comboProductEntity = comboProductEntity,
                normalGoodsEntity = normalGoodsEntity,
                dialogEntrance = dialogEntrance
            )
        } else {
            unselectedComboProduct(
                normalGoodsEntity = normalGoodsEntity,
                normalSkuCode = normalSkuCode
            )
        }
    }

    /**
     * 选中组合商品
     */
    private fun selectedComboProduct(
        comboProductEntity: ProductGroupResponse.ProductGroupEntity?,
        normalGoodsEntity: GoodsEntity?,
        dialogEntrance: DialogEntrance,
    ) {
        normalGoodsEntity?.let {
            if (it.skuPrimaryProperty.isNotEmpty()) {
                /* 规格选择控件，默认会将无销售属性商品的sku直接返回，会导致界面刷新，所以这里要进行过滤 */
                mView?.setPropertiesSelectData(it, "")
            }
        }
        mView?.setComboProductVisible(View.VISIBLE)
        comboProductEntity?.let { mView?.setComboProductData(it) }
        mView?.setComboAddShoppingAndBuyButtonVisible(View.VISIBLE)
        if (dialogEntrance == ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT &&
            comboProductEntity?.comboPreSaleControl == ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO
        ) {
            mView?.setComboAddShoppingCartButtonVisible(View.VISIBLE)
            mView?.setComboBuyNowButtonVisible(View.VISIBLE)
        } else if (dialogEntrance == ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART || dialogEntrance == ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO) {
            mView?.setComboAddShoppingCartButtonVisible(View.VISIBLE)
            mView?.setComboBuyNowButtonVisible(View.GONE)
        } else {
            mView?.setComboAddShoppingCartButtonVisible(View.GONE)
            mView?.setComboBuyNowButtonVisible(View.VISIBLE)
        }
        mView?.setComboStepVisible(View.VISIBLE)
        mView?.setComboCounterData(
            minCount = 1,
            maxCount = if (CommonConstant.BUY_LIMIT_COUNT >= (comboProductEntity?.stockAmount ?: 0)) {
                comboProductEntity?.stockAmount ?: 0
            } else {
                CommonConstant.BUY_LIMIT_COUNT
            },
            currentCount = 1
        )
        mView?.setNormalProductVisible(View.GONE)
        mView?.setNormalAddShoppingAndBuyButtonVisible(View.GONE)
        mView?.setProductCounterData(visible = View.GONE)
        mView?.setProductActivityViewTag(
            mView.getProductActivityViewTag() ?: mView.getProductActivityViewVisible() ?: View.VISIBLE
        )
        mView?.setProductActivityVisible(visible = View.GONE)
        mView?.setProductLimitViewTag(
            mView.getProductLimitViewTag() ?: mView.getProductLimitViewVisible() ?: View.VISIBLE
        )
        mView?.setProductActivityVisible(visible = View.GONE)
    }

    /**
     * 取消选中组合商品
     */
    private fun unselectedComboProduct(
        normalGoodsEntity: GoodsEntity?,
        normalSkuCode: String?
    ) {
        normalGoodsEntity?.let { mView?.setPropertiesSelectData(it, normalSkuCode ?: "") }
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setNormalAddShoppingAndBuyButtonVisible(View.VISIBLE)
        mView?.setProductCounterData(visible = View.VISIBLE)
        mView?.setComboAddShoppingAndBuyButtonVisible(View.GONE)
        if (mView?.getProductLimitViewTag() != null && mView.getProductLimitViewTag() is Int) {
            mView.setPurchaseLimitVisible(visible = mView.getProductLimitViewTag() as Int)
            mView.setProductLimitViewTag(null)
        }
        if (mView?.getProductActivityViewTag() != null && mView.getProductActivityViewTag() is Int) {
            mView.setProductActivityVisible(visible = mView.getProductActivityViewTag() as Int)
            mView.setProductActivityViewTag(null)
        }
        mView?.setComboProductVisible(View.GONE)
        mView?.setComboStepVisible(View.GONE)
    }

    /**
     * 设置当前Sku部分信息
     */
    protected fun setCurrentSkuInfo() {
        if (currentSkuInfoBlock?.invoke() != false) {
            comProperty.currentSkuCode = comProperty.currentSkuCode.ifEmpty {
                if (!comProperty.config?.skuCode.isNullOrEmpty()) {
                    comProperty.config?.skuCode ?: ""
                } else {
                    comProperty.goodsEntity?.displaySkuCode ?: ""
                }
            }
            if (comProperty.currentSkuCode != comProperty.currentSkuEntity?.skuCode) {
                comProperty.currentSkuEntity = comProperty.goodsEntity?.goodsAggList?.ifEmpty {
                    comProperty.goodsEntity?.skus
                }?.find {
                    it.skuCode == comProperty.currentSkuCode
                } ?: run {
                    /* 如果返回的默认sku没有在列表中找到，就默认取第一个sku */
                    comProperty.goodsEntity?.goodsAggList?.ifEmpty {
                        comProperty.goodsEntity?.skus
                    }?.let {
                        if (it.size > 0) {
                            it.first().apply {
                                comProperty.currentSkuCode = this.skuCode
                            }
                        } else {
                            null
                        }
                    }
                }
                comProperty.currentGoodsType = GoodsType.NORMAL_GOODS
            }
        }
    }

    fun setCurrentSkuInfoBlockBlock(currentSkuInfoBlock: () -> Boolean) {
        this.currentSkuInfoBlock = currentSkuInfoBlock
    }

}