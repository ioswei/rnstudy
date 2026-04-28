package com.sisyphe.gaea.pojo.read.request

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 重点新品分页列表查询
 */
@Serializable
@Parcelize
data class ImportantNewGoodsPageRequest(
    var pageNum: Int? = 1,
    var pageSize: Int? = 10,
    var firstFrontCategoryCode: String? = null,
    var pressPublishDate: String? = null,
) : Parcelable
