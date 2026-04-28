package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 文章详情海报分享数据
 */
@Parcelize
data class ArticlePosterShareEntity(
    var title: String,
    var description: String,
    var category: String,
    var posterImageUrl: String,
    var coverList: List<String>,
) : PosterShareTracker