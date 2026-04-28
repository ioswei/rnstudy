package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class BrandHomeCommonCategoryConfigResponse(val data: ArrayList<BrandHomeCommonCategoryConfigEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class BrandHomeCommonCategoryConfigEntity(
        /**
         * 分类编码
         */
        val categoryCode: String = "",
        /**
         * 	分类名称
         */
        val categoryName: String = "",
        /**
         * 是否跳转文创榜
         */
        val isBr: Boolean = false,

        @Transient
        val goodsEntityList: SnapshotStateList<GoodsEntity> = mutableStateListOf()
    )
}