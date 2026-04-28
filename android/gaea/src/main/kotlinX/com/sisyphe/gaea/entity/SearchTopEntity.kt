package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
class SearchTopEntity(
    //功能图片
    var imgUrl: String = "",
    //跳转类型
    var linkType: String = "",
    //页面编码
    var skipPageCode: String = "",
    //功能描述
    var subTitle: String = "",
    //功能名称
    var title: String = "",
) : Parcelable