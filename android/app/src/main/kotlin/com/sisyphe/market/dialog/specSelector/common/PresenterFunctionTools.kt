package com.sisyphe.market.dialog.specSelector.common

import android.view.View
import com.gaea.ext.exec.entity.ErrorResponse
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.pick


/**
 * Presenter公共业务方法工具
 */
object PresenterFunctionTools {

    /**
     * 获取公共参数
     */
    fun getComProperty(
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        data: MutableMap<String, Any>,
    ): ComProperty {
        val comProperty = ComProperty(
            dialogEntrance = dialogEntrance
        )
        comProperty.actualEntrance = data["actualEntrance"] as IProductDetailDialogGlue.DialogEntrance
        comProperty.currentSpuCode = data["spuCode"].toString()
        comProperty.config = data["config"] as ProductDetailDialogConfig
        comProperty.sourceName = data["sourceName"].toString()
        comProperty.currentCount = (comProperty.config?.count ?: 1U).toInt()
        return comProperty
    }

    /**
     * 规格选择回调
     */
    fun propertiesSelectCallBack(
        selectTip: String,
        skuEntity: SkuEntity?,
        mView: Contract.View?,
        comProperty: ComProperty,
        setComboCheckedStyleBlock: () -> Unit,
        getDataBlock: () -> Unit,
    ) {
        mView?.setNormalProductSelectProperty(selectTip)
        skuEntity?.let {
            if (true == comProperty.goodsEntity?.skuPrimaryProperty?.isNotEmpty()) {
                mView?.resetComboSelectData(comProperty.comboProductList)
                setComboCheckedStyleBlock.invoke()
            }
            comProperty.isSelectAllProperties = true
            mView?.setProductPreferentialTip(isRefreshData = true)
            // 切换的规格非等于当前规格
            if (it.skuCode != comProperty.currentSkuCode) {
                comProperty.currentCount = 1
                comProperty.currentSkuEntity?.count = 1U
                comProperty.currentSpuCode = it.spuCode
                comProperty.currentSkuCode = it.skuCode
                getDataBlock.invoke()
            } else {
                if (!comProperty.activityListData?.activityList.isNullOrEmpty()) {
                    // 显示活动。当前规格取消选中后马上又被重新选中，此时不会请求网络，故需要判断是否需要展示活动
                    mView?.setProductActivityVisible(visible = View.VISIBLE)
                }
                mView?.setNormalProductData(skuEntity = skuEntity, goodsEntity = comProperty.goodsEntity)
            }
        } ?: run {
            comProperty.isSelectAllProperties = false
        }
    }

    /**
     * 购买-获取数据成功
     */
    fun getDataOkForBuy(
        comProperty: ComProperty,
        mView: Contract.View?,
        setCurrentSkuInfoBlock: () -> Unit,
        getPurchaseLimitBlock: () -> Unit,
        getPresaleDetailBlock: () -> Unit,
        getActivityListBlock: () -> Unit,
        setViewDataBlock: () -> Unit,
    ) {
        setCurrentSkuInfoBlock.invoke()
        if (comProperty.requestProductOk && comProperty.requestActivityDetailOk && comProperty.requestComboOk) {
            if (!comProperty.requestPresaleOk || !comProperty.requestLimitOk || !comProperty.requestActivityListOk) {
                if (comProperty.currentSkuEntity?.onSale == 0) {
                    /* 待开售 */
                    comProperty.requestPresaleOk = true
                    comProperty.requestActivityListOk = true
                    /* 获取限购信息 */
                    getPurchaseLimitBlock.invoke()
                } else if (comProperty.currentSkuEntity?.onSale == 1) {
                    /* 已开售 */
                    // 非预售不用请求预售信息
                    if (1 != comProperty.currentSkuEntity?.advanceSale) comProperty.requestPresaleOk = true
                    if (!comProperty.requestPresaleOk) {
                        /* 获取预售信息 */
                        getPresaleDetailBlock.invoke()
                    } else if (!comProperty.requestLimitOk) {
                        /* 获取限购信息 */
                        getPurchaseLimitBlock.invoke()
                    } else {
                        /* 获取活动列表 */
                        getActivityListBlock.invoke()
                    }
                } else {
                    comProperty.requestPresaleOk = true
                    comProperty.requestLimitOk = true
                    comProperty.requestActivityListOk = true
                    getDataOkForBuy(
                        comProperty, mView, setCurrentSkuInfoBlock, getPurchaseLimitBlock,
                        getPresaleDetailBlock, getActivityListBlock, setViewDataBlock
                    )
                }
            } else {
                mView?.dismissLoading()
                setViewDataBlock.invoke()
            }
        }
    }


