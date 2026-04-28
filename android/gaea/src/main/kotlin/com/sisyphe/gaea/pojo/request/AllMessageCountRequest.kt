package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2020/12/25
 */
@Serializable
data class AllMessageCountRequest(val tagList: ArrayList<Int> = arrayListOf())