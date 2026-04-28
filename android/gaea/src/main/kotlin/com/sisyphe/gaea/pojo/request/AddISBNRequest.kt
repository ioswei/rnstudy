package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AddISBNRequest(
    /**
     * isbn
     */
    var isbn: String? = null,
    /**
     * 作者
     */
    var author: String? = null,
    /**
     * 图书名称
     */
    var goodsName: String? = null,
    /**
     * 封面
     */
    var pic: String? = null,
)