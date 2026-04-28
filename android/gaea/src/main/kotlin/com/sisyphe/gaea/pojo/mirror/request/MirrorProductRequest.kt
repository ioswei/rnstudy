package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class MirrorProductRequest(
    //前台类目code(type==2)
    var frontCategoryCode: String? = null,
    //区位编号code(type==1)
    var currentZoneDetail: String? = null,
    //标签code(type==3)
    var tagCode: String? = null,
    //站点编号
    var stationCode: String,
    //类型 1区位-currentZoneDetail 2前台类目-frontCategoryCode(选传frontCategoryCode/productAreaType之一),3标签-tagCode
    var type: Int? = null,
    //[分页]当前页码
    var pageNum: Int = 1,
    //[分页]每页记录数
    var pageSize: Int = 10,
    // 1重磅单品、2重点畅销、3主题推荐
    var refCode: String? = null,
    // 旅行:TRAVEL、行者:WALKER...
    var topicCode: String? = null,
    var orderDirection: String? = null,
    var orderField: ArrayList<String> = arrayListOf()
)