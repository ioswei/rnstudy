package com.sisyphe.gaea.entity.childrens

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 少儿馆-分类-年龄标签
 */
@Serializable
data class ThemeAgeTag2ChildrenCategoryResponse(var data: MutableList<AgeTagEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class AgeTagEntity(
        /**
         * 年龄标签code
         */
        var ageTagCode: String = "",
        /**
         * 年龄标签名称
         */
        var ageTagName: String = "",

        /******************************以下非接口返回****************************/
        /**
         * 处理按钮选中状态
         */
        var isSelect: Boolean = false
    )
}