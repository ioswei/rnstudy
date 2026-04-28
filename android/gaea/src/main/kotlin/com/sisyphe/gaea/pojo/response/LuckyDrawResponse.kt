package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 积分抽奖
 */
@Serializable
data class LuckyDrawResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 是否中奖
         */
        var hasHit: Boolean = false,
        /**
         *中奖文案
         */
        var hitShow: String = "",
        /**
         * 图片地址
         */
        var imgUrl: String = "",
        /**
         * 奖品名称
         */
        var name: String = "",
        /**
         * 参与次数
         */
        var participateCount: Int = 0,
        /**
         * 奖品等级,可用值:ONE,TWO,THREE
         */
        var prizeGrade: EnumBean? = null,
        /**
         * 奖品关联编码(积分事件编码/商品SKU编码/券编码
         * 改字段在1.8.0由prizeRelationCode改为redeemCode
         */
        var redeemCode: String = "",
        /**
         * 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
         */
        var prizeType: EnumBean? = null,
        /**
         * 中奖记录Id
         */
        var recordId: String = "",
        /**
         * 再抽一次令牌
         */
        var againToken: String = "",


        /**
         *奖品信息列表
         */
        var prizeInfos: MutableList<DataBean> = mutableListOf()
    )


    /**
     * 枚举数据
     */
    @Serializable
    data class EnumBean(
        var value: String = "",
        var label: String = ""
    )
}