package com.sisyphe.im.bean

/**
 *Created by chm
 *on 2020/11/18
 */
data class GoodsBean(
    var imgUrl: String? = null,
    var spuName: String = "",
    var spuType: Int = -1,
    var spuCode: String = "",
    var salePrice: String = "",
    var describe: String = ""
)