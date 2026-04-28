package com.sisyphe.gaea.pojo.response

import androidx.annotation.DrawableRes
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Transient

@kotlinx.serialization.Serializable
data class BookDetailBrandResponse(var data: ArrayList<BookDetailBrandEntity> = arrayListOf()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BookDetailBrandEntity(
        /**
         * 分类code. 新书，分类榜单时有值
         */
        var categoryCode: String = "",

        /**
         * 二级分类编码
         */
        var childCategoryCode: String = "",
        /**
         * 榜单封面
         */
        var image: String = "",

        /**
         * 封面图对应的蒙层
         */
        @Transient
        @DrawableRes
        var maskDrawableRes: Int = -1,
        /**
         * 榜单名称
         */
        var name: String = "",
        /**
         * 榜单ID
         */
        var rankId: Int = 0,
        /**
         * 榜单类型
         */
        var rankType: RankType = RankType.REAL,

        /**
         * 年度榜单子榜单ID，rangType = YEAR时有效
         */
        var rankYearSubId: Int = 0,
        /**
         * 排名
         */
        var ranking: Int = 0,
    ) {

        enum class RankType {
            /**
             * 实时趋势榜
             */
            REAL,

            /**
             * 一周趋势榜
             */
            WEEK,

            /**
             * 新书榜
             */
            NEW,

            /**
             * 分类榜
             */
            CATEGORY,

            /**
             * 主题榜
             */
            SUBJECT,

            /**
             * 年度榜
             */
            YEAR,

            /**
             * 文创榜
             */
            CULTURAL,
        }
    }
}