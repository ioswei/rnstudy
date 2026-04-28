package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class AddOrUpdateBabyRequest(
    /**
     * 头像
     */
    var avatar: String = "",
    /**
     * 宝贝code，编辑传，新增不传
     */
    var babyCode: String? = null,
    /**
     * 孩子生日
     */
    var birthdayTime: String = "",
    /**
     * 孩子昵称
     */
    var name: String = "",
    /**
     * 性别 1:男 2:女
     */
    var sex: String = "",
)