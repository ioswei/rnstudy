package com.sisyphe.mobile.view

import androidx.media3.ui.PlayerView
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse

class HeavyDetailBean(
    var heavyDetailPageEntity: HeavyDetailPageResponse.HeavyDetailPageEntity,
   var  exoPlayer: PlayerView?
)