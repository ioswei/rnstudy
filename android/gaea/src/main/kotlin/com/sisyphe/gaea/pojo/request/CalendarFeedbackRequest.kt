package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CalendarFeedbackRequest(var calendarId: String = "", var feedbackButtonType: Int = 0)