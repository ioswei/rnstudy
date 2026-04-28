package com.sisyphe.gaea.pojo.request

import android.os.Parcelable
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.entity.shoppingcart.ProductBean.SingleSkuGiftEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 计算订单价格
 */
@Serializable
open class ConfirmOrderMoneyRequest(

    /**
     * 收货人信息
     */
    var orderConsigneeInfo: OrderConsigneeInfo? = null,

    /**
     * 订单商品明细
     */
    var orderGoodsDetailList: List<OrderDetail> = arrayListOf(),

//    /**
//     * 预售活动Id
//     */
//    var advanceId: String? = null,

    /**
     * 备注
     */
    var memo: String? = null,

    /**
     * 积分
     */
    var predictIntegral: Double = 0.0,

    /**
     * 满赠商品List
     */
    var giftGoodsList: ArrayList<OrderDetail> = arrayListOf(),

    /**
     * 换购商品List
     */
    var redeemGoodsList: List<OrderDetail> = arrayListOf(),

    /**
     * 已选择的换购商品
     */
    var replacementChoiceGood: MutableList<ReplacementChoiceGoodsDTO> = mutableListOf(),

    ) {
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

    @Parcelize
    @Serializable
    data class OrderDetail(
        /**
         * SKU数量
         */
        var quantity: Int = 0,
        /**
         * 购买类型： SKU 商品； COMBO 组合
         */
        var goodsTypeEnum: String = "SKU",

        /**
         * SKU编码
         */
        var skuCode: String = "",

        /**
         * SPU编码
         */
        var spuCode: String? = null,

        /**
         * 活动编码
         */
        var activityInfoCode: String? = null,

        /**
         * 优惠券活动编码
         */
        var couponActivityInfoCode: String? = null,

        /**
         * 优惠券实例编码
         */
        var couponActivityInstanceCode: String? = null,

        /**
         * 购物车id 购物车购买-必传
         */
        var cartId: String? = null,

        /**
         * 换购价
         */
        var redeemPrice: String? = null,

        /**
         * 定价
         */
        var standardPrice: String? = null,

        /**
         * SKU名字 购物车购买-满赠/换购商品必传
         */
        var skuName: String? = null,
        var comboName: String? = null,
        var comboPrice: Double? = null,
        /**
         * 商品组合明细
         */
        var comboDetail: MutableList<ProductBean>? = null,
        /**
         * 正常赠品 REAL_GIFT,激励-发券 COUPON,激励-赠品 GIVE_AWAY,激励-资格码 QUALIFICATION_CODE
         */
        var giftTypeEnum: String = "REAL_GIFT",

        /**
         * 赠品信息
         */
        var singleReachGiftProductInfo: SingleSkuGiftEntity? = null
    ) : Parcelable

//    @Serializable
//    @Parcelize
//    data class SingleReachGiftProduct(
//        val activityCode: String = "",
//        val giftProductList: List<GiftProduct> = arrayListOf(),
//    ) : Parcelable {
//
//        @Serializable
//        @Parcelize
//        data class GiftProduct(
//            var skuCode: String = "",
//            val goodsTypeEnum: ChildrenReadingPlanDetailResponse.ChildrenReadingPlanDetailEntity.ReadingPlanSlaveInfo.ReadingPlanSlaveProductInfo.GoodsType = ChildrenReadingPlanDetailResponse.ChildrenReadingPlanDetailEntity.ReadingPlanSlaveInfo.ReadingPlanSlaveProductInfo.GoodsType.SKU,
//            val giftTypeEnum: String = "",
//            val quantity: Int = 0
//        ) : Parcelable
//    }

    @Serializable
    data class ReplacementChoiceGoodsDTO(
        /**
         * 活动编码
         */
        var activityCode: String = "",
        /**
         * 已选数量
         */
        var quantity: UInt = 0u,
        /**
         * sku编码
         */
        var skuCode: String,
        /**
         * sku名称
         */
        var skuName: String? = "",
    )
}