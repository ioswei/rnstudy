package com.sisyphe.culture.event

import com.sisyphe.gaea.pojo.response.ApplicantBean

/**
 * 文化活动报名人同步事件
 */
data class ApplicantSyncEvent(val applicantList: ArrayList<ApplicantBean>)