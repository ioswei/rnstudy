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
import com.sisyphe.market.dialog.specSelector.common.SpecSelectorStatisticsUtil
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.toolkit.CommonConstant
import org.greenrobot.eventbus.EventBus
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.*
import com.sisyphe.framework.event.MoreSpecificationAddSucceedEvent
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods.GiftInfo
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods.GiftInfo.GiftProductEntity
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.market.dialog.specSelector.model.ProductDetailAddCartModel
import com.sisyphe.market.fragment.adapter.ProductGroupListAdapter
import com.sisyphe.toolkit.pick
import kotlin.math.max
import kotlin.math.min

/**
 * 商品详情页-加入购物车
 */
class ProductDetailAddCartPresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    // 设置底部按钮样式回调
    private var formatButtonStyleBlock: ((contentStr: String?) -> Boolean)? = null

    // 设置组合底部按钮样式回调
    private var formatComboButtonStyleBlock: (() -> Boolean)? = null

    // 重置数据
    private var resetDataBlock: (() -> Boolean)? = null

    init {
        mModel = ProductDetailAddCartModel(this)
    }

    private fun initView() {
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setAddShoppingCartButtonVisible(View.VISIBLE)
        mView?.setBuyNowButtonVisible(View.GONE)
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
                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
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
        PresenterFunctionTools.propertiesSelectCallBack(
            selectTip = selectTip,
            skuEntity = skuEntity,
            mView = mView,
            comProperty = comProperty,
            setComboCheckedStyleBlock = {
                setComboCheckedStyle(
                    isCheck = false,
                    dialogEntrance = ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART
                )
            },
            getDataBlock = { getData() }
        )
    }

    private var lastCount = -1
    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        comProperty.singleReachGiftActivityList?.let {
            if (it.size > 0) {
                if (count < it[0].compareValue.toInt()) {
                    getPerFullGifts(SpecGiftsListEvent())
                } else {
                    if (count != lastCount) {
                        val skuCode = if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                            comProperty.currentComboEntity?.comboCode ?: ""
                        } else {
                            comProperty.currentSkuCode
                        }
                        mModel?.requestPerFullGift(
                            activityCode = it[0].activityCode ?: "",
                            quantity = count,
                            skuCode = skuCode,
                            isCombo = comProperty.currentGoodsType == GoodsType.COMBO_GOODS
                        )
                    }
                }
            }
            lastCount = count
        }

        comProperty.currentCount = count
        comProperty.currentSkuEntity?.count = count.toUInt()
    }

    override fun comboPropertiesSelectCallBack(
        isCheck: Boolean,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        comProperty.currentComboEntity = productGroupEntity
        setComboCheckedStyle(
            isCheck,
            productGroupEntity,
            comProperty.goodsEntity,
            comProperty.currentSkuCode,
            comProperty.dialogEntrance
        )
        formatComboButtonStyle()
    }

    override fun comboCounterCallBack(count: Int, isActionEditor: Boolean) {
        comProperty.singleReachGiftActivityList?.let {
            if (it.size > 0) {
                if (count < it[0].compareValue.toInt()) {
                    getPerFullGifts(SpecGiftsListEvent())
                } else {
                    if (count != lastCount) {
                        val skuCode = if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                            comProperty.currentComboEntity?.comboCode ?: ""
                        } else {
                            comProperty.currentSkuCode
                        }
                        mModel?.requestPerFullGift(
                            activityCode = it[0].activityCode ?: "",
                            quantity = count,
                            skuCode = skuCode,
                            isCombo = comProperty.currentGoodsType == GoodsType.COMBO_GOODS
                        )
                    }
                }
            }
            lastCount = count
        }
        comProperty.currentComboCount = count
    }

    override fun clickAddShoppingCartCallBack() {
        if (mView?.judgmentLoginAndBack(true) == true) {
            if (comProperty.isSelectAllProperties) {
                if (0 < (comProperty.currentSkuEntity?.stockAmount ?: 0)) {
                    comProperty.currentSkuEntity?.let {
                        if (comProperty.currentCount > 0) {
                            addShoppingCart()
                            statistics()
                        } else {
                            mView.showToast("请添加数量")
                        }
                    } ?: run {
                        mView?.showToast("请选择规格")
                    }
                } else {
                    // 补货提醒
                    comProperty.goodsEntity?.let {
                        comProperty.currentSkuEntity?.let { it1 ->
                            mModel?.requestRemindReplenishment(
                                it.spuCode,
                                it1.skuCode
                            )
                        }
                    }
                }
            } else {
                mView.showToast("请选择规格")
            }
        }
    }

    override fun clickComboAddShoppingCartCallBack() {
        if (mView?.judgmentLoginAndBack(true) == true) {
            comboAddShoppingCart()
            statistics()
        }
    }

    override fun onDismissCallBack() {
        super.onDismissCallBack()
        comProperty.config?.onCancelListener?.invoke()
        if (!comProperty.config?.productUUID.isNullOrEmpty()) {
            EventBus.getDefault().post(
                ProductPropertiesSwitchEvent(
                    newSkuCode = comProperty.currentSkuCode,
                    newSpuCode = comProperty.currentSpuCode,
                    newSpuType = comProperty.goodsEntity?.spuType
                        ?: CommonConstant.ProductType.BOOK,
                    primaryProperty = comProperty.currentSkuEntity?.primaryProperty ?: "",
                    uuid = comProperty.config?.productUUID ?: ""
                )
            )
        }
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
            getComboData()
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

    override fun remindReplenishmentCallBack(isSuccess: Boolean?, errorMessage: String?) {
        PresenterFunctionTools.remindReplenishmentCallBack(
            isSuccess = isSuccess, errorMessage = errorMessage, mView = mView
        )
    }

    override fun setAddShoppingCartCallBack(
        data: Boolean?,
        errorResponse: ErrorResponse?,
        shoppingCardCount: Int
    ) {
        mView?.dismissLoading()
        data?.let {
            mView?.showToast("加入购物车成功")
            EventBus.getDefault().post(MoreSpecificationAddSucceedEvent(shoppingCardCount))
            mView?.dismissDialog()
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
    }

    override fun setComboAddShoppingCartCallBack(
        data: Boolean?,
        errorResponse: ErrorResponse?,
        shoppingCardCount: Int
    ) {
        mView?.dismissLoading()
        data?.let {
            mView?.showToast("加入购物车成功")
            mView?.dismissDialog()
            EventBus.getDefault().post(MoreSpecificationAddSucceedEvent(shoppingCardCount))
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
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
     * 恢复默认数据
     */
    private fun resetData() {
        if (resetDataBlock?.invoke() != false) {
            comProperty.requestComboOk = false
            comProperty.requestProductOk = false
            comProperty.requestPresaleOk = false
            comProperty.requestLimitOk = false

            comProperty.presaleEntity = null
            comProperty.comboProductList.clear()
            comProperty.currentSkuEntity = null
            comProperty.limitBySkuInfo = null
        }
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
        PresenterFunctionTools.setProductCounterDataForBuy(
            comProperty = comProperty, mView = mView
        )
    }

    /**
     * 设置提示内容
     */
    private fun setTipsContent() {
        PresenterFunctionTools.setTipsContentForBuy(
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

    override fun resetBottomStyle() {
        formatButtonStyle()
    }

    /**
     * 设置底部按钮样式
     */
    private fun formatButtonStyle(contentStr: String? = null) {
        if (formatButtonStyleBlock?.invoke(contentStr) != false) {
            ButtonStyleTools.getAddShoppingCartButtonStyle(
                comProperty.currentSkuEntity, comProperty.presaleEntity, comProperty.dialogEntrance
            ) { contentStr1, textColor, backGroundColor, isEnabled, _ ->
                mView?.setAddShoppingCartButtonStyle(
                    textStr = contentStr1,
                    textColor = textColor,
                    backGroundColor = backGroundColor,
                    isEnabled = isEnabled,
                    visible = View.VISIBLE
                )
            }
        }
    }

    fun setFormatButtonStyleBlock(formatButtonStyleBlock: (contentStr: String?) -> Boolean) {
        this.formatButtonStyleBlock = formatButtonStyleBlock
    }

    private fun formatComboButtonStyle() {
        if (formatComboButtonStyleBlock?.invoke() != false) {
            comProperty.currentComboEntity?.let {
                ButtonStyleTools.getComboAddShoppingCartButtonStyle(
                    it, comProperty.dialogEntrance
                ) { contentStr, textColor, backGroundColor, isEnabled ->
                    mView?.setComboAddShoppingCartButtonStyle(
                        contentStr,
                        textColor,
                        backGroundColor,
                        isEnabled
                    )
                }
            }
        }
    }

    fun setFormatComboButtonStyleBlock(formatComboButtonStyleBlock: () -> Boolean) {
        this.formatComboButtonStyleBlock = formatComboButtonStyleBlock
    }

    /**
     * 设置重置数据Block
     */
    fun setResetDataBlock(resetDataBlock: () -> Boolean) {
        this.resetDataBlock = resetDataBlock
    }

    /**
     * 加入购物车
     */
    private fun addShoppingCart() {
        mView?.showLoading()
        val params = CartExecuteCommandRequest(
            goodsList = mutableListOf(
                CartExecuteCommandRequest.CartExecuteCommandGoods(
                    skuCode = comProperty.currentSkuCode,
                    spuCode = comProperty.currentSpuCode,
                    quantity = max(comProperty.currentSkuEntity?.count?.toInt() ?: 1, 1),
                    activityCode = if (true == comProperty.config?.activityCode?.isNotEmpty()) {
                        comProperty.config?.activityCode
                    } else {
                        comProperty.selectGoodsActivityEntity?.activityCode
                    },
                    giftInfo = comProperty.giftInfo
                )
            ),

            )
        mModel?.requestAddShoppingCart(params)
    }


    override fun setItemGiftListEventCallBack(data: SpecGiftsListEvent) {
        val giftProductInfoList: ArrayList<GiftProductEntity> = arrayListOf()
        val skuCodeList = ArrayList<String>()
        data.goodsList?.forEach {
            if (it.selected) {
                skuCodeList.add(it.skuCode)
                val giftProductEntity =
                    GiftProductEntity(quantity = it.recommendAmount, skuCode = it.skuCode)
                giftProductInfoList.add(giftProductEntity)
            }
        }
        mView?.getPerFullSkuList(skuCodeList)
        val activityCode = data.goodsActivityCode
        comProperty.giftInfo = GiftInfo(
            activityCode = activityCode ?: "",
            giftProductInfoList = giftProductInfoList
        )
        super.setItemGiftListEventCallBack(data)
    }

    override fun getPerFullGifts(specGiftsListEvent: SpecGiftsListEvent) {
        super.getPerFullGifts(specGiftsListEvent)
        setItemGiftListEventCallBack(specGiftsListEvent)
    }

    /**
     * 组合商品加入购物车
     */
    private fun comboAddShoppingCart() {
        mView?.showLoading()
        val selectEntityList = comProperty.currentComboEntity?.comboGroupList?.pick {
            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck }
                ?: it.comboGroupDetails.getOrNull(0)
            ProductGroupListAdapter.ProductGroupPurchaseEntity(
                comboName = comProperty.currentComboEntity?.comboName ?: "",
                count = it.optionalNum,
                spuCode = targetEntity?.spuCode ?: "",
                comboGroupName = it.comboGroupName,
                comboCode = it.comboCode,
                skuCode = targetEntity?.skuCode ?: "",
                comboGroupCode = it.comboGroupCode,
                price = targetEntity?.salePrice ?: 0.0,
            )
        }
        val params = CartExecuteCommandRequest(
            goodsList = arrayListOf(
                CartExecuteCommandRequest.CartExecuteCommandGoods(
                    skuCode = comProperty.currentComboEntity?.comboCode ?: "",
                    spuCode = comProperty.currentComboEntity?.comboCode,
                    quantity = min(
                        comProperty.currentComboCount,
                        comProperty.currentComboEntity?.stockAmount ?: 0
                    ),
                    skuActivityTypeEnum = CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS,
                    comboDetail = selectEntityList?.pick {
                        CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail(
                            comboName = it.comboName,
                            optionalNum = it.count,
                            spuCode = it.spuCode,
                            comboGroupName = it.comboGroupName,
                            comboCode = it.comboCode,
                            skuCode = it.skuCode,
                            comboGroupCode = it.comboGroupCode
                        )
                    },
                    activityCode = if (true == comProperty.config?.activityCode?.isNotEmpty()) {
                        comProperty.config?.activityCode
                    } else {
                        comProperty.selectGoodsActivityEntity?.activityCode
                    },
                    giftInfo = GiftInfo(
                        activityCode = comProperty.giftInfo?.activityCode ?: "",
                        giftProductInfoList = comProperty.giftInfo?.giftProductInfoList
                            ?: arrayListOf()
                    )
                )
            )
        )
        mModel?.requestComboAddShoppingCart(params)
    }

    /**
     * 调用埋点工具
     */
    private fun statistics() {
        SpecSelectorStatisticsUtil.addShoppingCartButtonStatistics(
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