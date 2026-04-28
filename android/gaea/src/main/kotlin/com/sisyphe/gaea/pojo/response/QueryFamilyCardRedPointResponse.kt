package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡S页飘红查询
 */
@Serializable
@Parcelize
data class QueryFamilyCardRedPointResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 飘红文案
         */
        var text: String = "",
        /**
         * 用户飘红类型 1 亲情卡 2 待领取 3 我的卡片，新功能
         */
        var type: Int = 0,
    ): Parcelable

}