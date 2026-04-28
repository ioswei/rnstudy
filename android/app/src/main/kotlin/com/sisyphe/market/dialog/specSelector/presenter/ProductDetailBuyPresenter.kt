package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.ConformityDataTools
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.market.dialog.specSelector.common.SpecSelectorStatisticsUtil
import com.sisyphe.market.dialog.specSelector.model.ProductDetailPurchaseModel
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus

/**
 * 商品详情页-立即购买
 */
class ProductDetailBuyPresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    // 设置底部按钮样式回调
    private var formatButtonStyleBlock: ((contentStr: String?) -> Boolean)? = null

    // 设置组合底部按钮样式回调
    private var formatComboButtonStyleBlock: ((contentStr: String?) -> Boolean)? = null

    // 重置数据
    private var resetDataBlock: (() -> Boolean)? = null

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
        PresenterFunctionTools.propertiesSelectCallBack(
            selectTip = selectTip,
            skuEntity = skuEntity,
            mView = mView,
            comProperty = comProperty,
            setComboCheckedStyleBlock = {
                setComboCheckedStyle(
                    isCheck = false,
                    dialogEntrance = ENTRANCE_PRODUCT_DETAIL_PURCHASE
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
                    val skuCode = if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                        comProperty.currentComboEntity?.comboCode ?: ""
                    } else {
                        comProperty.currentSkuCode
                    }
                    if (count != lastCount) {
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
        /* 防止重复调用 */
        if (comProperty.prevRequestActivityListParams["skuCode"] != comProperty.currentSkuCode
            || comProperty.prevRequestActivityListParams["currentCount"] != comProperty.currentCount
        ) {
            /* 上一次请求skuCode不等于本次请求code||上一次请求数量不等于本次请求数量 */
            mView?.showLoading()
            getActivityList()
        }

    }

    override fun comboPropertiesSelectCallBack(
        isCheck: Boolean,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        comProperty.currentGoodsType = GoodsType.COMBO_GOODS
        comProperty.selectGoodsActivityEntity = null
        comProperty.currentSkuCode = ""
        comProperty.currentSkuEntity = null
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
        if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
            getComboActivityList()
        }
    }

    override fun clickBuyNowButtonCallBack() {
        PresenterFunctionTools.clickBuyNowButtonCallBack(
            comProperty = comProperty,
            mView = mView,
            confirmBlock = { pickUpCoupon() },
            statisticsBlock = { statistics() },
            requestRemindReplenishmentBlock = { spuCode, skuCode ->
                mModel?.requestRemindReplenishment(spuCode, skuCode)
            }
        )
    }

    override fun clickComboBuyNowButtonCallBack() {
        statistics()
        when (comProperty.currentComboEntity?.comboPreSaleControl) {
            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                /* 预售购买 */
                comboPresaleBuy()
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                /* 立即购买 */
                if (!comProperty.activityListData?.baseCouponCodes.isNullOrEmpty() && comProperty.comboSureButtonContentStr == "领券购买") {
                    comProperty.activityListData?.baseCouponCodes?.let {
                        mModel?.requestPickUpCoupon(
                            it
                        )
                    }
                } else {
                    comboBuyNow()
                }
            }

            else -> {}
        }
    }

    override fun activitySelectedCallBack(
        goodsActivityEntity: GoodsActivityEntity,
        isHandChoice: Boolean
    ) {
        val oldActivityCode = comProperty.selectGoodsActivityEntity?.activityCode
        comProperty.selectGoodsActivityEntity = goodsActivityEntity
        if (!comProperty.isHandChoiceActivity) {
            comProperty.isHandChoiceActivity = isHandChoice
        }
        if ("REACH_GIFT" == comProperty.selectGoodsActivityEntity?.conditionActivityType ||
            "EACH_REACH_GIFT" == comProperty.selectGoodsActivityEntity?.conditionActivityType
        ) {
            // 设置重置用户主动放弃赠品状态
            if (oldActivityCode != goodsActivityEntity.activityCode) {
                comProperty.isUserAbandonGift = false
            }
            getGiftList()
        }
        // 处理最优解优惠活动提示框
        if (comProperty.selectGoodsActivityEntity?.activityCode !=
            (comProperty.activityListData?.baseConditionCode
                ?: comProperty.selectGoodsActivityEntity?.activityCode)
        ) {
            /* 如果最优解活动不是当前选择的活动 */
            mView?.setProductPreferentialTip(
                isRefreshData = true,
                hintStr = "立即使用推荐最佳优惠",
                moneyNum = comProperty.activityListData?.baseConditionDiscount
            ) {
                mView.setProductActivityVisible(activityCode = comProperty.activityListData?.baseConditionCode)
            }
        } else {
            mView?.setProductPreferentialTip(isRefreshData = true)
        }
    }

    override fun showActivityInsufficientBack(isSure: Boolean) {
        if (isSure) {
            jumpConfirmOrder(comProperty.buyNowProductList, comProperty.currentSkuEntity?.presaleId)
        }
    }

    override fun setGiftListEventCallBack(data: GiftsListEvent) {
        comProperty.isUserAbandonGift = data.goodsList.isEmpty() == true
        mView?.setProductActivityVisible(giftsListEvent = data)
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
            getActivityDetail()
        }
    }

    override fun setActivityDetailInfo(
        goodsActivityEntity: GoodsActivityEntity?,
        errorResponse: ErrorResponse?
    ) {
        goodsActivityEntity?.let {
            comProperty.selectGoodsActivityEntity = goodsActivityEntity
            mView?.setProductActivityVisible(View.VISIBLE)
        } ?: errorResponse?.let {
            comProperty.selectGoodsActivityEntity = null
            mView?.setProductActivityVisible(View.GONE)
            mView?.showToast(it.errorMessage)
        }
        comProperty.requestActivityDetailOk = true
        getDataOk()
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

    override fun setActivityListInfo(
        data: GoodsSkuActivityListResponse.DataBean?,
        errorResponse: ErrorResponse?
    ) {
        comProperty.selectGoodsActivityEntity = null
        comProperty.activityListData = null
        comProperty.requestActivityListOk = true
        comProperty.singleReachGiftActivityList = data?.singleReachGiftActivityList
        data?.let {
            comProperty.activityListData = it
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
        if (comProperty.currentGoodsType == GoodsType.NORMAL_GOODS) {
            // 普通商品
            getDataOk()
        } else {
            // 组合商品活动
            mView?.dismissLoading()
            setActivityContent()
            formatComboButtonStyle()
        }

        if (comProperty.selectGoodsActivityEntity?.activityCode == null) {
            mView?.noActivity(comProperty)
        }

        mView?.isShowChangeGift(data?.singleReachGiftActivityList)
    }

    override fun remindReplenishmentCallBack(isSuccess: Boolean?, errorMessage: String?) {
        PresenterFunctionTools.remindReplenishmentCallBack(
            isSuccess = isSuccess, errorMessage = errorMessage, mView = mView
        )
    }

    override fun setPickUpCouponInfo(data: Boolean?, errorResponse: ErrorResponse?) {
        PresenterFunctionTools.setPickUpCouponInfo(
            data = data,
            errorResponse = errorResponse,
            comProperty = comProperty,
            mView = mView,
            formatButtonStyleBlock = { str ->
                if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                    formatComboButtonStyle(str)
                } else {
                    formatButtonStyle(str)
                }
            },
            buyNowBlock = {
                if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                    comboBuyNow()
                } else {
                    buyNow()
                }
            },
        )
    }


    /**
     * 设置满赠数据
     */
    override fun setItemGiftListBuyNowEventCallBack(data: SpecGiftsListEvent) {
        super.setItemGiftListBuyNowEventCallBack(data)
        val activityCode = data.goodsActivityCode
        val copyGoodsList: MutableList<ActivityGiftGoodsEntity> = arrayListOf()
        val skuCodeList = ArrayList<String>()
        data.goodsList?.let { list ->
            list.forEach {
                if (it.selected) {
                    it.quantity = it.recommendAmount
                    copyGoodsList.add(it)
                    skuCodeList.add(it.skuCode)
                }
            }

            mView?.getPerFullSkuList(skuCodeList)
            comProperty.giftBuyInfo = ProductBean.SingleSkuGiftEntity(
                activityCode = activityCode ?: "",
                giftProductList = copyGoodsList.toList()
            )
        }
    }

    override fun getPerFullGifts(specGiftsListEvent: SpecGiftsListEvent) {
        super.getPerFullGifts(specGiftsListEvent)
        setItemGiftListBuyNowEventCallBack(specGiftsListEvent)
    }

    override fun setProductControlStatusInfo(data: Boolean?, errorResponse: ErrorResponse?) {
        PresenterFunctionTools.setProductControlStatusInfo(
            data = data, errorResponse = errorResponse,
            comProperty = comProperty, mView = mView,
            activityTimesCheckBlock = { productBeans, presaleId ->
                activityTimesCheck(productBeans, presaleId)
            }
        )
    }

    override fun setPresaleInspectInfo(data: Boolean?, errorResponse: ErrorResponse?) {
        PresenterFunctionTools.setPresaleInspectInfo(
            data = data, errorResponse = errorResponse,
            comProperty = comProperty, mView = mView,
            activityTimesCheckBlock = { productBeans, presaleId ->
                activityTimesCheck(productBeans, presaleId)
            }
        )
    }

    override fun setComboPurchaseCheckInfo(data: Boolean?, errorResponse: ErrorResponse?) {
        data?.let {
            activityTimesCheck(
                ConformityDataTools.assembleComboData(
                    comProperty.currentComboEntity,
                    comProperty.currentComboCount,
                    comProperty.selectGoodsActivityEntity,
                    comProperty.giftBuyInfo ?: ProductBean.SingleSkuGiftEntity()
                )
            )
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
    }

    override fun setGiftListInfo(
        data: List<ActivityGiftGoodsEntity>?,
        errorResponse: ErrorResponse?
    ) {
        data?.let {
            val gifts = it.filter { entity -> entity.selected == true }
            val selectedGoodsSkuIds = mutableListOf<String>()
            gifts.forEach { entity ->
                entity.skuCode?.let { it1 -> selectedGoodsSkuIds.add("$it1,${entity.recommendAmount}") }
            }
            val giftsListEvent = GiftsListEvent(
                goodsActivityCode = comProperty.selectGoodsActivityEntity?.activityCode,
                goodsList = gifts.toMutableList(),
                skuCodes = selectedGoodsSkuIds
            )
            mView?.setProductActivityVisible(giftsListEvent = giftsListEvent)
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
     * 获取活动详情
     */
    private fun getActivityDetail() {
        comProperty.requestActivityDetailOk = false
        comProperty.config?.activityCode?.let {
            mModel?.requestActivityDetail(
                activityCode = comProperty.config?.activityCode,
                couponCode = comProperty.config?.couponCode
            )
        } ?: run { comProperty.requestActivityDetailOk = true }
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
     * 获取活动列表数据
     */
    private fun getActivityList() {
        comProperty.prevRequestActivityListParams["skuCode"] = comProperty.currentSkuCode
        comProperty.prevRequestActivityListParams["currentCount"] = comProperty.currentCount
        comProperty.requestActivityListOk = false
        if ((comProperty.currentSkuEntity?.stockAmount ?: 0) > 0 && comProperty.currentCount > 0) {
            mModel?.requestActivityList(
                skuCode = comProperty.currentSkuCode,
                quantity = comProperty.currentCount
            )
        } else {
            comProperty.requestActivityListOk = true
            getDataOk()
        }
    }

    /**
     * 获取组合活动列表数据
     */
    private fun getComboActivityList() {
        comProperty.prevRequestActivityListParams["skuCode"] =
            comProperty.currentComboEntity?.comboCode ?: ""
        comProperty.prevRequestActivityListParams["currentCount"] = comProperty.currentComboCount
        comProperty.requestActivityListOk = false
        if ((comProperty.currentComboEntity?.stockAmount
                ?: 0) > 0 && comProperty.currentComboCount > 0
        ) {
            mView?.showLoading()
            mModel?.requestComboActivityList(
                comboCode = comProperty.currentComboEntity?.comboCode ?: "",
                quantity = comProperty.currentComboCount
            )
        } else {
            comProperty.requestActivityListOk = true
            // 组合商品活动
            mView?.dismissLoading()
            setActivityContent()
            formatComboButtonStyle()
        }
    }

    /**
     * 获取赠品列表
     */
    private fun getGiftList() {
        val giftList = mutableListOf<MarketActivityGiftRequest.GiftEntity>()
        comProperty.selectGoodsActivityEntity?.selectedGoods?.forEach {
            giftList.add(MarketActivityGiftRequest.GiftEntity(skuCode = it.skuCode))
        }
        // 是否用户放弃赠品(第一次选中活动，赠品列表默认为空，后期放弃赠品中列表不为空，但长度为0)
        val cancelAll = if (comProperty.isUserAbandonGift) 1 else 0
        mModel?.requestGiftList(
            activityCode = comProperty.selectGoodsActivityEntity?.activityCode,
            productInfoList = mutableListOf(
                MarketActivityGiftRequest.ProductEntity(
                    amount = if (0 == comProperty.currentSelectGoodsCount) 1 else comProperty.currentSelectGoodsCount,
                    productCode = comProperty.currentSelectGoodsCode,
                    productType = if (comProperty.currentGoodsType == GoodsType.COMBO_GOODS) {
                        MarketActivityGiftRequest.ProductType.MEAL_PACKAGE
                    } else {
                        MarketActivityGiftRequest.ProductType.SKU
                    }
                )
            ),
            gifts = giftList,
            cancelAll = cancelAll
        )
    }

    /**
     * 恢复默认数据
     */
    private fun resetData() {
        if (resetDataBlock?.invoke() != false) {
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
    }

    private fun getDataOk() {
        PresenterFunctionTools.getDataOkForBuy(
            comProperty = comProperty,
            mView = mView,
            setCurrentSkuInfoBlock = { setCurrentSkuInfo() },
            getPurchaseLimitBlock = { getPurchaseLimit() },
            getPresaleDetailBlock = { getPresaleDetail() },
            getActivityListBlock = { getActivityList() },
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
        setActivityContent()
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

    /**
     * 设置活动内容
     */
    private fun setActivityContent() {
        PresenterFunctionTools.setActivityContent(
            comProperty = comProperty, mView = mView
        )
    }

    override fun resetBottomStyle() {
        formatButtonStyle()
    }

    /**
     * 设置底部按钮样式
     */
    private fun formatButtonStyle(contentStr: String? = null) {
        if (formatButtonStyleBlock?.invoke(contentStr) != false) {
            mView?.setAddShoppingCartButtonVisible(View.GONE)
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
    }

    fun setFormatButtonStyleBlock(formatButtonStyleBlock: (contentStr: String?) -> Boolean) {
        this.formatButtonStyleBlock = formatButtonStyleBlock
    }

    private fun formatComboButtonStyle(contentStr: String? = null) {
        if (formatComboButtonStyleBlock?.invoke(contentStr) != false) {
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

    fun setFormatComboButtonStyleBlock(formatComboButtonStyleBlock: (String?) -> Boolean) {
        this.formatComboButtonStyleBlock = formatComboButtonStyleBlock
    }

    /**
     * 设置重置数据Block
     */
    fun setResetDataBlock(resetDataBlock: () -> Boolean) {
        this.resetDataBlock = resetDataBlock
    }

    /**
     * 领取优惠券
     */
    private fun pickUpCoupon() {
        buyNow()
    }

    /**
     * 立即购买
     */
    private fun buyNow() {
        PresenterFunctionTools.buyNow(
            comProperty = comProperty,
            requestProductControlStatusBlock = { productSkuCodeList ->
                mModel?.requestProductControlStatus(productSkuCodeList)
            }
        )
    }

    /**
     * 组合商品预售购买
     */
    private fun comboPresaleBuy() {
        mModel?.requestPresaleInspect(
            buyCount = comProperty.currentComboCount,
            skuCode = comProperty.currentComboEntity?.comboCode ?: "",
            goodsTypeEnum = "COMBO",
            presaleId = comProperty.currentComboEntity?.presaleId ?: ""
        )
    }

    /**
     * 组合商品立即购买
     */
    private fun comboBuyNow() {
        mModel?.requestComboPurchaseCheck(
            buyCount = comProperty.currentComboCount,
            skuCode = comProperty.currentComboEntity?.comboCode ?: "",
            goodsTypeEnum = "COMBO"
        )
    }

    /**
     * 检查活动次数
     */
    private fun activityTimesCheck(
        productBeans: ArrayList<ProductBean>,
        presaleId: String? = null,
    ) {
        val checkBean = comProperty.activityListData?.joinActivityInfoCheckList?.find { entity ->
            entity.activityCode == comProperty.selectGoodsActivityEntity?.activityCode
        }
        if (checkBean != null) {
            showActivityTimesCheck(mutableListOf(checkBean))
        } else {
            jumpConfirmOrder(productBeans, presaleId)
        }
    }

    /**
     * 显示活动不足内容
     */
    private fun showActivityTimesCheck(data: MutableList<GoodsSkuActivityListResponse.ActivityInfoCheckBean>) {
        PresenterFunctionTools.showActivityTimesCheck(
            mView = mView, data = data
        )
    }

    /**
     * 跳转订单确认
     */
    private fun jumpConfirmOrder(productBeans: ArrayList<ProductBean>, presaleId: String? = null) {
        val aRouter = ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, productBeans)
        presaleId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.PRESALE_ID, it1)
        }
        val address = Poseidon.getObject(
            CommonConstant.SpKey.SHIPPING_ADDRESS,
            UserAddressListResponseX.DataBean::class.java
        )
        address?.addressId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.ADDRESS_ID, it1)
        }
        aRouter.navigation()
        mView?.dismissDialog()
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