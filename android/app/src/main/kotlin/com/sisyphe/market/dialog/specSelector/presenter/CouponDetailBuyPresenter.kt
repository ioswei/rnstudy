package com.sisyphe.market.dialog.specSelector.presenter

import android.view.View
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.PresenterFunctionTools
import com.sisyphe.market.dialog.specSelector.common.SpecSelectorStatisticsUtil
import com.sisyphe.market.dialog.specSelector.model.ProductDetailPurchaseModel
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus

/**
 * 券活动详情页-立即购买
 */
class CouponDetailBuyPresenter(private val mView: Contract.View?) : BasePresenter(mView) {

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
        PresenterFunctionTools.propertiesSelectCallBack(
            selectTip = selectTip,
            skuEntity = skuEntity,
            mView = mView,
            comProperty = comProperty,
            setComboCheckedStyleBlock = {
                setComboCheckedStyle(
                    isCheck = false,
                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART
                )
            },
            getDataBlock = { getData() }
        )
    }

    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        comProperty.currentCount = count
        comProperty.currentSkuEntity?.count = count.toUInt()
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
            getActivityDetail()
        }
    }

    override fun setActivityDetailInfo(
        goodsActivityEntity: GoodsActivityEntity?,
        errorResponse: ErrorResponse?
    ) {
        goodsActivityEntity?.let {
            comProperty.selectGoodsActivityEntity = goodsActivityEntity
        } ?: errorResponse?.let {
            comProperty.selectGoodsActivityEntity = null
            mView?.showToast(it.errorMessage)
        }
        comProperty.requestActivityDetailOk = true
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

    override fun setPickUpCouponInfo(data: Boolean?, errorResponse: ErrorResponse?) {
        PresenterFunctionTools.setPickUpCouponInfo(
            data = data,
            errorResponse = errorResponse,
            comProperty = comProperty,
            mView = mView,
            formatButtonStyleBlock = { str -> formatButtonStyle(str) },
            buyNowBlock = { buyNow() },
        )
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
        comProperty.requestActivityDetailOk = false
        comProperty.requestComboOk = true
        comProperty.requestProductOk = false
        comProperty.requestPresaleOk = false
        comProperty.requestLimitOk = false
        comProperty.requestActivityListOk = true

        comProperty.presaleEntity = null
        comProperty.comboProductList.clear()
        comProperty.activityListData = null
        comProperty.currentSkuEntity = null
        comProperty.limitBySkuInfo = null
    }

    private fun getDataOk() {
        PresenterFunctionTools.getDataOkForBuy(
            comProperty = comProperty,
            mView = mView,
            setCurrentSkuInfoBlock = { setCurrentSkuInfo() },
            getPurchaseLimitBlock = { getPurchaseLimit() },
            getPresaleDetailBlock = { getPresaleDetail() },
            getActivityListBlock = {},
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

    /**
     * 领取优惠券
     */
    private fun pickUpCoupon() {
        var activityCode = ""
        comProperty.activityListData?.activityList?.forEach {
            if (it.localActivityStatus == 1) {
                activityCode = it.activityCode ?: ""
            }
        }

        if (activityCode != "" && comProperty.sureButtonContentStr == "领券购买") {
            comProperty.activityListData?.baseCouponCodes?.let {
                mModel?.requestPickUpCoupon(
                    arrayListOf(activityCode)
                )
            }
        } else {
            buyNow()
        }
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
        /* 去兑换 */
        comProperty.selectGoodsActivityEntity?.let { it1 ->
            aRouter.withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, it1)
        }
        aRouter.withInt(CommonConstant.BundleKey.CONFIRM_FROM, 3)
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