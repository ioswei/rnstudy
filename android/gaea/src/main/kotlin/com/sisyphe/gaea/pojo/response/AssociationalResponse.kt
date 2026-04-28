package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AssociationalResponse(var data: SearchAssociationalDTO? = null) : SuperResponse() {

    @Serializable
    data class SearchAssociationalDTO(
        /**
         * 是否被限制，如果被限制，表示当前输入内容包含违禁词
         */
        var restricted: Boolean? = false,
        /**
         * 响应结果，如果被限制，则当前字段为空
         */
        var result: ArrayList<AssociationalDTO>? = arrayListOf(),
    )

    @Serializable
    data class AssociationalDTO(
        /**
         * 联想词编码，如果是点击词条进行搜索，GIO埋点需要携带当前参数
         */
        var associationKey: String = "",
        /**
         * 带高亮的联想词
         */
        var associationalTag: MutableList<String> = mutableListOf(),
        /**
         * 联想词 , 在实际搜索时传递此字段
         */
        var associationalWord: String = "",
    )
}