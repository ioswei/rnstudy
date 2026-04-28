package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable


@Serializable
data class ReadPlanActivityResponse(var data:ReadPlanActivityEntity = ReadPlanActivityEntity()):SuperResponse(){

    @Serializable
    data class ReadPlanActivityEntity(var baseActivityDTOList:ArrayList<GoodsActivityEntity> = arrayListOf())
}
