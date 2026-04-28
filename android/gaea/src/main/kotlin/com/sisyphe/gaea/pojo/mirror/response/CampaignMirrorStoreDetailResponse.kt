package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CampaignMirrorStoreDetailResponse(var data: DataEntity = DataEntity()) : SuperResponse() {

    @Serializable
    data class DataEntity(
        var stationInfos: ArrayList<CampaignMirrorStoreEntity> = arrayListOf(),
        var activityTitle: String = "",
        var activityIntroduce: String = "",
        var activityStartTime: String = "",
        var activityEndTime: String = "",
    )

    @Serializable
    data class CampaignMirrorStoreEntity(
        var stationCode: String = "",
        var stationName: String = "",
        var showName: String = "",
        var blongitude: String = "",
        var blatitude: String = "",
        var glongitude: String = "",
        var glatitude: String = "",
        var wlongitude: String = "",
        var wlatitude: String = "",
        var stationType: StoreInfoEntity.StationType = StoreInfoEntity.StationType.GREEN,
        var mirrorType: MirrorType = MirrorType.DEFAULT,
        var distance: String = "",
        var provinceAddress: String = "",
        var provinceAddressName: String = "",
        var cityCode: String = "",
        var cityName: String = "",
        var cityAddress: String = "",
        var cityAddressName: String = "",
        var areaAddress: String = "",
        var areaAddressName: String = "",
        /**
         * 是否异常站点
         */
        val errStation: Boolean = false,
    )


    enum class MirrorType {
        /**
         * 标准店
         */
        DEFAULT,

        /**
         * 旅行店
         */
        TRAVEL,

        /**
         * 问闻书店
         */
        WINWILL,
    }
}