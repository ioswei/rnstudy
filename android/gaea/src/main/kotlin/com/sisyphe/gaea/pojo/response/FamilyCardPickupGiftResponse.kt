package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡-领取亲情卡成功
 */
@Serializable
@Parcelize
data class FamilyCardPickupGiftResponse(var data: DataBean = DataBean()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 卡片正面图片
         */
        var frontImgAddr: String = "",
        /**
         * 亲情卡号
         */
        var certificateCode: String = "",
    ) : Parcelable

}