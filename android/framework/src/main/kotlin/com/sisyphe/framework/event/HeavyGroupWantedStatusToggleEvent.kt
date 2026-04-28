package com.sisyphe.framework.event

import kotlinx.serialization.Serializable

/**
 * 重磅聚合页商品关注状态切换事件
 */
data class HeavyGroupWantedStatusToggleEvent(val wantedStatusToggleEntity: WantedStatusToggleEntity)

/**
 * 重磅聚合页商品关注状态切换事件数据载体
 */
@Serializable
data class WantedStatusToggleEntity(
    var id: Int = 0,
    var wanted: Boolean = false,
    var wantedNum: Int = 0
)