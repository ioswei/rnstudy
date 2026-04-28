package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2021/3/30
 */
@Serializable
data class ReportUserRequest(
    /**
     * 被举报人code不能为空
     */
    var beImpeachUserCode: String = "",

    /**
     * 证明图片
     */
    var impeachImage: MutableList<String> = mutableListOf(),

    /**
     * 举报原因 1=淫秽色情、2=营销广告、3=恶意谩骂、4=违法信息、5=虚假谣言、6=诈骗信息、7=其他
     */
    var impeachReasons: String = "",

    /**
     * 举报原因补充说明
     */
    var impeachReasonsReplenish: String = ""
)