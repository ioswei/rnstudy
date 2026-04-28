package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
class MirrorStoreNewResponse(var data: PageEntity<ListBean> = PageEntity()) : SuperResponse() {

    @Serializable
    data class ListBean(
        var arrivalTime: String? = null,
        var goodsList: MutableList<GoodsEntity> = mutableListOf()
    )
}