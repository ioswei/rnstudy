package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.DiscountComboEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 计算订单价格
 */
@Serializable
data class ConfirmOrderMoneyResponseX(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    class DataBean {
        /**
         * 运费(原价)
         */
        var freightAmount: Double = 0.0

        var freightDiscountAmount: Double = 0.0

        var integral: Double = 0.0

        var productDiscountAmount: Double = 0.0

        var totalAmount: Double = 0.0

        /**
         * 应付金额
         */
        var tradeAmount: Double = 0.0

        /**
         * 应付运费
         */
        var tradeFreightAmount: Double = 0.0

        /**
         * 满赠商品List
         */
        val giftGoodsList: ArrayList<ActivityGiftGoodsEntity> = arrayListOf()

        /**
         * 正常商品List
         */
        val normalGoodsList: List<ProductBean> = arrayListOf()

        /**
         * 订单活动优惠信息
         */
        var discountGoodsDetailList: MutableList<DiscountGoodsEntity> = mutableListOf()

        /**
         * 商品组合优惠信息
         */
        var comboDiscountInfos: MutableList<DiscountComboEntity> = mutableListOf()

        /**
         * 运费优惠明细
         */
        var freightDiscountDetailList: MutableList<FreightDiscountDetailEntity> = mutableListOf()

        /**
         * 套餐优惠总金额
         */
        var comboTotalDiscountAmount: Double = 0.0

        /**
         * 优惠总金额：条件活动优惠+券优惠+套餐优惠
         */
        var totalDiscountAmount: Double = 0.0

        /**
         * 活动优惠总金额
         */
        var activityTotalDiscountAmount: Double = 0.0

        /**
         * 活动是否失效 true=选择了活动，但是现在失效了、 false=无活动
         */
        var activityIsInvalid: Boolean = false

        /**
         * 优惠券明细
         */
        var couponDetail: MutableList<GoodsActivityEntity>? = null

        /**
         * 换购商品列表
         */
        var replacementGoods: MutableList<ReplacementGoodsEntity> = mutableListOf()

        /**
         * 换购报错提示
         */
        var replaceMessage: String = ""
    }

    @Parcelize
    @Serializable
    data class DiscountGoodsEntity(var activityName: String = "", var discountPrice: Double = 0.0) : Parcelable

    @Parcelize
    @Serializable
    data class FreightDiscountDetailEntity(
        /**
         * 活动编码
         */
        var activityCode: String = "",
        /**
         * 活动名称 (其实是用户可见的活动名称)
         */
        var activityName: String = "",
        /**
         * 优惠金额
         */
        var discountPrice: Double = 0.0,
    ) : Parcelable

    @Parcelize
    @Serializable
    data class ReplacementGoodsEntity(
        /**
         * 活动编码
         */
        var activityCode: String = "",
        /**
         * 差价
         */
        var difference: Double = 0.00,
        /**
         * 优惠后的价格
         */
        var discount: Double = 0.00,
        /**
         * 背景图片url
         */
        var imgUrl: String = "",
        /**
         * 价格
         */
        var price: Double = 0.00,
        /**
         * sku编码
         */
        var skuCode: String = "",

        var spuCode: String = "",
        /**
         * sku名称
         */
        var skuName: String = "",
        /**
         * 已选数量
         */
        var quantity: UInt = 0u,
        /**
         * 库存
         */
        var stock: Int = 0,
        /**
         * 1书3非书
         */
        var spuType: Int? = 1,
        /**
         * 本地修改后已选数量(默认必须-1，参与逻辑处理，不要改变)
         */
        @Transient
        var newQuantity: Int = -1,
        /**
         * 是否可继续加数量
         */
        var addCommand: Boolean = true,
    ) : Parcelable {
        var useQuantity: Int = 0
            get() {
                return if (newQuantity == -1) {
                    quantity.toInt()
                } else {
                    newQuantity
                }
            }
    }
}