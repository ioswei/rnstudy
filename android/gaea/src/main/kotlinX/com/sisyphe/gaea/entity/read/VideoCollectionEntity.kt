package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 视频收藏列表信息
 */
@Serializable
@Parcelize
data class VideoCollectionEntity(
    /**
     *收藏时间
     */
    var operationTime: String = "",
    /**
     *状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已下架 6 已删除
     */
    var status: Int = 0,
    /**
     * 视频简介
     */
    var videoDescribe: String? = "",
    /**
     *视频ID
     */
    var videoId: String = "",
    /**
     *视频时长，单位秒
     */
    var videoDuration: Long? = 0L,
    /**
     *视频图片
     */
    var videoImgUrl: String? = "",
    /**
     *视频标题
     */
    var videoTitle: String = "",
    /**
     *视频播放地址
     */
    var videoUrl: String? = "",

    ) : Parcelable {
    /**
     * 是否收藏(用于我的收藏界面-做判断)
     */
    var isFavorites: Boolean = true
}
