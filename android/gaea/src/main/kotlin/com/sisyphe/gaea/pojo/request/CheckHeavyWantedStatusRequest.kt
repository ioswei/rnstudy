package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CheckHeavyWantedStatusRequest(val releaseCalendarIds: List<Int>)