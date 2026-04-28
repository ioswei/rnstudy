package com.sisyphe.framework.event

/**
 * 宝箱打开事件或者关闭
 */
data class OpenCalendarBoxEvent(var isOpen: Boolean = true)