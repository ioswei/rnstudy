package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class HeavyHighValueResponse(var data: PageEntity<HeavyHighValueEntity>? = null) : SuperResponse() {
    @Serializable
    data class HeavyHighValueEntity(
        var imgUrl: String = "",
        var videoUrl: String = "",
        var cardBackgroundColor: String = "",
        var spuName: String = "",
        var authorName: String = "",
        var cardTextColor: Int = 0,
        var recommendText: String = "",
        var spuType: Int = 0,
        var labelType: String = "",
        var spuCode: String = "",
        //标签文案
        var label: String = "",
        //出版社名称
        var pressName: String = ""
    )
}



