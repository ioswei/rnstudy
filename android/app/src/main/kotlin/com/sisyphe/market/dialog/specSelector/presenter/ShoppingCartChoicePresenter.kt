package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.gaea.ext.exec.entity.ErrorResponse
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.market.dialog.specSelector.common.SpecSelectorStatisticsUtil
import com.sisyphe.market.dialog.specSelector.model.ProductDetailPurchaseModel

/**
 * 购物车列表-切换规格
 */
class ShoppingCartChoicePresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    // 设置底部按钮样式回调
    private var formatButtonStyleBlock: ((contentStr: String?) -> Boolean)? = null

    init {
        mModel = ProductDetailPurchaseModel(this)
    }

    private fun initView() {
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setAddShoppingCartButtonVisible(View.GONE)
        mView?.setComboAddShoppingAndBuyButtonVisible(View.GONE)
        mView?.setBuyNowButtonStyle(textStr = "确定")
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
                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                data = data
            )
        }
        if (isNotRequestData != true) {
            config?.goodsEntity?.let {
                resetData()
                setProductInfo(it)
            } ?: run { getData() }
        }
    }

    override fun propertiesSelectCallBack(
        selectTip: String,
        skuState: String,
        priceRange: String,
        inventory: Int,
        skuEntity: SkuEntity?
    ) {
        mView?.setNormalProductSelectProperty(selectTip)
        skuEntity?.let {
            comProperty.isSelectAllProperties = true
            mView?.setProductPreferentialTip(isRefreshData = true)
            // 切换的规格非等于当前规格
            if (it.skuCode != comProperty.currentSkuCode) {
                comProperty.currentCount = 1
                comProperty.currentSkuEntity?.count = 1U
                comProperty.currentSpuCode = it.spuCode
                comProperty.currentSkuCode = it.skuCode
                getData()
            } else {
                mView?.setNormalProductData(
                    skuEntity = skuEntity,
                    goodsEntity = comProperty.goodsEntity
                )
            }
        } ?: run {
            comProperty.isSelectAllProperties = false
        }
    }

    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        comProperty.currentCount = count
        comProperty.currentSkuEntity?.count = count.toUInt()
    }

    override fun clickBuyNowButtonCallBack() {
        PresenterFunctionTools.clickBuyNowButtonCallBack(
            comProperty = comProperty,
            mView = mView,
            confirmBlock = { confirmBack() },
            statisticsBlock = { statistics() },
            requestRemindReplenishmentBlock = { spuCode, skuCode ->
                mModel?.requestRemindReplenishment(spuCode, skuCode)
            }
        )
    }

    override fun comboPropertiesSelectCallBack(
        isCheck: Boolean,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        comProperty.currentGoodsType = GoodsType.COMBO_GOODS
        comProperty.currentComboEntity = productGroupEntity
        formatComboButtonStyle()
        setComboCheckedStyle(
            isCheck,
            productGroupEntity,
            comProperty.goodsEntity,
            comProperty.currentSkuCode,
            comProperty.dialogEntrance
        )
    }

    override fun comboCounterCallBack(count: Int, isActionEditor: Boolean) {
        comProperty.currentComboCount = count
    }

    override fun clickComboBuyNowButtonCallBack() {
        statistics()
        confirmBack()
    }

    /**********************************Model交互*****************************************/
    @Suppress("DEPRECATION")
    override fun setProductInfo(goodsEntity: GoodsEntity) {
        recombination(goodsEntity)
        this.comProperty.goodsEntity = goodsEntity
        comProperty.currentSpuCode = goodsEntity.spuCode
        if (goodsEntity.spuStatus == 3) {
            /* 商品已删除 */
            mView?.dismissLoading()
            mView?.dismissDialog()
        } else {
            mView?.showLoading()
            comProperty.requestProductOk = true
            comProperty.requestComboOk = true
            // 后端支持购物车切换规格为组合商品比较困难，暂时取消逻辑，后期需要再开放
            val isSupportCombo = false
            if (isSupportCombo) getComboData() else getDataOk()
        }
    }

    override fun setComboDataInfo(
        data: ArrayList<ProductGroupResponse.ProductGroupEntity>?,
        errorResponse: ErrorResponse?
    ) {
        comProperty.comboProductList.apply {
            clear()
            data?.let { addAll(it) }
        }
        mView?.setComboSelectData(comProperty.comboProductList)
        mView?.setNormalProductData(comboList = comProperty.comboProductList)
        comProperty.requestComboOk = true
        getDataOk()
    }

    override fun setPresaleDetailInfo(data: PreSaleEntity?, errorResponse: ErrorResponse?) {
        PresenterFunctionTools.setPresaleDetailInfo(
            data = data, errorResponse = errorResponse,
            comProperty = comProperty, mView = mView,
            getDataOkBlock = { getDataOk() }
        )
    }

    override fun setPurchaseLimitInfo(
        data: QueryPurchaseLimitBySkuResponse.DataBean?,
        errorResponse: ErrorResponse?
    ) {
        PresenterFunctionTools.setPurchaseLimitInfo(
            data = data, errorResponse = errorResponse,
            comProperty = comProperty, mView = mView,
            getDataOkBlock = { getDataOk() }
        )
    }

    /**********************************Presenter业务*****************************************/
    private fun getData() {
        mView?.showLoading()
        resetData()
        comProperty.requestProductOk = false
        mModel?.getProductInfo(
            spuCode = comProperty.currentSpuCode,
            stationCode = comProperty.config?.stationCode,
            displayChannel = comProperty.config?.displayChannel
        )
    }

    /**
     * 获取组合商品数据
     */
    private fun getComboData() {
        comProperty.requestComboOk = false
        mModel?.requestComboList(
            spuCode = comProperty.currentSpuCode,
            skuCode = comProperty.currentSkuCode
        )
    }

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

        comProperty.selectGoodsActivityEntity = null
        comProperty.presaleEntity = null
        comProperty.comboProductList.clear()
        comProperty.activityListData = null
        comProperty.currentSkuEntity = null
        comProperty.limitBySkuInfo = null
    }

    private fun getDataOk() {
        PresenterFunctionTools.getDataOkForChoice(
            comProperty = comProperty,
            mView = mView,
            setCurrentSkuInfoBlock = { setCurrentSkuInfo() },
            getPurchaseLimitBlock = { getPurchaseLimit() },
            getPresaleDetailBlock = { getPresaleDetail() },
            setViewDataBlock = { setViewData() },
        )
    }

    /**
     * 获取预售详情信息
     */
    private fun getPresaleDetail() {
        comProperty.requestPresaleOk = false
        mModel?.requestPresaleDetail(spuCode = comProperty.currentSpuCode)
    }

    /**
     * 获取限购信息
     */
    private fun getPurchaseLimit() {
        comProperty.requestLimitOk = false
        comProperty.currentSkuEntity?.presaleId?.let {
            mModel?.requestPurchaseLimit(
                skuCode = comProperty.currentSkuCode,
                presaleId = it
            )
        }
    }

    /**
     * 设置界面数据
     */
    private fun setViewData() {
        setProductInfoData()
        setPropertySelectData()
        setProductCounterData()
        setTipsContent()
        setLimitContent()
        formatButtonStyle()
    }

    /**
     * 设置商品信息
     */
    private fun setProductInfoData() {
        mView?.setNormalProductData(
            skuEntity = comProperty.currentSkuEntity,
            goodsEntity = comProperty.goodsEntity
        )
    }

    /**
     * 设置规格展示信息
     */
    private fun setPropertySelectData() {
        comProperty.goodsEntity?.let {
            mView?.setPropertiesSelectData(
                it,
                comProperty.currentSkuCode
            )
        }
    }

    /**
     * 设置计数器数量
     */
    private fun setProductCounterData() {
        PresenterFunctionTools.setProductCounterDataForChoice(
            comProperty = comProperty, mView = mView
        )
    }

    /**
     * 设置提示内容
     */
    private fun setTipsContent() {
        PresenterFunctionTools.setTipsContentForChoice(
            comProperty = comProperty, mView = mView
        )
    }

    /**
     * 设置限购提示内容
     */
    private fun setLimitContent() {
        if (0 != comProperty.currentSkuEntity?.appChannelOpen && (0 == comProperty.currentSkuEntity?.onSale || 1 == comProperty.currentSkuEntity?.onSale)) {
            /* App销售渠道开放&&(未开售||已开售) */
            mView?.setPurchaseLimitVisible(data = comProperty.limitBySkuInfo)
        } else {
            mView?.setPurchaseLimitVisible(View.GONE)
        }
    }

    private fun formatComboButtonStyle() {
        comProperty.currentComboEntity?.let {
            ButtonStyleTools.getComboSureButtonStyle(
                it,
                comProperty.dialogEntrance
            ) { contentStr, textColor, backGroundColor, isEnabled ->
                mView?.setComboBuyNowButtonStyle(contentStr, textColor, backGroundColor, isEnabled)
            }
        }
    }

    /**
     * 设置底部按钮样式
     */
    private fun formatButtonStyle(contentStr: String? = null) {
        if (formatButtonStyleBlock?.invoke(contentStr) != false) {
            ButtonStyleTools.getSoppingCartChoiceSureButtonStyle(
                comProperty.currentSkuEntity, comProperty.presaleEntity
            ) { contentStr1, textColor, backGroundColor, isEnabled ->
                mView?.setBuyNowButtonStyle(
                    textStr = contentStr1,
                    textColor = textColor,
                    backGroundColor = backGroundColor,
                    isEnabled = isEnabled,
                )
            }
        }
    }

    /**
     * 确定回调
     */
    private fun confirmBack() {
        if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
            comProperty.config?.onSwitchPropertiesListener?.invoke(
                SkuEntity(), comProperty.currentComboCount, comProperty.currentComboEntity
            )
        } else {
            comProperty.currentSkuEntity?.let {
                comProperty.config?.onSwitchPropertiesListener?.invoke(
                    it, it.count.toInt(), null
                )
            }
        }
        mView?.dismissDialog()
    }

    fun setFormatButtonStyleBlock(formatButtonStyleBlock: (contentStr: String?) -> Boolean) {
        this.formatButtonStyleBlock = formatButtonStyleBlock
    }

    /**
     * 调用埋点工具
     */
    private fun statistics() {
        SpecSelectorStatisticsUtil.buyButtonStatistics(
            buttonContent = comProperty.sureButtonContentStr,
            goodsEntity = comProperty.goodsEntity,
            currentSkuEntity = comProperty.currentSkuEntity,
            currentCount = comProperty.currentCount,
            currentComboEntity = comProperty.currentComboEntity,
            currentComboCount = comProperty.currentComboCount,
            sourceName = comProperty.sourceName,
            majorReleaseId = comProperty.config?.bigDataId ?: ""
        )
    }
}