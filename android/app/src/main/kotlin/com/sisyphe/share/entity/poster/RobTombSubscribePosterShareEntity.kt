package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 盗墓分享数据
 */
@Parcelize
data class RobTombSubscribePosterShareEntity(
    var title: String = "",
    var subtitle: String = "",
    var introduce: String = "",
    var shareUrl: String = "",
    var stationName: String = "",
    var status: String = "",
    var productName: String = "",
    var productImg: String = "",
    var productDesc: String = "",
) : PosterShareTracker