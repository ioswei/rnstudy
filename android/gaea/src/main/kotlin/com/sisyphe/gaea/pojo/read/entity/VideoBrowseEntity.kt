package com.sisyphe.gaea.pojo.read.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 视频详情浏览数实体
 */
@Serializable
@Parcelize
class VideoBrowseEntity(
    var videoId: String = "",
    /**
     * 浏览数
     */
    var viewNum: Int = 0,
    /**
     * 点赞数
     */
    var thumbsUpNum: Int = 0,
    /**
     * 收藏数
     */
    var collectionNum: Int = 0

) : Parcelable