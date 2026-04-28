package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class HeavyProductToggleWantedRequest(val releaseCalendarId: Int, val wanted: Boolean)