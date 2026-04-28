package com.sisyphe.gaea.pojo.request

/**
 * 榜单首页-新书、分类畅销榜列表
 */
@kotlinx.serialization.Serializable
class BrandHomeCommonCategoryListRequest(
    var categoryCode: String? = null
)