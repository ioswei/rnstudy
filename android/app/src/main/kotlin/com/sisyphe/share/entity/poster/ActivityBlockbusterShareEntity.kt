package com.sisyphe.share.entity.poster

import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 重磅2.0数据
 */
@Parcelize
data class ActivityBlockbusterShareEntity(
    /** 标题 */
    var title: String = "",
    /** 副标题 */
    var subtitle: String = "",
    /** 分享缩略图 */
    var thumbUrl: String = "",
    /** 海报描述 */
    var posterDesc: String = "",
    /** 海报书图 */
    var posterImageUrl: String = "",

    /**
     * 原网页地址
     */
    var url: String = ""

) : PosterShareTracker