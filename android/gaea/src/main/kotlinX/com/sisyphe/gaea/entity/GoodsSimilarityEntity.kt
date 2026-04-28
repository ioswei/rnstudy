package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商品实体
 */
@Serializable
@Parcelize
class GoodsSimilarityEntity(
    /**
     * 商品封面图
     */
    var appImgUrl: String = "",
    /**
     * 	前端展示名
     */
    var appShowName: String = "",

    /**
     * 推荐原因枚举,可用值:OTHER_USER_ALSO_BUY,SAME_AUTHOR,SAME_TOPIC,TYPE_SIMILARITY
     */
    var recommendedReason: String = "",
    /**
     * 推荐原因
     */
    var recommendedReasonDesc: String = "",
    /**
     * spu编码
     */
    var spuCode: String = "",
) : Parcelable
