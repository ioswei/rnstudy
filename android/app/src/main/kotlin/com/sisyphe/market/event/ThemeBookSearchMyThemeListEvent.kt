package com.sisyphe.market.event

import com.sisyphe.gaea.pojo.topic.MySubscribeEntity


/**
 * 主题找书主题列表
 */
data class ThemeBookSearchMyThemeListEvent(
    var mySub: MutableList<MySubscribeEntity> = mutableListOf(),
    var myHistory: MutableList<MySubscribeEntity> = mutableListOf(),
)
