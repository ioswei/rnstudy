package com.sisyphe.culture.event

data class RefreshSessionEvent(val activityId: String, val isScrollToTop: Boolean = false)