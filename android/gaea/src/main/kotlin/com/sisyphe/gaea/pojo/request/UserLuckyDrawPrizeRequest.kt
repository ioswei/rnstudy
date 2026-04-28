package com.sisyphe.gaea.pojo.request

import com.sisyphe.gaea.pojo.user.bean.DrawActionType
import kotlinx.serialization.Serializable

@Serializable
data class UserLuckyDrawPrizeRequest(
    /**
     * 活动ID
     */
    var activityId: String,
    /**
     * 再抽一次的消耗令牌
     */
    var againToken: String? = null,

    /**
     * 抽奖行为
     */
    var lotteryDrawAction:String?= DrawActionType.ONE.name
)