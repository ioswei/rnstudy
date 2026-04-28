package com.sisyphe.framework.event

/**
 * 我的文化活动列表
 */
data class MyCultureListEvent(val type: EventType, val params: MutableMap<String, Any>? = null)

enum class EventType(type: Int, description: String) {
    CANCEL_CULTURE(0, "删除某条我的活动")
}