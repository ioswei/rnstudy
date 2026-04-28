package com.sisyphe.gaea.pojo.mirror.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class CampaignMirrorStoreListResponse(var data: DataEntity = DataEntity()) : SuperResponse() {
    @Parcelize
    @Serializable
    data class DataEntity(var storeActivityInfoList: ArrayList<CampaignMirrorStoreEntity> = arrayListOf()) : Parcelable


    @Parcelize
    @Serializable
    data class CampaignMirrorStoreEntity(
        var activityIntroduce: String = "", //活动介绍
        var activityTitle: String = "",//活动标题
        var mapIconUrl: String = "",//地图图标图片
        var id: String = "",//主键id
        var stationInfos: ArrayList<StoreInfoEntity> = arrayListOf()//门店信息列表
    ) : Parcelable
}