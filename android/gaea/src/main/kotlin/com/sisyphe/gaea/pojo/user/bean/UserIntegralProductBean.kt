package com.sisyphe.gaea.pojo.user.bean

import kotlinx.serialization.Serializable

/**
 * 积分兑换实体
 */
@Serializable
data class IntegralConversionEntity(
    var current: Int? = 0,
    var pages: Int? = 0,
    var records: MutableList<IntegralProductInfoEntity>? = mutableListOf()
)

/**
 * 积分商品信息
 */
@Serializable
data class IntegralProductInfoEntity(
    /**
     * 商品编码
     */
    var productCode: String? = "",
    /**
     * 商品名称
     */
    var productName: String? = "",
    /**
     *商品类型 SKU, PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
     */
    var productType: String? = "",
    /**
     * 商品图片
     */
    var productImgList: MutableList<String>? = mutableListOf(),
    /**
     * 商品状态
     */
    var stateInfoDTO: IntegralProductStateInfoEntity? = null,
    /**
     * 商品基本信息
     */
    var detailDTOs: MutableList<IntegralProductBaseInfoEntity>? = mutableListOf(),

    /******************************************替换中台后数据*****************************************/

    /**
     *商品一级类目Id
     */
    var categoryCode: String? = "",
    /**
     *商品一级类目名称
     */
    var categoryFullName: String? = "",
    /**
     *是否为券商品 true：是卷商品 false：不是卷商品
     */
    var isCouponProduct: Boolean = true,
    /**
     *积分商城类目Id
     */
    var integralShopCategoryId: String? = "",
    /**
     *积分商城类目名称
     */
    var integralShopCategoryName: String? = "",
    /**
     *商品详情图
     */
    var productDetailImages: MutableList<String>? = mutableListOf(),
    /**
     *商品描述
     */
    var desc: String? = ""

)

/**
 * 积分商品基本信息
 */
@Serializable
data class IntegralProductBaseInfoEntity(
    /**
     * 详情描述
     */
    val description: String? = "",
    /**
     * 商品Banner主图
     */
    val imgUrl: String? = "",
    /**
     * SKU编码
     */
    val skuCode: String? = "",
    /**
     *  spu编码
     */
    val spuCode: String? = ""
)

/**
 * 积分商品状态
 */
@Serializable
data class IntegralProductStateInfoEntity(
    /**
     * 用户已经兑换次数
     */
    var userUseAmount: Int = 0,

    /**
     * 是否售光
     */
    var isSellOut: Boolean? = false,


    /**
     * 限制类型,默认未限制，0 未限制，1 限制日，2 限制周，3 限制月，4 限制年,可用值:NO_LIMIT,LIMIT_DAY,LIMIT_WEEK,LIMIT_MONTH,LIMIT_YEAR
     */
    var limitDateType: String? = "",
    /**
     * 限制时间值，如果 xx 天/周/月/年
     */
    var limitDateValue: String? = "",
    /**
     * 是否限制
     */
    var isLimit: Boolean? = false,
    /**
     * 限制条件内，用户剩余兑换次数，剩余兑换次数
     */
    var userLeftAmount: Int? = 0,
    /**
     * 限制条件内，用户总共兑换次数，最多兑换次数
     */
    var userTotal: Int? = 0,
    /**
     * 积分兑换规则
     */
    var ruleId: String? = "",
    /**
     *所需积分
     */
    var needValue: Double? = 0.0,
    /**
     *上架，下架状态 UP：上架, DOWN:下架,可用值:NO_UP,UP,DOWN,CANCEL
     */
    var shelfStatus: String? = "",


    /**
     * 是否可兑换
     */
//	var isActive: Boolean? = false,
    /**
     * 用于判断校验不需要强制限制下一购买判断，isActive 或者 true 时可进行下一步操作，否则不能进行下一步操作
     */
//	var isFlowProcess: Boolean? = false,
    /**
     * 用户已经兑换次数
     */
//	var userUseAmount: Int? = 0
)