package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 积分抽奖记录
 */
@Serializable
data class LuckyDrawRecordResponse(var data: MutableList<DataBean>? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         *收件地址
         */
        var consigneeAddress: String? = null,
        /**
         *收件人姓名
         */
        var consigneeName: String? = null,
        /**
         *收件人电话
         */
        var consigneeTel: String? = null,
        /**
         * 中奖时间
         */
        var createTime: String? = null,
        /**
         *id
         */
        var id: String? = null,
        /**
         * 奖品名称
         */
        var prizeName: String? = null,
        /**
         * 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
         */
        var prizeType: EnumBean? = null,
        /**
         *奖品关联编码(积分事件编码/商品SKU编码/券编码
         */
        var redeemCode: String? = null,
        /**
         * 提醒备注. prizeType in {REAL,CUSTOM}时有值
         */
        var remark:String? = null,
        /**
         * 用户是否注销true注销false未注销
         */
        var userDisabled: Boolean = false,
        /**
         * 中奖用户头像地址
         */
        var userImgUrl: String? = null,
        /**
         * 中奖用户昵称
         */
        var userNickname: String? = null,
        /**
         * 是否有物流信息-仅实物类奖品需要判断
         */
        var hasLogistics: Boolean = false,
        /**
         * 快递公司-仅实物类奖品需要判断
         */
        var logisticsCompany: String? = null,
        /**
         * 快递单号-仅实物类奖品需要判断
         */
        var logisticsCode: String? = null,
        /**
         * '活动状态',可用值:NOT_START,PROCESSING,OVER
         */
        var activityStatus: EnumBean? = null,
        /**
         * 奖品等级,可用值:ONE,TWO,THREE
         */
        var prizeGrade: EnumBean? = null,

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