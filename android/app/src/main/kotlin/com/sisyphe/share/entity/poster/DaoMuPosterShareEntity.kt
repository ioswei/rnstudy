package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 盗墓分享数据
 */
@Parcelize
data class DaoMuPosterShareEntity(
    var title: String = "",
    var subtitle: String = "",
    var introduce: String = "",
    var postImageUrl: String = "",
    var shareUrl: String = "",
) : PosterShareTracker