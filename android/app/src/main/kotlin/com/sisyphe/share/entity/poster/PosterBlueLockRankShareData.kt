package com.sisyphe.share.entity.poster

import android.os.Parcelable
import com.sisyphe.share.entity.remote.RankData
import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

@Parcelize
class PosterBlueLockRankShareData(
    var data: List<RankData> = mutableListOf(),
    var shareUrl: String = ""
) : PosterShareTracker, Parcelable
