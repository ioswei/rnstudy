package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class ExquisiteSmallCardPageResponse(var data: PageEntity<DataBean>) : SuperResponse() {
    @Serializable
    data class DataBean(
        /**
         * 商品封面图
         */
        var appImage: String = "",
        /**
         * 作者名称
         */
        var authorName: String = "",
        /**
         * 类型(1:图书 2:咖啡 3:文创 4:少儿图书)
         */
        var contentType: Int = 0,
        /**
         * 独家信息
         */
        var exclusiveInfo: String = "",
        /**
         * 人气信息
         */
        var popularityInfo: String = "",
        /**
         * 出版社名称
         */
        var pressName: String = "",
        /**
         * 出版日期
         */
        var pressDate: String = "",
        /**
         * 出版品牌-图书策划公司
         */
        var publishCompany: String = "",
        /**
         * 9字推荐
         */
        var recommendation9w: String = "",
        /**
         * 畅销信息
         */
        var sellWellInfo: String = "",
        /**
         * spu编码
         */
        var spuCode: String = "",
        /**
         * spu名称
         */
        var spuName: String = "",
    )
}

