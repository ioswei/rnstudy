package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 保存用户选择选择的AI推荐标签
 */
@Serializable
data class ShopAroundDetailTagCodeRequest(
    var tagCodeList: ArrayList<String>
)