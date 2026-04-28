package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 用户动态码
 */
@Serializable
data class UserDynamicQRCodeResponse(var data: DataBean?) : SuperResponse() {
    /**
     * rightsPackagesName 权益包名称 ,
     * userCode 动态码
     * type 权益包类型（西西弗会员-1，西西弗书友-2，员工会员-3 2025会员-4）
     */
    @Serializable
    data class DataBean(
        var rightsPackagesName: String? = "",
        var userCode: String? = "",
        var type: Int? = 2,
        //有效期开始时间
        var effectiveStartTime:String="",
        //有效期结束时间
        var effectiveEndTime:String="",
        //剩余天数
        var remainingDays:Int=0,
        //显示说明
        var visibleDescription:String ="",
        //是否展示有效期
        var displayValidityPeriod:Boolean=false,
    )
}