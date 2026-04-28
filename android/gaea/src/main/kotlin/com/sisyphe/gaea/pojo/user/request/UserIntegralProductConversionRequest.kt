package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 积分商品兑换（创建积分订单）
 * @param goodsCode 商品编码,skuCode/套餐编码
 * @param integralExchangeGoodsRuleId 积分兑换商品规则ID
 * @param productType 商品类型skuCode:SKU , 套餐编码:PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
 * @param orderConsigneeInfo 收货地址
 */
@Serializable
open class UserIntegralProductConversionRequest(
    var goodsCode: String,
    var productType: String,
    var integralExchangeGoodsRuleId: String,
    var orderConsigneeInfo: OrderConsigneeInfo? = null
) {
    /**
     * 收货地址
     */
    @Serializable
    data class OrderConsigneeInfo(
        /**
         * 收货地址详细信息
         */
        var addressDetail: String? = null,

        /**
         * 市编码
         */
        var cityCode: String? = null,

        /**
         * 市名称
         */
        var cityName: String? = null,

        /**
         * 收货人名称
         */
        var consignee: String? = null,

        /**
         * 收货人联系电话
         */
        var consigneePhone: String? = null,

        /**
         * 区号
         */
        var consigneePhoneAreaCode: String? = null,

        /**
         * 区编码
         */
        var districtCode: String? = null,

        /**
         * 区名称
         */
        var districtName: String? = null,

        /**
         * 省编码
         */
        var provinceCode: String? = null,

        /**
         * 省名称
         */
        var provinceName: String? = null,

        var lng: Double = 0.0,

        var lat: Double = 0.0,
    )
}