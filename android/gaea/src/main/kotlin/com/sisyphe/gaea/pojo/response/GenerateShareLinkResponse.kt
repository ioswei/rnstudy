package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * CouponResponse
 *
 * @author : Snow
 * @date : 2019-11-11 11:28
 */
@Serializable
data class GenerateShareLinkResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 赠送记录ID
         */
        var donateId: String? = "",
        /**
         * 失效时间戳
         */
        var expirationTimeStamp: Long = 0L,
        /**
         * 失效时间
         */
        var expireTime: String? = "",
        /**
         * 赠送用户昵称
         */
        var sendUserName: String? = "",
        /**
         * 分享链接
         */
        var shareLink: String? = null,
    ) : Parcelable
}