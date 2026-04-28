package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class NewSearchResultResponse(var data: DataBean? = null) : SuperResponse() {
    @Serializable
    data class DataBean(
        /**
         * 是否被限制，如果被限制，表示当前输入内容包含违禁词
         */
        var restricted: Boolean? = true,
        /**
         * 链路，用于abtest埋点
         */
        var trace: String? = "",

        var hasNext: Boolean = true,

        var pageNum: Int = 1,

        var pageSize: Int = 10,

        var results: ArrayList<DataBeanResult>
    ) {

        @Serializable
        data class DataBeanResult(
            //本地字段
            var isRequest: Boolean = false,
            var spuCode: String = "",
            var spuType: Int = 0,
            var imgUrl: String = "",
            var title: String = "",
            var goodsInfo: String = "",
            var soldOut: Boolean = false,
            var rankInfo: String = "",
            var price: String = "",
            var rollingCopyList: ArrayList<String> = arrayListOf(),
            var presale: Boolean = false,
            var marketingTagList: ArrayList<String> = arrayListOf(),
            var guideTag: String = "",
            var recommendInfo: String = ""
        )
    }
}