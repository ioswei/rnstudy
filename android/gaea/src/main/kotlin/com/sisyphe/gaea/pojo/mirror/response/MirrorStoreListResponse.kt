package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class MirrorStoreListResponse(var data: MirrorStoreListEntity = MirrorStoreListEntity()) : SuperResponse() {

    @Serializable
    data class MirrorStoreListEntity(
        /**
         * 镜像店门店信息列表
         */
        var list: ArrayList<StoreInfoEntity> = arrayListOf(),
        /**
         * 数据来源
         */
        var stationInfoType: StationInfoType = StationInfoType.RECOMMEND
    ) {

        enum class StationInfoType {
            /**
             * 定位匹配门店（附近门店）
             */
            MATCHING,

            /**
             * 推荐门店
             */
            RECOMMEND
        }
    }
}