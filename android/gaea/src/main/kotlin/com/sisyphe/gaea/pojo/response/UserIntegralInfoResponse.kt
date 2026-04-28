package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 用户积分信息
 */
@Serializable
data class UserIntegralInfoResponse(var data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(var createTime: String = "", var memberIntegral: Int = 0)
}
