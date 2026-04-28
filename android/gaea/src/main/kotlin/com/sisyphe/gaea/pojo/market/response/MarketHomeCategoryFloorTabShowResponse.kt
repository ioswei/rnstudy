package com.sisyphe.gaea.pojo.market.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城-楼层的tab显示
 */
@Serializable
data class MarketHomeCategoryFloorTabShowResponse(
    var data: DataBean? = null
) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 展示的分类；SELL,畅销；NEW_GOODS,新品；DISCOUNT,优惠
         */
        var showTabs: MutableList<String> = mutableListOf()
    ) : Parcelable
}

