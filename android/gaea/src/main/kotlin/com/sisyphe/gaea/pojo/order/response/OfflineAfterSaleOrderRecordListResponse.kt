package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity

@kotlinx.serialization.Serializable
data class OfflineAfterSaleOrderRecordListResponse(var data: PageEntity<OfflineAfterSaleOrderRecordEntity> = PageEntity()) : SuperResponse()

@kotlinx.serialization.Serializable
data class OfflineAfterSaleOrderRecordEntity(
    /**
     * 实际退款金额
     */
    var actualProductRefundAmount: Double = 0.0,

    /**
     * 售后单号
     */
    var afterSaleOrderCode: String = "",

    /**
     * 售后类型
     */
    var afterSaleType: AfterSaleType = AfterSaleType.REFUND,

    /**
     * 售后类型文案
     */
    var afterSaleTypeMark: String = "",

    /**
     * 售后时间
     */
    var createTime: String = "",

    /**
     * 售后订单商品列表
     */
    var goodsList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

    /**
     * 储值卡列表
     */
    var askCardList: ArrayList<AskCardEntity> = arrayListOf(),

    /**
     * 订单内附加商品信息列表
     */
    var additionalList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

    /**
     * 订单内赠品信息列表
     */
    var giftList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

    /**
     * 售后成功标记
     */
    var orderStatusSuccessMark: String = "",

    /**
     * 售后成功标记文案
     */
    var orderStatusSuccessShowMark: String = "",

    /**
     * 退款方式
     */
    var returnPayInfoList: ArrayList<OfflineOrderDetailResponse.PayInfoEntity> = arrayListOf(),

    /**
     * 原订单下单时间
     */
    var sourceCreateTime: String = "",

    /**
     * 原订单编码
     */
    var sourceOrderCode: String = "",

    /**
     * 原订单下单门店
     */
    var sourceStationName: String = ""
) {

    enum class AfterSaleType {
        /**
         * 退款
         */
        REFUND,

        /**
         * 退货
         */
        RETURN_GOODS,

        /**
         * 换货
         */
        EXCHANGE,

        /**
         * 撤回
         */
        WITHDRAW,

        /**
         * 拒收货物
         */
        REFUND_INTERCEPT_GOODS
    }
}