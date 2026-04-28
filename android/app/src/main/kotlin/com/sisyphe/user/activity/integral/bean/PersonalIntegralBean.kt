package com.sisyphe.user.activity.integral.bean

import com.sisyphe.gaea.pojo.response.LuckyDrawActivityResponse

/**
 * 兑换积分未空占位
 */
class IntegralEmptyBean()

/**
 * 头部积分数量和待生效积分数量
 */
data class IntegralValBean(
    /**
     * 积分值
     */
    val integralNum: Double = 0.0,
    /**
     * 待生效积分
     */
    val ineffectiveIntegralNum: Double = 0.0,
    /**
     * 即将过期的积分
     */
    val expireIntegralNum: Double = 0.0,
    /**
     * 过期日期
     */
    val expireIntegralDate: String? = null
)

/**
 * 积分标题（积分活动、积分兑换）
 */
data class IntegralTitleBean(val titleName: String, val showNotify: Boolean)

/**
 * 积分活动
 */
data class IntegralActionBean(
    val actionBeans: MutableList<LuckyDrawActivityResponse.DataBean> = mutableListOf()
)

/**
 * 积分兑换（商品）
 */
data class IntegralProductBean(
    /**
     * 商品名称
     */
    val titleName: String? = "",
    /**
     * 兑换积分
     */
    val integralVal: String? = "0.00",
    /**
     * 商品封面
     */
    val coverImageUrl: String? = "",
    /**
     * 商品编码
     */
    val productCode: String? = "",
    /**
     *商品类型 SKU, PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
     */
    val productType: String? = "",
    /**
     * 积分兑换规则
     */
    val ruleId: String? = "",

    val isFinish: Boolean? = false
)