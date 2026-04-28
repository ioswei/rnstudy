package com.sisyphe.share.entity.poster

import kotlinx.serialization.Serializable

/**
 * 盗墓分享数据
 */
@Serializable
data class RobTombSubscribeShareEntity(
    /**
     * 标题
     */
    var title: String = "",
    /**
     * 副标题
     */
    var subtitle: String = "",
    /**
     * 缩略图
     */
    var thumbUrl: String = "",
    var introduce: String = "",
    var postImageUrl: String = "",
    var shareUrl: String = "",
    var stationName: String = "",
    var status: String = "",
    var productName: String = "",
    var productImg: String = "",
    var productDesc: String = "",
    var shareImg: String = "",
    var shareSquareImg: String = "",
    )