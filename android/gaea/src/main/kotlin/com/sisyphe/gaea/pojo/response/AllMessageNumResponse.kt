package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2020/12/25
 */
@Serializable
data class AllMessageNumResponse(val data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(val total: Int = 0, val tagCounts: ArrayList<TagBean> = arrayListOf())

    @Serializable
    data class TagBean(val num: Int = 0, val tag: Int = 0)
}