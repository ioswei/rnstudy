package com.sisyphe.market.dialog.specSelector.presenter

import android.graphics.Color
import android.view.View
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.ConformityDataTools
import com.sisyphe.market.dialog.specSelector.model.NewcomerModel

/**
 * 新人规格选择
 */
class NewcomerPresenter(private val mView: Contract.View?) : BasePresenter(mView) {

    private var goodsEntity: GoodsEntity? = null
    private var spuCode: String = ""
    private var currentSkuEntity: SkuEntity? = null
    private var currentSelectSkuCode: String = ""
    private var currentCount: Int = 0
    private var isSelectAllProperties: Boolean = false

    init {
        mModel = NewcomerModel(this)
        mView?.setNormalProductVisible(View.VISIBLE)
        mView?.setAddShoppingCartButtonVisible(View.GONE)
        mView?.setComboAddShoppingAndBuyButtonVisible(View.GONE)
        mView?.setBuyNowButtonStyle(textStr = "确定")
    }

    override fun initData(
        data: MutableMap<String, Any>,
        property: ComProperty?,
        isNotRequestData: Boolean?
    ) {
        super.initData(data = data, property = property, isNotRequestData = isNotRequestData)
        spuCode = data["spuCode"].toString()
        mModel?.getProductInfo(spuCode = spuCode)
    }

    override fun remindReplenishmentCallBack(isSuccess: Boolean?, errorMessage: String?) {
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

    override fun propertiesSelectCallBack(
        selectTip: String,
        skuState: String,
        priceRange: String,
        inventory: Int,
        skuEntity: SkuEntity?
    ) {
        skuEntity?.let {
            isSelectAllProperties = true
            // 切换的规格非等于当前规格
            if (it.skuCode != currentSelectSkuCode) {
                currentSkuEntity = it
                currentSelectSkuCode = it.skuCode
                mModel?.getProductInfo(spuCode)
            }
        } ?: run {
            isSelectAllProperties = false
        }
    }

    override fun productCounterCallBack(count: Int, isActionEditor: Boolean) {
        currentCount = count
    }

    override fun clickBuyNowButtonCallBack() {
        if (0 < (currentSkuEntity?.stockAmount ?: 0)) {
            currentSkuEntity?.let { skuEntity ->
                if (currentCount > 0) {
                    val data = goodsEntity?.let {
                        ConformityDataTools.getToOrderConfirmProductData(
                            it,
                            skuEntity,
                            currentCount
                        )
                    }
                    data?.let {
                        jumpConfirmOrder(
                            productBeans = it,
                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE
                        )
                    }
                } else {
                    mView?.showToast("请添加数量")
                }
            } ?: run {
                mView?.showToast("请选择规格")
            }
        } else {
            // 补货提醒
            if (mView?.judgmentLoginAndBack(true) == true) {
                if (isSelectAllProperties) {
                    goodsEntity?.let {
                        currentSkuEntity?.let { it1 ->
                            mModel?.requestRemindReplenishment(
                                it.spuCode,
                                it1.skuCode
                            )
                        }
                    }
                } else {
                    mView.showToast("请选择规格")
                }
            }
        }
    }

    override fun setProductInfo(goodsEntity: GoodsEntity) {
        recombination(goodsEntity)
        this.goodsEntity = goodsEntity
        setViewData()
    }

    /**
     * 设置界面数据
     */
    private fun setViewData() {
        if (currentSelectSkuCode.isEmpty()) {
            currentSelectSkuCode = goodsEntity?.displaySkuCode ?: ""
            currentSkuEntity = goodsEntity?.skus?.find {
                it.skuCode == (goodsEntity?.displaySkuCode ?: "")
            }
        }
        currentSkuEntity?.let { goodsEntity?.let { it1 -> mView?.setNormalProductData(it, it1) } }
        goodsEntity?.let { mView?.setPropertiesSelectData(it, currentSelectSkuCode) }
        setProductCounterData()
        formatButtonStyle()
    }

    /**
     * 设置计数器数量
     */
    private fun setProductCounterData() {
        currentSkuEntity?.let {
            val minCount = if (it.quantityLimit > 0 && it.stockAmount > 0) {
                1
            } else {
                0
            }
            val maxCount = if (it.quantityLimit > 0 && it.stockAmount > 0) {
                if (it.quantityLimit > it.stockAmount) {
                    it.stockAmount
                } else {
                    it.quantityLimit
                }
            } else {
                0
            }
            mView?.setProductCounterData(minCount, maxCount, currentCount)
        } ?: run {
            mView?.setProductCounterData(0, 0, 0)
        }
    }

    /**
     * 设置确认按钮样式
     */
    private fun formatButtonStyle() {
        if (1 == (currentSkuEntity?.onSale ?: 0)) {
            if (0 < (currentSkuEntity?.stockAmount ?: 0)) {
                mView?.setBuyNowButtonStyle(
                    textStr = "确定",
                    textColor = Color.WHITE,
                    backGroundColor = Color.parseColor("#046626")
                )
            } else {
                mView?.setBuyNowButtonStyle(
                    textStr = "到货提醒",
                    textColor = Color.WHITE,
                    backGroundColor = Color.parseColor("#D7A462")
                )
            }
        } else {
            mView?.setBuyNowButtonStyle(
                textStr = "商品暂不可购买",
                textColor = Color.WHITE,
                backGroundColor = Color.parseColor("#FFCCCCCC"),
                isEnabled = false
            )
        }
    }
}