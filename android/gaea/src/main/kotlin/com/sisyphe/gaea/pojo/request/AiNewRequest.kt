package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AiNewRequest(
    var inputs: AiNewRequestInput,
    var query: String = "",
    //会话id
    var conversation_id: String = ""
) {

    @Serializable
    data class AiNewRequestInput(
//        //会话id
//        val chatId: String = "",
        //城市名
        val cityAddressName: String = "",
        //纬度
        val glatitude: Double? = null,
        //经度
        var glongitude: Double? = null,
        //门店编码
        var siteCode: String = "",
        //门店名称
        var siteName: String = "",

        var appParams: AppParamsItem = AppParamsItem()
    ) {
        @Serializable
        data class AppParamsItem(
            var sceneCode: String = "",
            var sku_code: String? = null
        )

    }


}