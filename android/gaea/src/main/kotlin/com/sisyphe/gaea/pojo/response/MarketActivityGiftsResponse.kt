package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import kotlinx.serialization.Serializable

/**
 * 查询活动对应换购-满赠商品
 */
@Serializable
data class MarketActivityGiftsResponse(val data: ResponseData = ResponseData()) : SuperResponse() {

    @Serializable
    data class ResponseData(
        /**
         * 可兑换多少种商品
         */
        val categoryAmount: Int = 0,
        /**
         * 赠品列表
         */
        val gifts: List<ActivityGiftGoodsEntity> = arrayListOf(),
        /**
         * 选中的skuCode列表
         */
        val selectedSkuCodeList: List<String> = arrayListOf(),
    )
}