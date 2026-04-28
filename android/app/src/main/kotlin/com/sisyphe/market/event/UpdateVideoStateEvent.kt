package com.sisyphe.market.event

import com.sisyphe.gaea.entity.BannerMediaEntity

/**
 * 更新视频状态
 * @param mediaEntity 视频
 */
data class UpdateVideoStateEvent(val mediaEntity: BannerMediaEntity)