    /**
     * 切换规格-获取数据成功
     */
    fun getDataOkForChoice(
        comProperty: ComProperty,
        mView: Contract.View?,
        setCurrentSkuInfoBlock: () -> Unit,
        getPurchaseLimitBlock: () -> Unit,
        getPresaleDetailBlock: () -> Unit,
        setViewDataBlock: () -> Unit,
    ) {
        setCurrentSkuInfoBlock.invoke()
        if (comProperty.requestProductOk && comProperty.requestComboOk) {
            if (!comProperty.requestPresaleOk || !comProperty.requestLimitOk) {
                if (comProperty.currentSkuEntity?.onSale == 0) {
                    /* 待开售 */
                    comProperty.requestPresaleOk = true
                    /* 获取限购信息 */
                    getPurchaseLimitBlock.invoke()
                } else if (comProperty.currentSkuEntity?.onSale == 1) {
                    /* 已开售 */
                    // 非预售不用请求预售信息
                    if (1 != comProperty.currentSkuEntity?.advanceSale) comProperty.requestPresaleOk = true
                    if (!comProperty.requestPresaleOk) {
                        /* 获取预售信息 */
                        getPresaleDetailBlock.invoke()
                    } else if (!comProperty.requestLimitOk) {
                        /* 获取限购信息 */
                        getPurchaseLimitBlock.invoke()
                    }
                } else {
                    comProperty.requestPresaleOk = true
                    comProperty.requestLimitOk = true
                    getDataOkForChoice(comProperty, mView, setCurrentSkuInfoBlock, getPurchaseLimitBlock, getPresaleDetailBlock, setViewDataBlock)
                }
            } else {
                mView?.dismissLoading()
                setViewDataBlock.invoke()
            }
        }
    }

    /**
     * 切换规格-获取数据成功
     */
    fun getDataOkForActivityAddCart(
        comProperty: ComProperty,
        mView: Contract.View?,
        setCurrentSkuInfoBlock: () -> Unit,
        getPurchaseLimitBlock: () -> Unit,
        getActivityListBlock: () -> Unit,
        getPresaleDetailBlock: () -> Unit,
        setViewDataBlock: () -> Unit,
    ) {
        setCurrentSkuInfoBlock.invoke()
        if (comProperty.requestProductOk && comProperty.requestComboOk) {
            if (!comProperty.requestPresaleOk || !comProperty.requestLimitOk || !comProperty.requestActivityListOk) {
                if (comProperty.currentSkuEntity?.onSale == 0) {
                    /* 待开售 */
                    comProperty.requestPresaleOk = true
                    comProperty.requestActivityListOk = true
                    /* 获取限购信息 */
                    getPurchaseLimitBlock.invoke()
                } else if (comProperty.currentSkuEntity?.onSale == 1) {
                    /* 已开售 */
                    // 非预售不用请求预售信息
                    if (1 != comProperty.currentSkuEntity?.advanceSale) comProperty.requestPresaleOk = true
                    if (!comProperty.requestPresaleOk) {
                        /* 获取预售信息 */
                        getPresaleDetailBlock.invoke()
                    } else if (!comProperty.requestLimitOk) {
                        /* 获取限购信息 */
                        getPurchaseLimitBlock.invoke()
                    } else {
                        /* 获取活动列表 */
                        getActivityListBlock.invoke()
                    }
                } else {
                    comProperty.requestPresaleOk = true
                    comProperty.requestLimitOk = true
                    comProperty.requestActivityListOk = true
                    getDataOkForActivityAddCart(comProperty, mView, setCurrentSkuInfoBlock, getPurchaseLimitBlock, getActivityListBlock, getPresaleDetailBlock, setViewDataBlock)
                }
            } else {
                mView?.dismissLoading()
                setViewDataBlock.invoke()
            }
        }
    }

