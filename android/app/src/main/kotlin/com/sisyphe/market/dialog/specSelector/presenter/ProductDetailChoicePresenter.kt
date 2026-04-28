package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.market.dialog.specSelector.model.ProductDetailChoiceModel
import com.sisyphe.framework.event.GiftsListEvent

/**
 * 商品详情页-切换规格
 */
class ProductDetailChoicePresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    // 立即购买Presenter
    private var buyNowPresenter = ProductDetailBuyPresenter(mView)

    // 加入购物车Presenter
    private var addShoppingCartPresenter = ProductDetailAddCartPresenter(mView)

    init {
        mModel = ProductDetailChoiceModel(this)
    }

    private fun initView() {
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setAddShoppingCartButtonVisible(View.VISIBLE)
        mView?.setComboAddShoppingAndBuyButtonVisible(View.GONE)
        mView?.setAddShoppingCartButtonStyle(textStr = "加入购物车")
        mView?.setBuyNowButtonStyle(textStr = "立即购买")
    }

    /**********************************View交互*****************************************/
    override fun initData(
        data: MutableMap<String, Any>,
        property: ComProperty?,
        isNotRequestData: Boolean?
    ) {
        super.initData(data = data, property = property, isNotRequestData = isNotRequestData)
        comProperty = if (property != null) {
            property
        } else {
            initView()
            PresenterFunctionTools.getComProperty(
                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                data = data
            )
        }
        buyNowPresenter.apply {
            initData(data, comProperty)
            setFormatButtonStyleBlock { contentStr ->
                formatButtonStyle(contentStr)
                false
            }
            setFormatComboButtonStyleBlock { contentStr ->
                formatComboButtonStyle(contentStr)
                false
            }
            setResetDataBlock {
                resetData()
                false
            }
        }
        addShoppingCartPresenter.apply {
            initData(data, comProperty, true)
            setFormatButtonStyleBlock { _ -> false }
            setFormatComboButtonStyleBlock { false }
            setResetDataBlock { false }
        }
    }

    override fun resetBottomStyle() {
        super.resetBottomStyle()
        buyNowPresenter.resetBottomStyle()
    }

    override fun propertiesSelectCallBack(
        selectTip: String,
        skuState: String,
        priceRange: String,
        inventory: Int,
        skuEntity: SkuEntity?
    ) {
        buyNowPresenter.propertiesSelectCallBack(
            selectTip,
            skuState,
            priceRange,
            inventory,
            skuEntity
        )
    }

    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        buyNowPresenter.productCounterCallBack(count, isActionEditor)
        addShoppingCartPresenter.productCounterCallBack(count, isActionEditor)
    }

    override fun comboPropertiesSelectCallBack(
        isCheck: Boolean,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        buyNowPresenter.comboPropertiesSelectCallBack(isCheck, productGroupEntity)
    }

    override fun setItemGiftListEventCallBack(data: SpecGiftsListEvent) {
        super.setItemGiftListEventCallBack(data)
        addShoppingCartPresenter.setItemGiftListEventCallBack(data)
    }

    override fun setItemGiftListBuyNowEventCallBack(data: SpecGiftsListEvent) {
        super.setItemGiftListBuyNowEventCallBack(data)
        buyNowPresenter.setItemGiftListEventCallBack(data)
    }

    /**
     * 请求计价接口
     */
    override fun requestCalcPrice() {
        mView?.showLoading()
        mModel?.requestCalcPrice(
            comProperty.selectGoodsActivityEntity?.activityCode,
            comProperty.currentSelectGoodsCount,
            comProperty.currentSelectGoodsCode,
            goodsTypeEnum = if (comProperty.currentGoodsType == GoodsType.NORMAL_GOODS) "SKU" else "COMBO",
            activityType = comProperty.selectGoodsActivityEntity?.activityType,
        )
    }

    override fun getCalcPrice(count: String) {
        mView?.dismissLoading()
        mView?.setCalcPrice(count)
    }


    override fun comboCounterCallBack(count: Int, isActionEditor: Boolean) {
        buyNowPresenter.comboCounterCallBack(count, isActionEditor)
    }

    override fun clickBuyNowButtonCallBack() {
        buyNowPresenter.clickBuyNowButtonCallBack()
    }

    override fun clickAddShoppingCartCallBack() {
        addShoppingCartPresenter.clickAddShoppingCartCallBack()
    }

    override fun clickComboBuyNowButtonCallBack() {
        buyNowPresenter.clickComboBuyNowButtonCallBack()
    }

    override fun clickComboAddShoppingCartCallBack() {
        addShoppingCartPresenter.clickComboAddShoppingCartCallBack()
    }

    override fun activitySelectedCallBack(
        goodsActivityEntity: GoodsActivityEntity,
        isHandChoice: Boolean
    ) {
        buyNowPresenter.activitySelectedCallBack(goodsActivityEntity, isHandChoice)
    }

    override fun showActivityInsufficientBack(isSure: Boolean) {
        buyNowPresenter.showActivityInsufficientBack(isSure)
    }

    override fun setGiftListEventCallBack(data: GiftsListEvent) {
        buyNowPresenter.setGiftListEventCallBack(data)
    }

    override fun onDismissCallBack() {
        buyNowPresenter.onDismissCallBack()
    }

    /**********************************Model交互*****************************************/


    /**********************************Presenter业务*****************************************/

    /**
     * 恢复默认数据
     */
    private fun resetData() {
        comProperty.requestActivityDetailOk = false
        comProperty.requestComboOk = false
        comProperty.requestProductOk = false
        comProperty.requestPresaleOk = false
        comProperty.requestLimitOk = false
        comProperty.requestActivityListOk = false

        comProperty.presaleEntity = null
        comProperty.comboProductList.clear()
        comProperty.activityListData = null
        comProperty.currentSkuEntity = null
        comProperty.limitBySkuInfo = null
    }

    /**
     * 设置底部按钮样式
     */
    private fun formatButtonStyle(contentStr: String? = null) {
        ButtonStyleTools.getAddShoppingCartButtonStyle(
            comProperty.currentSkuEntity, comProperty.presaleEntity, comProperty.dialogEntrance
        ) { contentStr1, textColor, backGroundColor, isEnabled, isVisible ->
            mView?.setAddShoppingCartButtonStyle(
                textStr = contentStr1,
                textColor = textColor,
                backGroundColor = backGroundColor,
                isEnabled = isEnabled,
                visible = isVisible
            )
        }
        contentStr?.let {
            comProperty.sureButtonContentStr = it
            mView?.setBuyNowButtonStyle(textStr = it)
        } ?: run {
            ButtonStyleTools.getSureButtonStyle(
                comProperty.currentSkuEntity,
                comProperty.presaleEntity,
                comProperty.activityListData,
                comProperty.dialogEntrance
            ) { contentStr, textColor, backGroundColor, isEnabled ->
                comProperty.sureButtonContentStr = contentStr
                mView?.setBuyNowButtonStyle(
                    textStr = contentStr,
                    textColor = textColor,
                    backGroundColor = backGroundColor,
                    isEnabled = isEnabled
                )
            }
        }
    }

    private fun formatComboButtonStyle(contentStr: String?) {
        contentStr?.let {
            comProperty.comboSureButtonContentStr = contentStr
            mView?.setComboBuyNowButtonStyle(contentStr)
        } ?: run {
            comProperty.currentComboEntity?.let {
                ButtonStyleTools.getComboSureButtonStyle(
                    it,
                    comProperty.dialogEntrance,
                    comProperty.activityListData
                ) { contentStr, textColor, backGroundColor, isEnabled ->
                    comProperty.comboSureButtonContentStr = contentStr
                    mView?.setComboBuyNowButtonStyle(
                        contentStr,
                        textColor,
                        backGroundColor,
                        isEnabled
                    )
                }
            }
        }
    }
}