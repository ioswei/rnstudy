package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 活动分享数据
 */
@Parcelize
data class ActivityPosterShareEntity(
    var title: String,
    var subtitle: String,
    var introduce: String,
    var bookList: List<String>,
    var postImageUrl: String,
    var shareUrl: String,
) : PosterShareTracker