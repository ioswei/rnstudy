package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class TravelResponse(var data: MutableList<TravelBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class TravelBean(
        var topicCode: String? = null,
        var topicName: String? = null,
        var data: MutableList<GoodsEntity> = mutableListOf()
    )
}
