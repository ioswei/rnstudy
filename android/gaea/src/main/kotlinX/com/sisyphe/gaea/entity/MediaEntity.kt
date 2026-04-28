package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 多媒体数据（视频、图片）
 */
@Serializable
@Parcelize
class MediaEntity(
    /**
     * 地址
     */
    var mediaUrl: String?,
    /**
     * 1:video 2:image
     */
    var mediaType: Int? = 2,
) : Parcelable {
    /**
     * 视频播放状态 1播放中 2暂停
     */
    var mediaVideoState: Int? = 2

    /**
     * 视频播放进度
     */
    var mediaVideoSeek: Int? = 0
}