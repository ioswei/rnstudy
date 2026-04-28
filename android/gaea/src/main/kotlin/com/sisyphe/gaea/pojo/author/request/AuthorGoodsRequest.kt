package com.sisyphe.gaea.pojo.author.request

import kotlinx.serialization.Serializable

@Serializable
class AuthorGoodsRequest(
    // 作者id
    var authorCode: String = "",
    // 排序：1默认，2价格升序，3价格降序，4销量
    var sort: String = "1",
    //[分页]当前页码
    var pageNum: Int = 1,
    //[分页]每页记录数
    var pageSize: Int = 10,
)
