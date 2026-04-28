package com.sisyphe.share.entity.poster

import com.sisyphe.share.entity.remote.BadgeInfo
import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

@Parcelize
data class BadgePosterShareEntity(val badgeInfo: BadgeInfo, val url: String) : PosterShareTracker