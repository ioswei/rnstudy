package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.shoppingcart.ShoppingCartEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.ConfirmOrderMoneyRequest
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class OptimalPriceCalculatorResponse(var data: DataEntity) : SuperResponse() {

    @Parcelize
    @Serializable
    data class DataEntity(
        /**
         * 选中的sku数量
         */
        var amount: Int = 0,
        /**
         * 优惠金额
         */
        var discountAmount: Double = 0.0,
        /**
         * 商品总价(选中商品原价)
         */
        var totalPrice: Double = 0.00,
        /**
         * 最优解相关
         */
        var bastActivity: ShoppingCartEntity.OptimalEntity? = null,
        /**
         * 赠品信息
         */
        var giftGoodsList: List<ConfirmOrderMoneyRequest.OrderDetail>? = null,
        /**
         * 商品信息
         */
        var productInfos: List<ConfirmOrderMoneyRequest.OrderDetail>? = null,

        /**
         * 优惠明细
         */
        var discountGoodsDetailList: List<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>? = null,
    ) : Parcelable
}