package com.sisyphe.framework.event

/**
 * 退出登录 事件通知
 */
data class LogoutEvent(
    val isSuccess: Boolean,
)