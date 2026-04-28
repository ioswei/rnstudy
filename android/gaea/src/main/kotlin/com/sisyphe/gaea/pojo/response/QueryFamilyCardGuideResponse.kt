package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡首页引导
 */
@Serializable
@Parcelize
data class QueryFamilyCardGuideResponse(var data: FamilyCardGuideBean) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class FamilyCardGuideBean(
        /**
         * 失效时间戳
         */
        var expirationTimeStamp: Long = 0L,
        /**
         * 待领取的亲情卡数量
         */
        var num: Int = 0,
    ) : Parcelable

}