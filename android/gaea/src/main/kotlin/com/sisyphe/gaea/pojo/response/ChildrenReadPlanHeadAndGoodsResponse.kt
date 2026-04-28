package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse


@kotlinx.serialization.Serializable
data class ChildrenReadPlanHeadAndGoodsResponse(var data :ChildrenReadPlanHeadAndGoodsEntity = ChildrenReadPlanHeadAndGoodsEntity()):SuperResponse(){

    @kotlinx.serialization.Serializable
    data class ChildrenReadPlanHeadAndGoodsEntity(
        var readingPlanName:String = "",
        var readingPlanSlaveInfos:ArrayList<ChildrenReadingPlanDetailResponse.ChildrenReadingPlanDetailEntity.ReadingPlanSlaveInfo> = arrayListOf()
    )
}
