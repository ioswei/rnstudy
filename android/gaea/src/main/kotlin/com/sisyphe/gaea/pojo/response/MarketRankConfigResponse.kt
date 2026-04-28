package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class MarketRankConfigResponse(var data: MutableList<MarketRankConfigEntity> = mutableListOf()) : SuperResponse() {


    @Serializable
    data class MarketRankConfigEntity(
        //品类榜类目id
        var categoryCode: String = "",
        var id: Int = 0,
        //前端展示名字
        var name: String = "",
        var sort: Int = 0,
        //类型 1总榜-畅销榜 2总榜-新书榜 3总榜-月榜 4品类榜
        var type: Int = 0,
    )
}