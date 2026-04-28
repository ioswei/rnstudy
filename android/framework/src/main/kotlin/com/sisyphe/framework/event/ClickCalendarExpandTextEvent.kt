package com.sisyphe.framework.event

/**
 * 阅历展开文字事件
 * 主要防止viewpager里面布局变化后导致viewpager 重新执行select事件
 */
data class ClickCalendarExpandTextEvent(var isClick: Boolean)