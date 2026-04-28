package com.sisyphe.market.dialog.specSelector.common

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.View
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.mobile.R

object ButtonStyleTools {

    /**
     * 获取活动详情加购按钮样式
     */
    fun getCouponAddShoppingCartButtonStyle(
        skuEntity: SkuEntity?,
        comProperty: ComProperty,
        presaleEntity: PreSaleEntity?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean, visible: Int) -> Unit
    ) {
        var contentStr = "加入购物车"
        val textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        var isVisible = View.GONE
        if (0 == skuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            contentStr = "确定"
        } else if (!comProperty.isBelongActivity) {
            contentStr = "当前商品不可参与该活动"
        } else if (0 == skuEntity?.onSale) {
            /* 待开售 */
            contentStr = String.format("开售时间：%s", skuEntity.onSaleTime)
        } else if (1 == skuEntity?.onSale) {
            /* 销售中 */
            if (1 == skuEntity.advanceSale) {
                /* 预售 */
                getPreSaleAddShoppingCartButtonStyle(
                    skuEntity, presaleEntity, dialogEntrance
                ) { contentStr1, backGroundColor1, isEnabled1, visible1 ->
                    contentStr = contentStr1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                    isVisible = visible1
                }
            } else {
                /* 非预售 */
                getNormalSaleAddShoppingCartButtonStyle(
                    skuEntity, dialogEntrance
                ) { contentStr1, backGroundColor1, isEnabled1, visible1 ->
                    contentStr = contentStr1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                    isVisible = visible1
                }
            }
        } else {
            /* 停售 */
            contentStr = if (skuEntity?.onSaleCopyrighting.isNullOrEmpty()) {
                String.format("%s", "商品暂不可购买")
            } else {
                skuEntity?.onSaleCopyrighting ?: ""
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled, isVisible)
    }

    /**
     * 获取加购按钮样式
     */
    fun getAddShoppingCartButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean, visible: Int) -> Unit
    ) {
        var contentStr = "加入购物车"
        val textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        var isVisible = View.GONE
        if (0 == skuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            contentStr = "确定"
        } else if (0 == skuEntity?.onSale) {
            /* 待开售 */
            contentStr = String.format("开售时间：%s", skuEntity.onSaleTime)
        } else if (1 == skuEntity?.onSale) {
            /* 销售中 */
            if (1 == skuEntity.advanceSale) {
                /* 预售 */
                getPreSaleAddShoppingCartButtonStyle(
                    skuEntity, presaleEntity, dialogEntrance
                ) { contentStr1, backGroundColor1, isEnabled1, visible1 ->
                    contentStr = contentStr1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                    isVisible = visible1
                }
            } else {
                /* 非预售 */
                getNormalSaleAddShoppingCartButtonStyle(
                    skuEntity, dialogEntrance
                ) { contentStr1, backGroundColor1, isEnabled1, visible1 ->
                    contentStr = contentStr1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                    isVisible = visible1
                }
            }
        } else {
            /* 停售 */
            contentStr = if (skuEntity?.onSaleCopyrighting.isNullOrEmpty()) {
                String.format("%s", "商品暂不可购买")
            } else {
                skuEntity?.onSaleCopyrighting ?: ""
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled, isVisible)
    }

    /**
     * 获取预售加入购物车按钮样式
     */
    private fun getPreSaleAddShoppingCartButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, backGroundColor: Int, isEnabled: Boolean, visible: Int) -> Unit
    ) {
        var contentStr = "加入购物车"
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        /* 非商品详情切换规格、预售未开始、预售无库存 */
        var isVisible = View.GONE
        when (presaleEntity?.advanceStatus) {
            /* 预售未开始 */
            1 -> {
                contentStr = "预售未开始"
            }
            /* 预售中 */
            2 -> {
                if (0 == skuEntity?.stockAmount) {
                    /* 预售无库存 */
                    contentStr = "预售已售罄"
                } else {
                    /* 预售有库存 */
                    isVisible = View.VISIBLE
                    contentStr =
                        if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT) {
                            "加入购物车"
                        } else {
                            "确定"
                        }
                    if (0 < (skuEntity?.stockAmountWithUser ?: 0)) {
                        backGroundColor =
                            if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT) {
                                Color.parseColor("#D7A462")
                            } else {
                                Color.parseColor("#046626")
                            }
                        isEnabled = true
                    }
                }
            }
        }
        block.invoke(contentStr, backGroundColor, isEnabled, isVisible)
    }

    /**
     * 获取普通加入购物车按钮样式
     */
    private fun getNormalSaleAddShoppingCartButtonStyle(
        skuEntity: SkuEntity?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, backGroundColor: Int, isEnabled: Boolean, visible: Int) -> Unit
    ) {
        val contentStr: String
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        /* 非商品详情切换规格、无库存 */
        var isVisible = View.GONE
        if (0 < ((skuEntity?.stockAmount) ?: 0)) {
            /* 有库存 */
            isVisible = View.VISIBLE
            contentStr =
                if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT) {
                    "加入购物车"
                } else {
                    "确定"
                }
            if (0 < ((skuEntity?.stockAmountWithUser) ?: 0)) {
                /* 用户还未达到限制购买数量 */
                backGroundColor =
                    if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT) {
                        Color.parseColor("#D7A462")
                    } else {
                        Color.parseColor("#046626")
                    }
                isEnabled = true
            }
        } else {
            /* 无库存 */
            contentStr = "到货提醒"
            backGroundColor = Color.parseColor("#DBAD72")
            isEnabled = true
        }
        block.invoke(contentStr, backGroundColor, isEnabled, isVisible)
    }

    /**
     * 获取确认按钮样式
     */
    fun getSureButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        activityListData: GoodsSkuActivityListResponse.DataBean?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var contentStr = ""
        var textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        if (0 == skuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            contentStr = "确定"
        } else if (0 == skuEntity?.onSale) {
            /* 待开售 */
            contentStr = String.format("开售时间：%s", skuEntity.onSaleTime)
        } else if (1 == skuEntity?.onSale) {
            /* 销售中 */
            if (1 == skuEntity.advanceSale) {
                /* 预售 */
                getPreSaleSureButtonStyle(
                    skuEntity, presaleEntity, activityListData
                ) { contentStr1, textColor1, backGroundColor1, isEnabled1 ->
                    contentStr = contentStr1
                    textColor = textColor1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                }
            } else {
                /* 非预售 */
                getNormalSaleSureButtonStyle(
                    skuEntity, activityListData, dialogEntrance
                ) { contentStr1, textColor1, backGroundColor1, isEnabled1 ->
                    contentStr = contentStr1
                    textColor = textColor1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                }
            }
        } else {
            /* 停售 */
            contentStr = if (skuEntity?.onSaleCopyrighting.isNullOrEmpty()) {
                String.format("%s", "商品暂不可购买")
            } else {
                skuEntity?.onSaleCopyrighting ?: ""
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled)
    }

    /**
     * 获取预售购买按钮样式
     */
    private fun getPreSaleSureButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        activityListData: GoodsSkuActivityListResponse.DataBean?,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var isCouponHadGet = false
        activityListData?.activityList?.forEach {
            if (it.localActivityStatus == 1 && it.activityType == "COUPON" && !it.receive) {
                isCouponHadGet = true
            }
        }

        var contentStr = ""
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        when (presaleEntity?.advanceStatus) {
            /* 预售未开始 */
            1 -> {
                contentStr = "预售未开始"
            }
            /* 预售中 */
            2 -> {
                if (0 == skuEntity?.stockAmount) {
                    /* 预售无库存 */
                    contentStr = "预售已售罄"
                } else {
                    /* 预售有库存 */
                    if (0 == skuEntity?.stockAmountWithUser) {
                        contentStr = "预售购买"
                    } else {
                        contentStr = if (isCouponHadGet) {
//                            "领券购买"
                            "预售购买"
                        } else {
                            "预售购买"
                        }
                        backGroundColor = Color.parseColor("#046626")
                        isEnabled = true
                    }
                }
            }
        }
        block.invoke(contentStr, Color.WHITE, backGroundColor, isEnabled)
    }

    /**
     * 获取普通购买按钮样式
     */
    private fun getNormalSaleSureButtonStyle(
        skuEntity: SkuEntity?,
        activityListData: GoodsSkuActivityListResponse.DataBean?,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var isCouponHadGet = false
        activityListData?.activityList?.forEach {
            if (it.localActivityStatus == 1 && it.activityType == "COUPON" && !it.receive) {
                isCouponHadGet = true
            }
        }

        val contentStr: String
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        if (0 < ((skuEntity?.stockAmount) ?: 0)) {
            /* 有库存 */
            if (0 < ((skuEntity?.stockAmountWithUser) ?: 0)) {
                /* 用户还未达到限制购买数量 */
                contentStr = if (isCouponHadGet) {
                    "领券购买"
                } else {
                    getNormalSureButtonStr(dialogEntrance)
                }
                backGroundColor = Color.parseColor("#046626")
                isEnabled = true
            } else {
                /* 用户可购买名额已用完 */
                contentStr = getNormalSureButtonStr(dialogEntrance)
            }
        } else {
            /* 无库存 */
            contentStr = "到货提醒"
            backGroundColor = Color.parseColor("#DBAD72")
            isEnabled = true
        }
        block.invoke(contentStr, Color.WHITE, backGroundColor, isEnabled)
    }

    /**
     * 获取组合商品立即购买按钮状态
     */
    fun getComboSureButtonStyle(
        productGroupEntity: ProductGroupResponse.ProductGroupEntity,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        activityListData: GoodsSkuActivityListResponse.DataBean? = null,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var isCouponHadGet = false
        activityListData?.activityList?.forEach {
            if (it.localActivityStatus == 1 && it.activityType == "COUPON" && !it.receive) {
                isCouponHadGet = true
            }
        }
        var contentStr = ""
        val textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        val isEnabled =
            (dialogEntrance != IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE)
        when (productGroupEntity.comboPreSaleControl) {
            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                contentStr = "预售购买"
                backGroundColor = Color.parseColor("#046626")
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                contentStr = if (isCouponHadGet) {
                    "领券购买"
                } else {
                    getNormalSureButtonStr(dialogEntrance)
                }
                backGroundColor = Color.parseColor("#046626")
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH -> {
                contentStr = "库存不足"
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADVANCE_NOT_STARTED -> {
                contentStr = "预售未开始"
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled)
    }

    /**
     * 获取商品正常时确定按钮文字内容
     */
    private fun getNormalSureButtonStr(dialogEntrance: IProductDetailDialogGlue.DialogEntrance): String {
        return when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                "立即购买"
            }

            else -> {
                "确定"
            }
        }
    }

    /**
     * 获取组合商品加入购物车按钮状态
     */
    fun getComboAddShoppingCartButtonStyle(
        productGroupEntity: ProductGroupResponse.ProductGroupEntity,
        dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var contentStr = ""
        val textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled =
            (dialogEntrance != IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE)
        when (productGroupEntity.comboPreSaleControl) {
            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                /* 预售购买 */
                contentStr = "确定"
                isEnabled = false
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                contentStr = getNormalAddShoppingCartButtonStr(dialogEntrance)
                backGroundColor = getNormalAddShoppingCartButtonBg(dialogEntrance)
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH -> {
                /* 库存不足 */
                contentStr = "确定"
                isEnabled = false
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADVANCE_NOT_STARTED -> {
                /* 预售未开始 */
                contentStr = "确定"
                isEnabled = false
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled)
    }

    /**
     * 获取商品正常时确定按钮背景颜色
     */
    private fun getNormalAddShoppingCartButtonStr(dialogEntrance: IProductDetailDialogGlue.DialogEntrance): String {
        return when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                "加入购物车"
            }

            else -> {
                "确定"
            }
        }
    }

    /**
     * 获取商品正常时确定按钮文字内容
     */
    private fun getNormalAddShoppingCartButtonBg(dialogEntrance: IProductDetailDialogGlue.DialogEntrance): Int {
        return when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                Color.parseColor("#D7A462")
            }

            else -> {
                Color.parseColor("#046626")
            }
        }
    }

    /**
     * 购物车切换规格-获取确认按钮样式
     */
    fun getSoppingCartChoiceSureButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var contentStr = ""
        var textColor = Color.WHITE
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        if (0 == skuEntity?.appChannelOpen) {
            /* App销售渠道未开放 */
            contentStr = "确定"
        } else if (0 == skuEntity?.onSale) {
            /* 待开售 */
            contentStr = String.format("开售时间：%s", skuEntity.onSaleTime)
        } else if (1 == skuEntity?.onSale) {
            /* 销售中 */
            if (1 == skuEntity.advanceSale) {
                /* 预售 */
                getSoppingCartChoicePreSaleSureButtonStyle(
                    skuEntity, presaleEntity
                ) { contentStr1, textColor1, backGroundColor1, isEnabled1 ->
                    contentStr = contentStr1
                    textColor = textColor1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                }
            } else {
                /* 非预售 */
                getSoppingCartChoiceNormalSaleSureButtonStyle(
                    skuEntity
                ) { contentStr1, textColor1, backGroundColor1, isEnabled1 ->
                    contentStr = contentStr1
                    textColor = textColor1
                    backGroundColor = backGroundColor1
                    isEnabled = isEnabled1
                }
            }
        } else {
            /* 停售 */
            contentStr = if (skuEntity?.onSaleCopyrighting.isNullOrEmpty()) {
                String.format("%s", "商品暂不可购买")
            } else {
                skuEntity?.onSaleCopyrighting ?: ""
            }
        }
        block.invoke(contentStr, textColor, backGroundColor, isEnabled)
    }

    /**
     * 购物车切换规格-获取预售购买按钮样式
     */
    private fun getSoppingCartChoicePreSaleSureButtonStyle(
        skuEntity: SkuEntity?,
        presaleEntity: PreSaleEntity?,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        var contentStr = ""
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        when (presaleEntity?.advanceStatus) {
            /* 预售未开始 */
            1 -> {
                contentStr = "预售未开始"
            }
            /* 预售中 */
            2 -> {
                if (0 == skuEntity?.stockAmount) {
                    /* 预售无库存 */
                    contentStr = "预售已售罄"
                } else {
                    /* 预售有库存 */
                    contentStr = "确定"
                    if (0 != skuEntity?.stockAmountWithUser) {
                        backGroundColor = Color.parseColor("#046626")
                        isEnabled = true
                    }
                }
            }
        }
        block.invoke(contentStr, Color.WHITE, backGroundColor, isEnabled)
    }

    /**
     * 购物车切换规格-获取普通购买按钮样式
     */
    private fun getSoppingCartChoiceNormalSaleSureButtonStyle(
        skuEntity: SkuEntity?,
        block: (contentStr: String, textColor: Int, backGroundColor: Int, isEnabled: Boolean) -> Unit
    ) {
        val contentStr: String
        var backGroundColor = Color.parseColor("#FFCCCCCC")
        var isEnabled = false
        if (0 < ((skuEntity?.stockAmount) ?: 0)) {
            /* 有库存 */
            contentStr = "确定"
            if (0 < ((skuEntity?.stockAmountWithUser) ?: 0)) {
                /* 用户还未达到限制购买数量 */
                backGroundColor = Color.parseColor("#046626")
                isEnabled = true
            }
        } else {
            /* 无库存 */
            contentStr = "到货提醒"
            backGroundColor = Color.parseColor("#DBAD72")
            isEnabled = true
        }
        block.invoke(contentStr, Color.WHITE, backGroundColor, isEnabled)
    }

    fun ColorCorrection(context: Context, color: Int, isFull: Boolean = true): Drawable {

        when (color) {
            Color.parseColor("#D7A462") -> {
                return if (isFull) {
                    context.resources.getDrawable(R.drawable.bg_spec_add_shopping_card_1)
                } else {
                    context.resources.getDrawable(R.drawable.bg_spec_add_shopping_card)
                }
            }

            //无库存-到货提醒DBAD72
            Color.parseColor("#DBAD72") -> {
                return context.resources.getDrawable(R.drawable.bg_spec_arrival_reminder)
            }
            Color.parseColor("#046626") -> {
                return if (isFull) {
                    context.resources.getDrawable(R.drawable.bg_spec_sure)
                } else {
                    context.resources.getDrawable(R.drawable.bg_spec_sure_1)
                }
            }
            Color.parseColor("#FFCCCCCC") -> {
                return context.resources.getDrawable(R.drawable.bg_spec_gray)
            }
            else -> {
                return context.resources.getDrawable(R.drawable.bg_spec_sure)
            }
        }

    }

}


