package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


@Serializable
data class MoreRecommendQueryTabResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * tab名称
         */
        var tabName: String = "",
        /**
         * tab类型,可用值:CHOICENESS,GOODS_GROUP,CULTURAL_CLASSIFY
         */
        var tabType: String = "",
        /**
         * tab值. 当tabType=GOODS_GROUP时，值为商品组ID。当tabType=CULTURAL_CLASSIFY时，值为分类编码
         */
        var tabValue: String = "",
    ) : Parcelable
}



