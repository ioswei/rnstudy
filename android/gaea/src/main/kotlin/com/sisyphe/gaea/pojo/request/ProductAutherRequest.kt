package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ProductAutherRequest(
    /**
     * 作者类型,直接中文展示: 1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释.为空则查全部类型
     */
    var authorType:Int ?= 0,

    /**
     * 商品spuCode
     */
    var spuCode:String=""
)
