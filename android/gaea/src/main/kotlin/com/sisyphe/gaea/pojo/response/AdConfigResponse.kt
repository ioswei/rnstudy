package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class AdConfigResponse(var data: AssociatedWordEntity? = null) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class AssociatedWordEntity(
        var buttonCopy: String = "",//按钮文案
        var linkType: String = "", //跳转枚举字符
        var operationPositionName: String = "",//运营位名称
        var operationPositionPatternUrl: String = "",//运营位样式
        var skipName: String = "",//跳转页面名称
        var skipValue: String = "",//跳转页面值
        var subSkipType: String = "",//跳转子类型 1文创 3商品
        var subSkipValue: String = "",//跳转值子参数 如主题标签页的分类编码
        var displayStartTime: String? = null,//生效时间
        var displayEndTime: String? = null//结束时间
    ) : Parcelable

}

