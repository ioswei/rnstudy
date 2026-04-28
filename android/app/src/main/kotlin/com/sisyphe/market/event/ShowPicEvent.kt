package com.sisyphe.market.event

import com.sisyphe.gaea.entity.BannerMediaEntity

/**
 * 显示图片
 */
data class ShowPicEvent(
    val position: Int,
    val entity: BannerMediaEntity? = null,
)