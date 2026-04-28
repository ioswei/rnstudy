package com.sisyphe.gaea.entity

import java.io.Serializable

/**
 * Banner实体对象
 */
data class BannerMediaEntity(
    var mediaUrl: String?,
    /**
     * 1 video， 2 image
     */
    var mediaType: Int = 2,
    /**
     * 视频播放状态 1播放中 2暂停
     */
    var mediaVideoState: Int = 2,
    /**
     * 视频播放进度
     */
    var mediaVideoSeek: Int = 0,
) : Serializable