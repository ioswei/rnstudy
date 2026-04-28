package com.sisyphe.share.entity.poster

import kotlinx.serialization.Serializable

/**
 * 盗墓分享数据
 * 来自网页分享
 */
@Serializable
data class ShareRobTombScoreEntity(
    var score: Int = 0,
)