    /**
     * 购买按钮点击回调
     */
    fun clickBuyNowButtonCallBack(
        comProperty: ComProperty,
        mView: Contract.View?,
        confirmBlock: () -> Unit,
        requestRemindReplenishmentBlock: (spuCode: String, skuCode: String) -> Unit,
        statisticsBlock: () -> Unit,
    ) {
        if (mView?.judgmentLoginAndBack(true) == true) {
            if (comProperty.isSelectAllProperties) {
                if (0 < (comProperty.currentSkuEntity?.stockAmount ?: 0)) {
                    comProperty.currentSkuEntity?.let {
                        if (comProperty.currentCount > 0) {
                            confirmBlock.invoke()
                        } else {
                            mView.showToast("请添加数量")
                        }
                    } ?: run {
                        mView.showToast("请选择规格")
                    }
                } else {
                    // 补货提醒
                    comProperty.goodsEntity?.let {
                        comProperty.currentSkuEntity?.let { it1 ->
                            requestRemindReplenishmentBlock.invoke(it.spuCode, it1.skuCode)
                        }
                    }
                }
            } else {
                mView.showToast("请选择规格")
            }
        }
        statisticsBlock.invoke()
    }

    /**
     * 设置预售详情数据信息
     */
    fun setPresaleDetailInfo(
        data: PreSaleEntity?,
        errorResponse: ErrorResponse?,
        comProperty: ComProperty,
        mView: Contract.View?,
        getDataOkBlock: () -> Unit,
    ) {
        comProperty.requestPresaleOk = true
        data?.let {
            if (comProperty.presaleEntity?.advanceStatus == 3 || comProperty.presaleEntity?.advanceStatus == 4) {
                /* 预售取消、预售结束 */
                // dismissAllowingStateLoss()
                mView?.dismissLoading()
                mView?.dismissDialog()
            } else {
                comProperty.presaleEntity = it
                comProperty.currentSkuEntity?.presaleId = it.id
            }
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
        getDataOkBlock.invoke()
    }

    /**
     * 设置限购数据信息
     */
    fun setPurchaseLimitInfo(
        data: QueryPurchaseLimitBySkuResponse.DataBean?,
        errorResponse: ErrorResponse?,
        comProperty: ComProperty,
        mView: Contract.View?,
        getDataOkBlock: () -> Unit,
    ) {
        comProperty.requestLimitOk = true
        data?.let {
            comProperty.limitBySkuInfo = it
            comProperty.goodsEntity?.let { it1 -> ConformityDataTools.formatLimitData(it, comProperty.currentSkuCode, it1) }
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
        getDataOkBlock.invoke()
    }

    /**
     * 提醒补货回调
     */
    fun remindReplenishmentCallBack(
        isSuccess: Boolean?,
        errorMessage: String?,
        mView: Contract.View?,
    ) {
        isSuccess?.let {
            if (isSuccess) {
                mView?.showToast("已订阅到货提醒")
            } else {
                mView?.showToast("已订阅到货提醒")
            }
            mView?.dismissDialog()
        } ?: errorMessage?.let {
            mView?.showToast(it)
        }
    }

    /**
     * 设置领取优惠券信息
     */
    fun setPickUpCouponInfo(
        data: Boolean?,
        errorResponse: ErrorResponse?,
        comProperty: ComProperty,
        mView: Contract.View?,
        formatButtonStyleBlock: (String) -> Unit,
        buyNowBlock: () -> Unit,
    ) {
        data?.let {
            mView?.showToast("已成功为您领取优惠券")
            comProperty.activityListData?.couponHadGet = "1"
            formatButtonStyleBlock.invoke("确定")
            buyNowBlock.invoke()
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
    }

    /**
     * 设置商品管控状态信息
     */
    fun setProductControlStatusInfo(
        data: Boolean?,
        errorResponse: ErrorResponse?,
        comProperty: ComProperty,
        mView: Contract.View?,
        activityTimesCheckBlock: (productBeans: ArrayList<ProductBean>, presaleId: String?) -> Unit,
    ) {
        data?.let {
            activityTimesCheckBlock.invoke(comProperty.buyNowProductList, comProperty.currentSkuEntity?.presaleId)
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
    }

    /**
     * 设置预售检查信息
     */
    fun setPresaleInspectInfo(
        data: Boolean?,
        errorResponse: ErrorResponse?,
        comProperty: ComProperty,
        mView: Contract.View?,
        activityTimesCheckBlock: (productBeans: ArrayList<ProductBean>, presaleId: String?) -> Unit
    ) {
        data?.let {
            activityTimesCheckBlock.invoke(
                ConformityDataTools.assembleComboData(comProperty.currentComboEntity, comProperty.currentComboCount, comProperty.selectGoodsActivityEntity,comProperty.giftBuyInfo?:ProductBean.SingleSkuGiftEntity()),
                comProperty.currentComboEntity?.presaleId
            )
        } ?: errorResponse?.let {
            mView?.showToast(it.errorMessage)
        }
    }

    /**
     * 设置计数器数量-购买场景
     */
    fun setProductCounterDataForBuy(
        comProperty: ComProperty,
        mView: Contract.View?,
    ) {
        if (1 == comProperty.currentSkuEntity?.onSale && 0 < (comProperty.currentSkuEntity?.stockAmount ?: 0) &&
            (1 != comProperty.currentSkuEntity?.advanceSale || 2 == comProperty.presaleEntity?.advanceStatus)
        ) {
            /* (已开售&&有库存&&非预售)||(已开售&&有库存&&预售中) */
            val count = comProperty.currentSkuEntity?.stockAmountWithUser ?: 0
            mView?.setProductCounterData(
                minCount = if (0 == count) 0 else 1,
                maxCount = if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT,
                currentCount = comProperty.currentCount,
                visible = View.VISIBLE
            )
            comProperty.currentCount = if (0 == count) 0 else comProperty.currentCount
            comProperty.currentSkuEntity?.count = (if (0 == count) 0 else comProperty.currentCount).toUInt()
        } else {
            mView?.setProductCounterData(minCount = 0, maxCount = 0, currentCount = 0, visible = View.VISIBLE)
            comProperty.currentCount = 0
            comProperty.currentSkuEntity?.count = 0U
        }
    }

    /**
     * 设置计数器数量-切换规格场景
     */
    fun setProductCounterDataForChoice(
        comProperty: ComProperty,
        mView: Contract.View?,
    ) {
        if (1 == comProperty.currentSkuEntity?.onSale && 0 < (comProperty.currentSkuEntity?.stockAmount ?: 0) &&
            (1 != comProperty.currentSkuEntity?.advanceSale || 2 == comProperty.presaleEntity?.advanceStatus)
        ) {
            /* (已开售&&有库存&&非预售)||(已开售&&有库存&&预售中) */
            val count = comProperty.currentSkuEntity?.stockAmountWithUser ?: 0
            mView?.setProductCounterData(
                minCount = if (0 == count) 0 else 1,
                maxCount = if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT,
                currentCount = comProperty.currentCount,
                visible = View.VISIBLE
            )
            comProperty.currentCount = if (0 == count) 0 else comProperty.currentCount
            comProperty.currentSkuEntity?.count = (if (0 == count) 0 else comProperty.currentCount).toUInt()
        } else if (1 == comProperty.currentSkuEntity?.advanceSale &&
            (2 != comProperty.presaleEntity?.advanceStatus || 0 == comProperty.currentSkuEntity?.stockAmount)
        ) {
            /* 预售未开始||预售无库存 */
            mView?.setProductCounterData(minCount = 0, maxCount = 0, currentCount = 0, visible = View.GONE)
            comProperty.currentCount = 0
            comProperty.currentSkuEntity?.count = 0U
        } else {
            mView?.setProductCounterData(minCount = 0, maxCount = 0, currentCount = 0, visible = View.VISIBLE)
            comProperty.currentCount = 0
            comProperty.currentSkuEntity?.count = 0U
        }
    }

    /**
     * 设置提示内容-购买场景
     */
    fun setTipsContentForBuy(
        comProperty: ComProperty,
        mView: Contract.View?,
    ) {
        if (0 == comProperty.currentSkuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            mView?.setProductTipStyleTwoVisible(
                visible = View.VISIBLE,
                contentStr = if (1 == comProperty.currentSkuEntity?.miniChannelOpen) {
                    "APP暂不支持购买该商品，请前往西西弗书店官方商城小程序查看"
                } else {
                    "商品暂不支持购买"
                }
            )
            mView?.setProductTipStyleOneVisible(visible = View.GONE)
        } else {
            mView?.setProductTipStyleOneVisible(visible = View.GONE)
            mView?.setProductTipStyleTwoVisible(visible = View.GONE)
        }
    }

    /**
     * 设置提示内容-购买场景
     */
    fun setTipsContentForChoice(
        comProperty: ComProperty,
        mView: Contract.View?,
    ) {
        if (0 == comProperty.currentSkuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            mView?.setProductTipStyleTwoVisible(
                visible = View.VISIBLE,
                contentStr = if (1 == comProperty.currentSkuEntity?.miniChannelOpen) {
                    "APP暂不支持购买该商品，请前往西西弗书店官方商城小程序查看"
                } else {
                    "商品暂不支持购买"
                }
            )
            if (1 == comProperty.currentSkuEntity?.advanceSale &&
                (2 != comProperty.presaleEntity?.advanceStatus || 0 == comProperty.currentSkuEntity?.stockAmount)
            ) {
                /* 预售未开始||预售无库存 */
                mView?.setProductTipStyleOneVisible(visible = View.GONE)
                mView?.setProductTipStyleTwoVisible(visible = View.GONE)
            } else {
                mView?.setProductTipStyleOneVisible(visible = View.GONE)
            }
        } else {
            mView?.setProductTipStyleOneVisible(visible = View.GONE)
            mView?.setProductTipStyleTwoVisible(visible = View.GONE)
        }
    }

    /**
     * 设置活动内容
     */
    fun setActivityContent(
        comProperty: ComProperty,
        mView: Contract.View?,
    ) {
        if (
            (comProperty.currentGoodsType == GoodsType.NORMAL_GOODS &&
                    (0 == comProperty.currentSkuEntity?.appChannelOpen || 0 == comProperty.currentSkuEntity?.onSale ||
                            2 == comProperty.currentSkuEntity?.onSale)) ||
            comProperty.activityListData?.activityList.isNullOrEmpty()
        ) {
            /* (当前选中的是普通商品&&(App销售渠道未开放||待开售||已停售))||没有活动） */
            mView?.setProductActivityVisible(View.GONE)
        } else {
            if (comProperty.activityListData?.activityList?.any {
                    it.activityCode == comProperty.selectGoodsActivityEntity?.activityCode && it.isCanCheck
                } != true
            ) {
                comProperty.isHandChoiceActivity = false
                comProperty.selectGoodsActivityEntity = comProperty.activityListData?.activityList?.find { it.activityCode == comProperty.activityListData?.baseConditionCode }
            }
            mView?.setProductActivityVisible(
                visible = View.VISIBLE,
                data = comProperty.activityListData?.activityList ?: mutableListOf(),
                quantity = comProperty.currentSelectGoodsCount,
                skuCode = comProperty.currentSelectGoodsCode,
                activityCode = comProperty.selectGoodsActivityEntity?.activityCode ?: "",
                isCombo = comProperty.currentGoodsType == GoodsType.COMBO_GOODS
            )
        }
    }

    /**
     * 显示活动不足内容
     */
    fun showActivityTimesCheck(
        mView: Contract.View?,
        data: MutableList<GoodsSkuActivityListResponse.ActivityInfoCheckBean>
    ) {
        val hintList = mutableListOf<String>()
        data.forEach { dataBean ->
            hintList.add("“${dataBean.visibleName}”，还可参与${dataBean.userCanJoinAmount}次")
        }
        mView?.showActivityInsufficient(hintList)
    }

    /**
     * 立即购买
     */
    fun buyNow(
        comProperty: ComProperty,
        requestProductControlStatusBlock: (productSkuCodeList: ArrayList<String>) -> Unit
    ) {
        val productList = ConformityDataTools.assembleSkuCodeList(
            comProperty.currentSkuEntity,
            comProperty.goodsEntity,
            comProperty.selectGoodsActivityEntity,
            comProperty.currentCount,
            comProperty.giftBuyInfo?:ProductBean.SingleSkuGiftEntity()

        )
        comProperty.buyNowProductList.apply {
            clear()
            addAll(productList)
        }
        val productSkuCodeList = productList.filter { !it.isGift }.pick { it.skuId }
        requestProductControlStatusBlock.invoke(productSkuCodeList)
    }

}