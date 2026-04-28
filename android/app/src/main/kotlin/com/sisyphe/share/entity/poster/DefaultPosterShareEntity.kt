package com.sisyphe.share.entity.poster

import android.os.Parcelable
import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 默认海报分享数据
 */
@Parcelize
data class DefaultPosterShareEntity(
    var title: String,
    var subtitle: String,
    var introduce: String,
    var bookList: List<String>,
    var postImageUrl: String,
    var shareUrl: String,
) : PosterShareTracker, Parcelable