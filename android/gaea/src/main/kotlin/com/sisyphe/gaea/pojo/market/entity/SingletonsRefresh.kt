package com.sisyphe.gaea.pojo.market.entity

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import kotlinx.serialization.Serializable

@Serializable
data class SingletonsRefreshResponse(
    val data: SingletonsRefreshEntity = SingletonsRefreshEntity()
) : SuperResponse() {

    @Serializable
    data class SingletonsRefreshEntity(
        val marketingLabelList: List<CommodityBasicEntity.LabelEntity> = arrayListOf(),
        val userBehaviorInfo: UserBehaviorEntity = UserBehaviorEntity(),
        val giftProductInfo: CommodityBasicEntity.GiftProductInfo? = null,
    ) {

        @Serializable
        data class UserBehaviorEntity(
            /**
             * 是否收藏
             */
            val collected: Boolean = false,
            /**
             * 是否订阅
             */
            val presaleSubscribed: Boolean = false
        )
    }
}