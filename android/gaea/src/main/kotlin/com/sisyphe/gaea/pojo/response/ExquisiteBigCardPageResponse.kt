package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class ExquisiteBigCardPageResponse(var data: PageEntity<DataBean>) : SuperResponse() {
    @Serializable
    data class DataBean(
        var spuCode: String = "",
        var spuType: Int = 0,
        var coverUrl: String = "",
        var bookName: String = "",
        var themeColor: String = "",
        /**
         * 出版日期
         */
        var pressDate: String = "",
        /**
         * 1 白色； 2 黑色
         */
        var textColor: Int = 1,
        var authorName: String = "",
        var publishing: String = "",
        var publishCompany: String = "",
        var categoryFlagList: List<CategoryEntity> = arrayListOf(),
        var recommendContent: String = "",
    )
}

