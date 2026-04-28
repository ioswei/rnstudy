package com.sisyphe.gaea.pojo.market.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * APP商城前台类目
 */
@Serializable
class MarketFrontCategoryResponse(var data: ArrayList<FrontCategoryEntity> = arrayListOf()) : SuperResponse() {

    @Parcelize
    @Serializable
    data class FrontCategoryEntity(
        var tagType: Int = 0,
        /**
         * 前台类目编码
         * 新品速递（新老接口有效）
         */
        var frontCategoryCode: String = "",
        /**
         * 前台类目名称
         * 新品速递（新老接口有效）
         */
        var name: String = "",
        var _isChecked: Boolean = false
    ): Parcelable

    @Parcelize
    @Serializable
    data class PackageCategoryBean(var data: MutableList<FrontCategoryEntity>): Parcelable
}