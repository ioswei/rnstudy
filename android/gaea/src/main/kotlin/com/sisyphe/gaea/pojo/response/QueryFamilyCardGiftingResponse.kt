package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡-开卡赠送亲情卡
 */
@Serializable
@Parcelize
data class QueryFamilyCardGiftingResponse(var data: DataBean = DataBean()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 失效时间戳
         */
        var expirationTimeStamp: Long = 0L,
        /**
         * 分享链接
         */
        var url: String = "",
        /**
         *用户昵称
         */
        var nickName:String="",
        /**
         *用户脱敏实名
         */
        var name:String="",
        /**
         * 卡片正面图片
         */
        var frontImgAddr:String="",
    ): Parcelable

}