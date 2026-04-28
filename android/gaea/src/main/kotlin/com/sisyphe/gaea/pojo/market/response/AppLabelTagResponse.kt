package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class AppLabelTagResponse(var data: ArrayList<TagEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class TagEntity(var tagType: Int = 0, var code: String = "", var name: String = "", var _isChecked: Boolean = false)
}