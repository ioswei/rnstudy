package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class RankingEntity(
    var code: String = "",//榜单编码
    var title: String = "",
    var describe: String = "",
    var color: String = "",
    /**
     * 是否为文创榜
     */
    var isBr: Boolean = false,
    @Deprecated("1.12.0后，暂不使用")
    var index: Int = 0,
    @Deprecated("1.12.0后，暂不使用")
    var type: String = "",
    var categoryCode: String = "0",
    var productBeans: List<GoodsEntity> = mutableListOf(),
    var sort: Int? = 0,
    /**
     * 榜单类型,可用值:REAL,WEEK,NEW,CATEGORY,SUBJECT,YEAR
     */
    var rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL,
    /**
     * 是否展示(1-是, 0-否)
     */
    var hasShow: Boolean = false
) : Parcelable