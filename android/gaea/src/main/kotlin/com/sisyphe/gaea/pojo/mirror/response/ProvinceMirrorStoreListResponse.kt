package com.sisyphe.gaea.pojo.mirror.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ProvinceMirrorStoreListResponse(var data: ArrayList<ProvinceMirrorStoreListEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class ProvinceMirrorStoreListEntity(
        var basePoint: ArrayList<Double> = arrayListOf(),
        var provinceCode: String = "",
        var provinceName: String = "",
        var storeCount: Int = 0,
        /**
         * 是否有头像，o2o引导初音未来头像
         */
        var mapIconUrl: String = "",
    )
}