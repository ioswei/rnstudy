package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 盗墓分享数据
 */
@Parcelize
data class RobTombScorePosterShareEntity(
    var score: Int = 0,
    var shareUrl: String = ""
) : PosterShareTracker